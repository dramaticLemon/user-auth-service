package com.join.tab.listener;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.join.tab.CustomUserDetails;
import com.join.tab.domain.RefreshToken;
import com.join.tab.domain.User;
import com.join.tab.event.RefreshTokenRequestEvent;
import com.join.tab.service.JwtService;
import com.join.tab.service.RefreshTokenService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RefreshTokenListener{
	
	private static final Logger log = LoggerFactory.getLogger(RefreshTokenListener.class);

	private final JwtService jwtService;
	private final RefreshTokenService refreshTokenService;

	public RefreshTokenListener(JwtService jwtService, RefreshTokenService refreshTokenService) {
		this.jwtService = jwtService;
		this.refreshTokenService = refreshTokenService;
	}

	@EventListener
	public void onRefreshTokenRequest(RefreshTokenRequestEvent event) {
		HttpServletRequest request = event.getRequest();
		HttpServletResponse response = event.getResponse();

		Cookie[] cookies = request.getCookies();
        if (cookies == null) return;

		String refreshToken = Arrays.stream(cookies)
                .filter(c -> "refresh-token".equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
		
		if (refreshToken == null) return;
		
		try {
			RefreshToken tokenEntity = refreshTokenService.validateToken(refreshToken);
			
			User user = tokenEntity.getUser();
			CustomUserDetails userDetails = new CustomUserDetails(user);

			String newAccessToken = jwtService.generateAccessToken(userDetails);
			String newRefreshToken = jwtService.generateRefreshToken(userDetails);
			LocalDateTime expireTime = LocalDateTime.now().plus(jwtService.getExpirationTimeRefresh(), ChronoUnit.MILLIS);

			refreshTokenService.rotateToken(tokenEntity, newRefreshToken, expireTime);

			Cookie newCookie = new Cookie("refresh-token", newRefreshToken);
			newCookie.setHttpOnly(true);
			newCookie.setSecure(true);
			newCookie.setPath("/");
			newCookie.setMaxAge((int) ChronoUnit.SECONDS.between(LocalDateTime.now(), expireTime));
			response.addCookie(newCookie);

			response.setHeader("Authorization", "Bearer " + newAccessToken);
			response.setHeader("Access-Control-Expose-Headers", "Authorization");

		} catch (RuntimeException e) {
			log.error("Error refreshing token: {}", e.getMessage(), e);
		}

	}
}
