package com.join.tab.controller;

import java.util.Map;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.join.tab.dto.LoginUserDto;
import com.join.tab.dto.VerifyUserDto;
import com.join.tab.dto.form.LoginFormDto;
import com.join.tab.dto.form.SignupFormDto;
import com.join.tab.event.RefreshTokenRequestEvent;
import com.join.tab.responses.LoginResponse;
import com.join.tab.service.AuthenticationService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final ApplicationEventPublisher applicatoinEventPublisher;

    public AuthenticationController(AuthenticationService authenticationService, ApplicationEventPublisher applicationEventPublisher) {
        this.authenticationService = authenticationService;
        this.applicatoinEventPublisher = applicationEventPublisher;
    }

    @GetMapping("/home")
    public String home() {
        return "home";
    }


    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("registerUser", new SignupFormDto());
        return "signup";
    }

    @PostMapping("/signup")
    public String signup(
        @Valid @ModelAttribute("registerUser") SignupFormDto signupForm,
        BindingResult bindingResult,
        Model model
    ) {
        // если есть ошибки валидации
        if (bindingResult.hasErrors()) {
            return "signup";
        }
        try {
            authenticationService.signup(signupForm);
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("registrationError", e.getMessage());
            return "signup";
        }
    }


    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("registerUser", new LoginFormDto());
        return "login";
    }

    /**
     * take user info (email, password), verificate it
     * Create access token and set to header
     * Create refresh token, save to database and set to Cookie
     * @param loginUserDto
     * @param response
     * @return
     */
    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginUserDto loginUserDto) {
        try {
            LoginResponse loginResponse = authenticationService.authenticate(loginUserDto);
            return ResponseEntity.ok(Map.of("accessToken", loginResponse.getAccessToken()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/protected-data")
    @ResponseBody
    public ResponseEntity<Map<String, String>> getProtectData(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "forbidden"));
        }
        return ResponseEntity.ok(Map.of("massage", "welcome", "user", authentication.getName()));
    }


    @PostMapping("/verify")
    public ResponseEntity<?> verifyUser(@RequestBody VerifyUserDto verifyUserDto) {
        try {
            authenticationService.verifyUser(verifyUserDto);
            return ResponseEntity.ok("Account verified successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/resend")
    public ResponseEntity<?> resendVerificationCode(@RequestParam String email) {
        try {
            authenticationService.resendVerificationCode(email);
            return ResponseEntity.ok("Verification code sent");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Non accessable point. User cookie to take refresh token. Than udpate access token
     * and refresh token into database
     * @param request
     * @param response
     * @return
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(
        HttpServletRequest request,
        HttpServletResponse response) {
            
            applicatoinEventPublisher.publishEvent(new RefreshTokenRequestEvent(this, request, response));
            return ResponseEntity.ok().build();
    }
}
