package com.join.tab.service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.join.tab.domain.Role;
import com.join.tab.domain.User;
import com.join.tab.dto.LoginUserDto;
import com.join.tab.dto.VerifyUserDto;
import com.join.tab.dto.form.SignupFormDto;
import com.join.tab.enums.RoleName;
import com.join.tab.event.UserAuthenticatedEvent;
import com.join.tab.repository.RoleRepository;
import com.join.tab.repository.UserRepository;
import com.join.tab.responses.LoginResponse;

import jakarta.mail.MessagingException;

@Service
public class AuthenticationService {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationService.class);

    private final RoleRepository roleRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    public AuthenticationService(
            UserRepository userRepository,
            AuthenticationManager authenticationManager,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            ApplicationEventPublisher applicationEventPublisher,
            RoleRepository roleRepository
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.applicationEventPublisher = applicationEventPublisher;
        this.roleRepository = roleRepository;
    }

    /**
     * Registration user
     * 
     * set password to encode password
     * set user.verification code (generate verification code)
     * set user.expire-verivication code
     * set user.enable to false until verification is compleat
     * and send email
     * @param input user data form registration (username, password ...)
     * @return User object (*saved)
     */
    public User signup(SignupFormDto input) {
        
         if (userRepository.findByEmail(input.getEmail()).isPresent()) {
                throw new RuntimeException("User with this email already exists");
        }

        User user = new User(input.getUsername(), input.getEmail(), passwordEncoder.encode(input.getPassword()));
        // user.setVerificationCode(generateVerificationCode());
        // user.setVerificationCodeExpiresAt(LocalDateTime.now().plusMinutes(15));
        user.setEnabled(true); // TODO: change to false when ucomment upper comment
        
        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
            .orElseThrow(() -> new RuntimeException("Role USER not found"));
        user.getRoles().add(userRole);

        // sendVerificationEmail(user);

        return userRepository.save(user);
    }

    /**
     * Authenticate user (after registration and verify by email code)
     * 
     * ifExists user
     * if User verification code by email
     * 
     * UsernamePsswordAuthenticationToken this is class present auth token in
     * Spring Boot Secutiry
     * AuthenticationManager as hight level interface finded provider -> DaoAuthenticationProvide,
     * this provider check hashed password in database and taked plain password (LoginUserDto.getPassword()),
     * also verify email 
     * @param input email and plain password
     * 
     * @return
     */
    public LoginResponse authenticate(LoginUserDto input) {

        User user = userRepository.findByEmail(input.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isEnabled()) {
            throw new RuntimeException("Account not verified. Please verify your account.");
        }

        
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        input.getEmail(),
                        input.getPassword()
                )
        );

        UserAuthenticatedEvent event = new UserAuthenticatedEvent(this, user);
        applicationEventPublisher.publishEvent(event);

        return new LoginResponse(event.getAccessToken(), event.getRefreshToken());
    }

    /**
     * Comparison of verification codes and change of table field states.
     * 
     * Find user.It tries to find a user by their email
     * Check uder. If the user is found, it proceeds.If not, th throw an error.
     * Check code expiration. It check if the verification code is still valid.
     * If the code has expired, it throws an error.
     * Compare codes. It compares the provided verification code with the one saved
     * for the users. Enable user: If the codes match, it sets the user's account to enabled (true), 
     * clears the verification code and its expiration date, and saves the user.
     * Handle errors: If the codes do not match, it throws an error.
     * @param input
     */
    public void verifyUser(VerifyUserDto input) {
        Optional<User> optionalUser = userRepository.findByEmail(input.getEmail());
        
        if (optionalUser.isPresent()) {

            User user = optionalUser.get();

            if (user.getVerificationCodeExpiresAt().isBefore(LocalDateTime.now())) {
                throw new RuntimeException("Verification code has expired");
            }

            if (user.getVerificationCode().equals(input.getVerificationCode())) {
                user.setEnabled(true);
                user.setVerificationCode(null);
                user.setVerificationCodeExpiresAt(null);
                userRepository.save(user);

            } else {
                throw new RuntimeException("Invalid verification code");
            }
            
        } else {
            throw new RuntimeException("User not found");
        }
    }

    /**
     * Resends a new verification code to the user's email.
     * 
     * It checs it he acoount is already enabled. If not, it generate
     * a new code, sets a new expiration time, ansd sends an email.
     * @param email The user's email address
     *
     */
    public void resendVerificationCode(String email) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            if (user.isEnabled()) {
                throw new RuntimeException("Account is already verified");
            }
            user.setVerificationCode(generateVerificationCode());
            user.setVerificationCodeExpiresAt(LocalDateTime.now().plusHours(1));
            sendVerificationEmail(user);
            userRepository.save(user);
        } else {
            throw new RuntimeException("User not found");
        }
    }

    private void sendVerificationEmail(User user) { //TODO: Update with company logo
        String subject = "Account Verification";
        String verificationCode = "VERIFICATION CODE " + user.getVerificationCode();
        String htmlMessage = "<html>"
                + "<body style=\"font-family: Arial, sans-serif;\">"
                + "<div style=\"background-color: #f5f5f5; padding: 20px;\">"
                + "<h2 style=\"color: #333;\">Welcome to our app!</h2>"
                + "<p style=\"font-size: 16px;\">Please enter the verification code below to continue:</p>"
                + "<div style=\"background-color: #fff; padding: 20px; border-radius: 5px; box-shadow: 0 0 10px rgba(0,0,0,0.1);\">"
                + "<h3 style=\"color: #333;\">Verification Code:</h3>"
                + "<p style=\"font-size: 18px; font-weight: bold; color: #007bff;\">" + verificationCode + "</p>"
                + "</div>"
                + "</div>"
                + "</body>"
                + "</html>";

        try {
            emailService.sendVerificationEmail(user.getEmail(), subject, htmlMessage);
        } catch (MessagingException e) {
            log.error("Failed send email: {}", e.getMessage(), e);
        }
    }

	/**
	 * generate varification code
	 * @return
	 */
    private String generateVerificationCode() {
        Random random = new Random();
        int code = random.nextInt(900000) + 100000;
        return String.valueOf(code);
    }
}
