package com.jaanus.backend.service;

public interface UserService {
    String registerUser(String email, String username, String rawPassword);
    String loginUser(String email, String password);
}




