package com.kood.backend.service;
import com.kood.backend.dto.LoginRequest;
import com.kood.backend.entity.User;

public interface UserService {
    User registerUser(String email, String username, String rawPassword);
    User loginUser(LoginRequest loginRequest);

}




