package com.hashimoto1a.loja_api.services.user;

import com.hashimoto1a.loja_api.dto.user.RegisterRequest;
import com.hashimoto1a.loja_api.enums.Role;
import com.hashimoto1a.loja_api.exceptions.user.EmailAlreadyUsedException;
import com.hashimoto1a.loja_api.model.User;
import com.hashimoto1a.loja_api.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder passwordEnc;

    public UserService(UserRepository repository, PasswordEncoder passwordEnc){
        this.repository =repository;
        this.passwordEnc = passwordEnc;
    }

    public User findById(UUID id){
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public User register(RegisterRequest request){
        String email = request.email().trim().toLowerCase();

        if (repository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        User user = new User(request.name().trim(), email,
                passwordEnc.encode(request.password()),
                Role.CUSTOMER);
        
        return repository.save(user);
    }


}
