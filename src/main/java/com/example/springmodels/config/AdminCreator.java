package com.example.springmodels.config;

import com.example.springmodels.models.ModelUser;
import com.example.springmodels.models.RoleEnum;
import com.example.springmodels.repos.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Set;

@Component
public class AdminCreator {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @EventListener
    public void createAdminUser(ApplicationReadyEvent event) {
        createUserIfNotExists("admin", "Admin123!", Set.of(RoleEnum.ADMIN, RoleEnum.MODERATOR, RoleEnum.USER), "Администратор");
        createUserIfNotExists("moderator", "Moderator123!", Set.of(RoleEnum.MODERATOR, RoleEnum.USER), "Модератор");
        createUserIfNotExists("user", "User123!", Set.of(RoleEnum.USER), "Пользователь");
    }

    private void createUserIfNotExists(String username, String password, Set<RoleEnum> roles, String roleName) {
        if (!userRepository.existsByUsername(username)) {
            ModelUser user = new ModelUser();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setActive(true);
            user.setRoles(roles);
            user.setLastActivity(LocalDateTime.now());

            userRepository.save(user);
            System.out.println(roleName + " создан: " + username + " / " + password);
        } else {
            System.out.println(roleName + " уже существует: " + username);
        }
    }
}