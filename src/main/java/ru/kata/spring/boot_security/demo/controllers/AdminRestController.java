package ru.kata.spring.boot_security.demo.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ru.kata.spring.boot_security.demo.models.Role;
import ru.kata.spring.boot_security.demo.models.User;
import ru.kata.spring.boot_security.demo.services.RoleService;
import ru.kata.spring.boot_security.demo.services.UserService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class AdminRestController {

    private final UserService userService;
    private final RoleService roleService;

    public AdminRestController(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @GetMapping("/users")
    public List<UserResponse> getUsers() {
        return userService.getAllUsers().stream()
                .map(UserResponse::from)
                .collect(Collectors.toList());
    }

    @GetMapping("/users/{id}")
    public UserResponse getUser(@PathVariable Long id) {
        return UserResponse.from(requireUser(id));
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@RequestBody UserRequest request) {
        validate(request, true);
        userService.createUser(request.getFirstName(), request.getLastName(), request.getAge(),
                request.getUsername(), request.getPassword(), request.getRoleNames());

        User createdUser = userService.getUserByUsername(request.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(createdUser));
    }

    @PutMapping("/users/{id}")
    public UserResponse updateUser(@PathVariable Long id, @RequestBody UserRequest request) {
        validate(request, false);
        requireUser(id);
        userService.updateUser(id, request.getFirstName(), request.getLastName(), request.getAge(),
                request.getUsername(), request.getPassword(), request.getRoleNames());
        return UserResponse.from(requireUser(id));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        requireUser(id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/roles")
    public List<RoleResponse> getRoles() {
        return roleService.getAllRoles().stream()
                .map(RoleResponse::from)
                .collect(Collectors.toList());
    }

    private User requireUser(Long id) {
        User user = userService.getUserById(id);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        return user;
    }

    private void validate(UserRequest request, boolean passwordRequired) {
        if (request == null
                || isBlank(request.getFirstName())
                || isBlank(request.getLastName())
                || isBlank(request.getUsername())
                || (passwordRequired && isBlank(request.getPassword()))
                || request.getAge() < 0
                || request.getRoleNames() == null
                || request.getRoleNames().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid user data");
        }

        long matchingRoles = roleService.getRolesByNames(request.getRoleNames()).size();
        if (matchingRoles != request.getRoleNames().stream().distinct().count()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown role");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static class UserRequest {
        private String firstName;
        private String lastName;
        private int age;
        private String username;
        private String password;
        private List<String> roleNames;

        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public List<String> getRoleNames() { return roleNames; }
        public void setRoleNames(List<String> roleNames) { this.roleNames = roleNames; }
    }

    public static class UserResponse {
        private final Long id;
        private final String firstName;
        private final String lastName;
        private final int age;
        private final String username;
        private final List<String> roles;

        private UserResponse(User user) {
            this.id = user.getId();
            this.firstName = user.getFirstName();
            this.lastName = user.getLastName();
            this.age = user.getAge();
            this.username = user.getUsername();
            this.roles = user.getRoles().stream()
                    .map(Role::getName)
                    .sorted()
                    .collect(Collectors.toList());
        }

        public static UserResponse from(User user) { return new UserResponse(user); }
        public Long getId() { return id; }
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        public int getAge() { return age; }
        public String getUsername() { return username; }
        public List<String> getRoles() { return roles; }
    }

    public static class RoleResponse {
        private final Long id;
        private final String name;

        private RoleResponse(Role role) {
            this.id = role.getId();
            this.name = role.getName();
        }

        public static RoleResponse from(Role role) { return new RoleResponse(role); }
        public Long getId() { return id; }
        public String getName() { return name; }
    }
}
