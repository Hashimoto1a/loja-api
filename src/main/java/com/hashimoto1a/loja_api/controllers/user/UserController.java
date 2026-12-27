package com.hashimoto1a.loja_api.controllers.user;

import com.hashimoto1a.loja_api.dto.user.UserResponse;
import com.hashimoto1a.loja_api.services.user.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt){
        return UserResponse.from(userService.findById(UUID.fromString(jwt.getSubject())));
    }
}
