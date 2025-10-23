package com.example.springmodels.controllers;

import com.example.springmodels.models.ModelUser;
import com.example.springmodels.models.RoleEnum;
import com.example.springmodels.repos.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.regex.Pattern;

@Controller
public class RegistrationController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]");

    @GetMapping("/registration")
    public String regView(Model model) {
        model.addAttribute("user", new ModelUser());
        return "regis";
    }

    @PostMapping("/registration")
    public String reg(@Valid @ModelAttribute("user") ModelUser user,
                      BindingResult result,
                      Model model) {
        if (result.hasErrors()) {
            return "regis";
        }

        if (userRepository.existsByUsername(user.getUsername())) {
            model.addAttribute("message", "Пользователь с таким логином уже существует");
            return "regis";
        }

        String password = user.getPassword();
        if (password.length() < 6) {
            model.addAttribute("message", "Пароль должен содержать минимум 6 символов");
            return "regis";
        }

        if (!SPECIAL_CHAR_PATTERN.matcher(password).find()) {
            model.addAttribute("message", "Пароль должен содержать хотя бы один специальный символ");
            return "regis";
        }

        user.setActive(true);
        user.setRoles(Collections.singleton(RoleEnum.USER));
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setLastActivity(LocalDateTime.now());
        userRepository.save(user);

        return "redirect:/login?success";
    }
}