package com.example.departmentalstore.service;

import com.example.departmentalstore.model.User;
import com.example.departmentalstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // Signup method
    public boolean signup(User user) {
        if(userRepository.findByUsername(user.getUsername()).isPresent()) {
            return false; // username exists
        }
        userRepository.save(user);
        return true;
    }

    // Login method
    public boolean login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        return userOpt.isPresent() && userOpt.get().getPassword().equals(password);
    }
}
