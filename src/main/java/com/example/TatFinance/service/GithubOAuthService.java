package com.example.TatFinance.service;

import com.example.TatFinance.entity.User;

public interface GithubOAuthService {

    String generateState();

    String buildAuthorizationUrl(String state);

    User loginWithGithub(String code);

    String getSuccessRedirectUrl();
}
