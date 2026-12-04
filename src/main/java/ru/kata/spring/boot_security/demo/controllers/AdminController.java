package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.kata.spring.boot_security.demo.models.Role;
import ru.kata.spring.boot_security.demo.models.User;
import ru.kata.spring.boot_security.demo.services.RoleService;
import ru.kata.spring.boot_security.demo.services.UserService;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserService userService,
                           RoleService roleService,
                           PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String showUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "users";
    }

    @GetMapping("/new")
    public String showNewUserForm(Model model) {
        model.addAttribute("roles", roleService.getAllRoles());
        return "new";
    }

    @PostMapping("/new")
    public String addUser(@RequestParam("name") String name,
                          @RequestParam("age") int age,
                          @RequestParam("username") String username,
                          @RequestParam("password") String password,
                          @RequestParam("roleNames") List<String> roleNames) {

        User user = new User();
        user.setName(name);
        user.setAge(age);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));

        Set<Role> roles = roleService.getAllRoles().stream()
                .filter(role -> roleNames.contains(role.getName()))
                .collect(Collectors.toSet());

        user.setRoles(roles);

        userService.saveUser(user);

        return "redirect:/admin";
    }

    @GetMapping("/edit")
    public String editUser(@RequestParam("id") Long id, Model model) {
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

        return "edit";
    }

    @PostMapping("/edit")
    public String updateUser(
            @RequestParam("id") Long id,
            @RequestParam("name") String name,
            @RequestParam("age") int age,
            @RequestParam("username") String username,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam("roleNames") List<String> roleNames) {

        User user = userService.getUserById(id);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        user.setName(name);
        user.setAge(age);
        user.setUsername(username);

        if (password != null && !password.isBlank()) {
            user.setPassword(passwordEncoder.encode(password));
        }

        Set<Role> roles = roleService.getAllRoles().stream()
                .filter(role -> roleNames.contains(role.getName()))
                .collect(Collectors.toSet());

        user.setRoles(roles);

        userService.saveUser(user);

        return "redirect:/admin";
    }

    @PostMapping("/delete")
    public String deleteUser(@RequestParam("id") Long id) {
        userService.deleteUser(id);
        return "redirect:/admin";
    }
}
