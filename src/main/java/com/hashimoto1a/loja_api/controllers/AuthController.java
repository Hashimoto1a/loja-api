package com.hashimoto1a.loja_api.controllers;

import com.hashimoto1a.loja_api.dto.RegisterRequest;
import com.hashimoto1a.loja_api.dto.UserResponse;
import com.hashimoto1a.loja_api.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request){
        return UserResponse.from(userService.register(request));
    }
}
