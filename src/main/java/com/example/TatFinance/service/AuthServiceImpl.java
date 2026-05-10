package com.example.TatFinance.service;

import com.example.TatFinance.entity.User;
import com.example.TatFinance.enums.Role;
import com.example.TatFinance.exception.EmailAlreadyExist;
import com.example.TatFinance.form.RegisterRequest;
import com.example.TatFinance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    public void registration(RegisterRequest registerRequest) {
        if(userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            throw new EmailAlreadyExist("Email already exist");
        }
        User user = User.builder()
                .email(registerRequest.getEmail())
                .passwordHash(passwordEncoder.encode(registerRequest.getPassword()))
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .baseCurrencyCode(registerRequest.getBaseCurrencyCode())
                .createdAt(LocalDateTime.now())
                .enabled(true)
                .role(Role.USER)
                .build();
        userRepository.save(user);
        mailService.sendWelcomeEmail(user.getEmail());
    }
}
