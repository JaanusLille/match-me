package com.jaanus.backend.service;
import com.jaanus.backend.dto.LoginRequest;
import com.jaanus.backend.entity.User;

public interface UserService {
    User registerUser(String email, String username, String rawPassword);
    User loginUser(LoginRequest loginRequest);

}




