package com.join.tab.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.join.tab.CustomUserDetails;
import com.join.tab.domain.User;
import com.join.tab.dto.UserDto;
import com.join.tab.exception.UserNotFoundException;
import com.join.tab.repository.UserRepository;

@Service
public class UserService {
    
    @Value("${default.password}")
    private String defaultPassword;

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));

        return toDto(user);
        
    }
    public List<User> allUsers() {
        return userRepository.findAll();
    }

    public Page<UserDto> allUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
            .map(this::toDto);
    }
    
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
        userRepository.delete(user);
    }

    @Transactional
    public UserDto enableUser(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
        user.setEnabled(true);
        User saved = userRepository.save(user);

        return toDto(saved);
    }

     private UserDto toDto(User user) {
        return new UserDto(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getRoles().stream()
                .map(role -> role.getName().name())
                .collect(Collectors.toSet()),
            user.getCreatedAt(),
            user.getLastLogin()
        );
    }

    @Transactional
    public UserDto disableUser(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
        user.setEnabled(false);
        User saved = userRepository.save(user);

        return toDto(saved);
    }

    @Transactional
    public UserDto passwordToDefault(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
       user.setHashPassword(passwordEncoder.encode(defaultPassword));
       User saved = userRepository.save(user);

       return toDto(saved);
    }

     public UserDto getCurrentUser(CustomUserDetails userDetails) {
        User user = userDetails.getUser();
        return toDto(user);
    }
}
