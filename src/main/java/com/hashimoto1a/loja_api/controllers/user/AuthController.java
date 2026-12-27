package com.hashimoto1a.loja_api.controllers.user;

import com.hashimoto1a.loja_api.dto.user.LoginRequest;
import com.hashimoto1a.loja_api.dto.user.RegisterRequest;
import com.hashimoto1a.loja_api.dto.user.TokenResponse;
import com.hashimoto1a.loja_api.dto.user.UserResponse;
import com.hashimoto1a.loja_api.services.user.AuthService;
import com.hashimoto1a.loja_api.services.user.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request){
        return UserResponse.from(userService.register(request));
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request){
        return authService.login(request);
    }
}
