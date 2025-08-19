package com.join.tab.controller;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.join.tab.domain.User;
import com.join.tab.dto.LoginUserDto;
import com.join.tab.dto.RegisterUserDto;
import com.join.tab.dto.VerifyUserDto;
import com.join.tab.event.RefreshTokenRequestEvent;
import com.join.tab.responses.LoginResponse;
import com.join.tab.service.AuthenticationService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RequestMapping("/auth")
@RestController
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final ApplicationEventPublisher applicatoinEventPublisher;

    public AuthenticationController(AuthenticationService authenticationService, ApplicationEventPublisher applicationEventPublisher) {
        this.authenticationService = authenticationService;
        this.applicatoinEventPublisher = applicationEventPublisher;
    }

    @PostMapping("/signup")
    public ResponseEntity<User> register(@RequestBody RegisterUserDto registerUserDto) {
        User registeredUser = authenticationService.signup(registerUserDto);
        return ResponseEntity.ok(registeredUser);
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
    public ResponseEntity<LoginResponse> authenticate(

        @RequestBody LoginUserDto loginUserDto,
        HttpServletResponse response){

        LoginResponse loginResponse = authenticationService.authenticate(loginUserDto);
        response.setHeader("Authorization", "Bearer " + loginResponse.getAccessToken());
        response.setHeader("Access-Control-Expose-Headers", "Authorization");

        Cookie refreshCookie = new Cookie("refresh-token", loginResponse.getRefreshToken());
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(true);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(refreshCookie);

        return ResponseEntity.ok().build();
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
