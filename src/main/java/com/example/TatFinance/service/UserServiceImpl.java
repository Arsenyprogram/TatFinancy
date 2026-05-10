package com.example.TatFinance.service;

import com.example.TatFinance.dto.UserDto;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.form.UserUpdateRequest;
import com.example.TatFinance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Transactional
    @Override
    public void update(User user, UserUpdateRequest userUpdateRequest) {
        user.setEmail(userUpdateRequest.getEmail());
        user.setFirstName(userUpdateRequest.getFirstName());
        user.setLastName(userUpdateRequest.getLastName());
        user.setBaseCurrencyCode(userUpdateRequest.getBaseCurrencyCode());
        userRepository.save(user);
    }

    @Override
    public UserDto findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return UserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .baseCurrencyCode(user.getBaseCurrencyCode())
                .email(user.getEmail())
                .build();
    }
}
