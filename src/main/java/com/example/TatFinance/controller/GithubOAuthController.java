package com.example.TatFinance.controller;

import com.example.TatFinance.entity.User;
import com.example.TatFinance.exception.OAuthLoginException;
import com.example.TatFinance.security.CustomUserDetails;
import com.example.TatFinance.service.GithubOAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Duration;

@Controller
@RequestMapping("/auth/github")
@RequiredArgsConstructor
public class GithubOAuthController {

    private static final String STATE_COOKIE = "GITHUB_OAUTH_STATE";
    private static final Duration STATE_TTL = Duration.ofMinutes(10);

    private final GithubOAuthService githubOAuthService;

    @GetMapping
    public String start(HttpServletRequest request, HttpServletResponse response) {
        String state = githubOAuthService.generateState();
        response.addHeader(HttpHeaders.SET_COOKIE, stateCookie(state, STATE_TTL, request).toString());
        return "redirect:" + githubOAuthService.buildAuthorizationUrl(state);
    }

    @GetMapping("/callback")
    public String callback(@RequestParam(required = false) String code,
                           @RequestParam(required = false) String state,
                           @RequestParam(required = false) String error,
                           @CookieValue(name = STATE_COOKIE, required = false) String savedState,
                           HttpServletRequest request,
                           HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, stateCookie("", Duration.ZERO, request).toString());

        if (error != null && !error.isBlank()) {
            return "redirect:/signIn?oauthError";
        }
        if (code == null || code.isBlank()) {
            throw new OAuthLoginException(HttpStatus.BAD_REQUEST, "GitHub authorization code is missing");
        }
        if (state == null || state.isBlank() || savedState == null || !state.equals(savedState)) {
            throw new OAuthLoginException(HttpStatus.BAD_REQUEST, "Invalid GitHub OAuth state");
        }

        User user = githubOAuthService.loginWithGithub(code);
        authenticate(user, request);
        return "redirect:" + githubOAuthService.getSuccessRedirectUrl();
    }

    private void authenticate(User user, HttpServletRequest request) {
        CustomUserDetails principal = new CustomUserDetails(user);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                principal.getAuthorities()
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        request.getSession(true).setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                context
        );
    }

    private ResponseCookie stateCookie(String value, Duration maxAge, HttpServletRequest request) {
        return ResponseCookie.from(STATE_COOKIE, value)
                .httpOnly(true)
                .secure(isSecure(request))
                .sameSite("Lax")
                .path("/auth/github")
                .maxAge(maxAge)
                .build();
    }

    private boolean isSecure(HttpServletRequest request) {
        return request.isSecure()
                || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
    }
}
