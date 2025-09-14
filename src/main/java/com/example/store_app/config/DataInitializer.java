package com.example.store_app.config;

import com.example.store_app.entity.Role;
import com.example.store_app.repository.RoleRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;

    @PostConstruct
    public void init() {
        createRoleIfNotFound("USER");
        createRoleIfNotFound("ADMIN");

        // Также создаем другие возможные роли
        createRoleIfNotFound("MODERATOR");
    }

    private void createRoleIfNotFound(String name) {
        if (!roleRepository.existsByName(name)) {
            Role role = Role.builder()
                    .name(name)
                    .build();
            roleRepository.save(role);
            System.out.println("Created role: " + name);
        }
    }
}