package com.fitness.UserService.controller;

import com.fitness.UserService.dto.LoginRequest;
import com.fitness.UserService.dto.LoginResponse;
import com.fitness.UserService.dto.RegisterUser;
import com.fitness.UserService.dto.UserResponse;
import com.fitness.UserService.service.UserServices;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/users")
@AllArgsConstructor
public class UserController {

    private UserServices userServices;


    @GetMapping("/{userid}")
    public ResponseEntity<UserResponse> getUserByID(@PathVariable String userid){
        return ResponseEntity.ok(userServices.getUserByID(userid));
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse > loginUser(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(userServices.loginUser(loginRequest));
    }
    @PostMapping("/register")
    public ResponseEntity<UserResponse> createUser( @Valid  @RequestBody RegisterUser registerUser) {

       return ResponseEntity.ok(userServices.saveUser(registerUser));
    }
    @GetMapping("/{userid}/validate")
    public ResponseEntity<Boolean> validateUser(@PathVariable String userid){
        return ResponseEntity.ok(userServices.validateUser(userid));
    }

}
