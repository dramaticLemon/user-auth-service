package com.join.tab.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.join.tab.domain.User;
import com.join.tab.repository.UserRepository;

@Service
public class UserService {
    
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
    }

    public List<User> allUsers() {
        return userRepository.findAll();
    }
}
