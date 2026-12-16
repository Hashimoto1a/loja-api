package com.hashimoto1a.loja_api.config;

import com.hashimoto1a.loja_api.enums.Role;
import com.hashimoto1a.loja_api.model.User;
import com.hashimoto1a.loja_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements ApplicationRunner{

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminInitializer(UserRepository repository, PasswordEncoder passwordEncoder,
                            @Value("${app.admin.email}") String email,
                            @Value("${app.admin.password}") String password) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args){
        if (repository.existsByEmail(email)){
            return;
        }
        repository.save(new User("Administrator", email,passwordEncoder.encode(password), Role.ADMIN));
    }
}
