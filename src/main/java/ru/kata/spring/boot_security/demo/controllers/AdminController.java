package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.models.Role;
import ru.kata.spring.boot_security.demo.models.User;
import ru.kata.spring.boot_security.demo.services.RoleService;
import ru.kata.spring.boot_security.demo.services.UserService;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;

    public AdminController(UserService userService,
                           RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping
    public String showUsers(Model model, Authentication authentication) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("roles", roleService.getAllRoles());
        addCurrentUser(model, authentication);
        return "users";
    }

    @GetMapping("/new")
    public String showNewUserForm(Model model, Authentication authentication) {
        model.addAttribute("roles", roleService.getAllRoles());
        addCurrentUser(model, authentication);
        return "new";
    }

    @PostMapping("/new")
    public String addUser(@RequestParam("firstName") String firstName,
                          @RequestParam("lastName") String lastName,
                          @RequestParam("age") int age,
                          @RequestParam("newUserEmail") String username,
                          @RequestParam("newUserPassword") String password,
                          @RequestParam("roleNames") List<String> roleNames) {
        userService.createUser(firstName, lastName, age, username, password, roleNames);
        return "redirect:/admin";
    }

    @GetMapping("/edit")
    public String editUser(@RequestParam("id") Long id, Model model,
                           Authentication authentication) {
        User user = userService.getUserById(id);

        if (user == null) {
            throw new RuntimeException("User not found");
        }
        model.addAttribute("user", user);
        model.addAttribute("roles", roleService.getAllRoles());
        model.addAttribute("userRoleNames",
                user.getRoles().stream()
                        .map(Role::getName)
                        .collect(Collectors.toSet()));
        addCurrentUser(model, authentication);
        return "edit";
    }

    @PostMapping("/edit")
    public String updateUser(
            @RequestParam("id") Long id,
            @RequestParam("firstName") String firstName,
            @RequestParam("lastName") String lastName,
            @RequestParam("age") int age,
            @RequestParam("username") String username,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam("roleNames") List<String> roleNames) {
        userService.updateUser(id, firstName, lastName, age, username, password, roleNames);
        return "redirect:/admin";
    }

    @PostMapping("/delete")
    public String deleteUser(@RequestParam("id") Long id) {
        userService.deleteUser(id);
        return "redirect:/admin";
    }

    private void addCurrentUser(Model model, Authentication authentication) {
        model.addAttribute("currentUser", authentication.getName());
        model.addAttribute("currentRoles", authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority().replace("ROLE_", ""))
                .collect(Collectors.joining(" ")));
    }
}
