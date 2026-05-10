package com.example.TatFinance.service;


import com.example.TatFinance.dto.UserDto;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.form.UserUpdateRequest;

import java.util.Optional;

public interface UserService {


    void update(User user, UserUpdateRequest userUpdateRequest);

    UserDto findById(Long id);

}
