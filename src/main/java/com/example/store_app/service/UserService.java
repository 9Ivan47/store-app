package com.example.store_app.service;

import com.example.store_app.entity.Role;
import com.example.store_app.entity.User;
import com.example.store_app.repository.RoleRepository;
import com.example.store_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Optional<User> registerUser(String username, String password, String email, String roleName) {
        if (userRepository.existsByUsername(username)) {
            return Optional.empty();
        }

        // Получаем роль из базы данных
        Role role = roleRepository.findByName(roleName.toUpperCase())
                .orElseGet(() -> {
                    // Если роли нет - создаем ее
                    Role newRole = Role.builder()
                            .name(roleName.toUpperCase())
                            .build();
                    return roleRepository.save(newRole);
                });

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .email(email)
                .enabled(true)
                .roles(Collections.singleton(role))
                .build();

        return Optional.of(userRepository.save(user));
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
}