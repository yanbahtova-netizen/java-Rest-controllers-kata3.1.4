package ru.kata.spring.boot_security.demo.services;

import ru.kata.spring.boot_security.demo.models.User;

import java.util.List;

public interface UserService {

    List<User> getAllUsers();

    User getUserById(Long id);

    void saveUser(User user);

    void updateUser(
        Long id,
        String firstName,
        String lastName,
        int age,
        String username,
        String rawPassword,
        List<String> roleNames);

    void deleteUser(Long id);

    User getUserByUsername(String username);

    void createUser(
        String firstName,
        String lastName,
        int age,
        String username,
        String rawPassword,
        List<String> roleNames);

}
