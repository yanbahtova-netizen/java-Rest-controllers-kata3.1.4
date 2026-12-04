package ru.kata.spring.boot_security.demo.configs;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import ru.kata.spring.boot_security.demo.models.Role;
import ru.kata.spring.boot_security.demo.models.User;
import ru.kata.spring.boot_security.demo.repositories.RoleRepository;
import ru.kata.spring.boot_security.demo.repositories.UserRepository;
import java.util.HashSet;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        Role adminRole = getOrCreateRole("ADMIN");
        Role userRole = getOrCreateRole("USER");

        createUserIfNotExists(
                "Admin",
                30,
                "admin",
                "admin123",
                adminRole
        );

        createUserIfNotExists(
                "User",
                25,
                "user",
                "user123",
                userRole
        );
    }

    private Role getOrCreateRole(String roleName) {
        return roleRepository.findAll().stream()
                .filter(role -> role.getName().equals(roleName))
                .findFirst()
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName(roleName);
                    return roleRepository.save(role);
                });
    }

    private void createUserIfNotExists(String name,
                                       int age,
                                       String username,
                                       String password,
                                       Role role) {

        if (userRepository.findByUsername(username) == null) {
            User user = new User();

            user.setName(name);
            user.setAge(age);
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setRoles(new HashSet<>(java.util.Set.of(role)));

            userRepository.save(user);
        }
    }
}
