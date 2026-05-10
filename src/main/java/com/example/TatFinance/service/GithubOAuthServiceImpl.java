package com.example.TatFinance.service;

import com.example.TatFinance.entity.User;
import com.example.TatFinance.enums.Role;
import com.example.TatFinance.exception.OAuthLoginException;
import com.example.TatFinance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GithubOAuthServiceImpl implements GithubOAuthService {

    private static final String GITHUB_AUTHORIZE_URL = "https://github.com/login/oauth/authorize";
    private static final String GITHUB_TOKEN_URL = "https://github.com/login/oauth/access_token";
    private static final String GITHUB_USER_URL = "https://api.github.com/user";
    private static final String GITHUB_EMAILS_URL = "https://api.github.com/user/emails";
    private static final String GITHUB_SCOPE = "user:email read:user";
    private static final int STATE_BYTES = 32;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    private final RestTemplate restTemplate = new RestTemplate();
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${github.oauth.client-id:${GITHUB_CLIENT_ID:}}")
    private String clientId;

    @Value("${github.oauth.client-secret:${GITHUB_CLIENT_SECRET:}}")
    private String clientSecret;

    @Value("${github.oauth.redirect-uri:${GITHUB_REDIRECT_URI:http://localhost:8080/auth/github/callback}}")
    private String redirectUri;

    @Value("${app.frontend-url:${FRONTEND_URL:/profile}}")
    private String successRedirectUrl;

    @Override
    public String generateState() {
        byte[] bytes = new byte[STATE_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Override
    public String buildAuthorizationUrl(String state) {
        validateConfiguration();
        return UriComponentsBuilder.fromUriString(GITHUB_AUTHORIZE_URL)
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("scope", GITHUB_SCOPE)
                .queryParam("state", state)
                .build()
                .toUriString();
    }

    @Override
    @Transactional
    public User loginWithGithub(String code) {
        validateConfiguration();
        String accessToken = exchangeCodeForAccessToken(code);
        Map<String, Object> githubUser = fetchGithubUser(accessToken);
        List<Map<String, Object>> emails = fetchGithubEmails(accessToken);
        String email = selectVerifiedEmail(emails);

        User user = userRepository.findByEmail(email)
                .map(existingUser -> updateGithubProfile(existingUser, githubUser))
                .orElseGet(() -> createGithubUser(email, githubUser));

        auditLogService.log("INFO", "User", "READ", "GitHub OAuth login", user.getEmail(), null);
        return userRepository.save(user);
    }

    @Override
    public String getSuccessRedirectUrl() {
        return successRedirectUrl;
    }

    private String exchangeCodeForAccessToken(String code) {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("code", code);
        body.add("redirect_uri", redirectUri);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    GITHUB_TOKEN_URL,
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    Map.class
            );

            Map<?, ?> responseBody = response.getBody();
            Object accessToken = responseBody == null ? null : responseBody.get("access_token");
            if (!(accessToken instanceof String token) || token.isBlank()) {
                throw new OAuthLoginException(HttpStatus.INTERNAL_SERVER_ERROR, "GitHub did not return an access token");
            }
            return token;
        } catch (RestClientException exception) {
            throw new OAuthLoginException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not exchange GitHub authorization code", exception);
        }
    }

    private Map<String, Object> fetchGithubUser(String accessToken) {
        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    GITHUB_USER_URL,
                    HttpMethod.GET,
                    new HttpEntity<>(githubHeaders(accessToken)),
                    Map.class
            );

            Map<String, Object> body = response.getBody();
            if (body == null || body.isEmpty()) {
                throw new OAuthLoginException(HttpStatus.INTERNAL_SERVER_ERROR, "GitHub user profile is empty");
            }
            return body;
        } catch (RestClientException exception) {
            throw new OAuthLoginException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not load GitHub user profile", exception);
        }
    }

    private List<Map<String, Object>> fetchGithubEmails(String accessToken) {
        try {
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                    GITHUB_EMAILS_URL,
                    HttpMethod.GET,
                    new HttpEntity<>(githubHeaders(accessToken)),
                    new ParameterizedTypeReference<>() {
                    }
            );

            List<Map<String, Object>> body = response.getBody();
            if (body == null || body.isEmpty()) {
                throw new OAuthLoginException(HttpStatus.BAD_REQUEST, "GitHub account does not expose a verified email");
            }
            return body;
        } catch (RestClientException exception) {
            throw new OAuthLoginException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not load GitHub email addresses", exception);
        }
    }

    private HttpHeaders githubHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(accessToken);
        return headers;
    }

    private String selectVerifiedEmail(List<Map<String, Object>> emails) {
        return emails.stream()
                .filter(this::isVerifiedEmail)
                .filter(email -> Boolean.TRUE.equals(email.get("primary")))
                .map(email -> String.valueOf(email.get("email")))
                .findFirst()
                .orElseGet(() -> emails.stream()
                        .filter(this::isVerifiedEmail)
                        .map(email -> String.valueOf(email.get("email")))
                        .findFirst()
                        .orElseThrow(() -> new OAuthLoginException(
                                HttpStatus.BAD_REQUEST,
                                "GitHub account does not have a verified email"
                        )));
    }

    private boolean isVerifiedEmail(Map<String, Object> email) {
        Object value = email.get("email");
        return Boolean.TRUE.equals(email.get("verified"))
                && value instanceof String emailValue
                && !emailValue.isBlank();
    }

    private User createGithubUser(String email, Map<String, Object> githubUser) {
        LocalDateTime now = LocalDateTime.now();
        String login = stringValue(githubUser.get("login"));
        String name = stringValue(githubUser.get("name"));

        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(UUID.randomUUID().toString()))
                .firstName(!name.isBlank() ? name : login)
                .provider("github")
                .githubId(stringValue(githubUser.get("id")))
                .avatarUrl(stringValue(githubUser.get("avatar_url")))
                .enabled(true)
                .baseCurrencyCode("RUB")
                .createdAt(now)
                .updatedAt(now)
                .role(Role.USER)
                .build();

        auditLogService.log("INFO", "User", "CREATE", "Created user from GitHub OAuth", email, null);
        return user;
    }

    private User updateGithubProfile(User user, Map<String, Object> githubUser) {
        user.setProvider("github");
        user.setGithubId(stringValue(githubUser.get("id")));
        user.setAvatarUrl(stringValue(githubUser.get("avatar_url")));
        user.setUpdatedAt(LocalDateTime.now());

        String name = stringValue(githubUser.get("name"));
        String login = stringValue(githubUser.get("login"));
        if ((user.getFirstName() == null || user.getFirstName().isBlank()) && (!name.isBlank() || !login.isBlank())) {
            user.setFirstName(!name.isBlank() ? name : login);
        }

        return user;
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private void validateConfiguration() {
        if (clientId == null || clientId.isBlank()
                || clientSecret == null || clientSecret.isBlank()
                || redirectUri == null || redirectUri.isBlank()) {
            throw new OAuthLoginException(HttpStatus.INTERNAL_SERVER_ERROR, "GitHub OAuth is not configured");
        }
    }
}
