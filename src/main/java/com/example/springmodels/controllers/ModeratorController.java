package com.example.springmodels.controllers;

import com.example.springmodels.models.ModelUser;
import com.example.springmodels.repos.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/moderator")
@PreAuthorize("hasAnyAuthority('MODERATOR', 'ADMIN')")
public class ModeratorController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/dashboard")
    public String moderatorDashboard(Model model) {
        List<ModelUser> users = (List<ModelUser>) userRepository.findAll();
        long activeUsers = users.stream().filter(ModelUser::isActive).count();

        model.addAttribute("role", "MODERATOR");
        model.addAttribute("message", "Добро пожаловать в панель модератора!");
        model.addAttribute("totalUsers", users.size());
        model.addAttribute("activeUsers", activeUsers);
        return "moderator/dashboard";
    }

    @GetMapping("/management")
    public String userManagement(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "moderator/management";
    }

    @GetMapping("/users")
    public String viewUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "moderator/users";
    }
}