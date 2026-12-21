package com.hashimoto1a.loja_api.services.user;

import com.hashimoto1a.loja_api.dto.user.LoginRequest;
import com.hashimoto1a.loja_api.dto.user.TokenResponse;
import com.hashimoto1a.loja_api.exceptions.user.InvalidCredentialsException;
import com.hashimoto1a.loja_api.model.User;
import com.hashimoto1a.loja_api.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UserRepository repository, PasswordEncoder passwordEncoder, TokenService tokenService){
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public TokenResponse login(LoginRequest request){
        User user = repository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword())){
            throw new InvalidCredentialsException();
        }
        return new TokenResponse(tokenService.generate(user), "Bearer");

    }

}
