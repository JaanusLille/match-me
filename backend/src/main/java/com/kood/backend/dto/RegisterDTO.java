package com.kood.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Setter;

@Data
@AllArgsConstructor
public class RegisterDTO {

    @NotBlank(message = "ID is required")
    private Long id;

    @NotBlank(message = "Email is required")
    private String email;

    private String username;

    @Setter(AccessLevel.NONE)
    @NotBlank(message = "Password is required")
    private String password;

    public void setPassword(String password) {
        this.password = password;
    }
}