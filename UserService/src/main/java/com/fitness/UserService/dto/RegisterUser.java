package com.fitness.UserService.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterUser {
    @NotBlank(message = "Email is required")
    @Email(message = "Inavlid email format")
    private  String email;
    @NotBlank(message = "Password is Required")
    @Size(message = "Password must have at least 6 characters")
    private  String password;
    private String firstName;
    private String lastName;
}
