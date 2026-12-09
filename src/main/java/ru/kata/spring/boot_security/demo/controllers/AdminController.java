package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @GetMapping
    public String showUsers(Model model, Authentication authentication) {
        addCurrentUser(model, authentication);
        return "users";
    }

    @GetMapping("/new")
    public String showNewUserForm(Model model, Authentication authentication) {
        addCurrentUser(model, authentication);
        return "new";
    }

    private void addCurrentUser(Model model, Authentication authentication) {
        model.addAttribute("currentUser", authentication.getName());
        model.addAttribute("currentRoles", authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority().replace("ROLE_", ""))
                .collect(Collectors.joining(" ")));
    }
}
