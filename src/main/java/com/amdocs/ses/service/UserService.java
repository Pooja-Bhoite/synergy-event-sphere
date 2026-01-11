package com.amdocs.ses.service;

import com.amdocs.ses.model.User;
import com.amdocs.ses.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public Optional<User> validateLogin(String email, String password) {
        return userRepository.findByEmailAndPassword(email, password);  // Login validation
    }

    public void registerUser(String name, String email, String password, String role) {
        User user = new User(name, email, password, role);
        userRepository.save(user);  // Save user after registration
    }

    public User findUserById(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
