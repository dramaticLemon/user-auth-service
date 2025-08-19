package com.join.tab.listener;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.join.tab.CustomUserDetails;
import com.join.tab.domain.RefreshToken;
import com.join.tab.domain.User;
import com.join.tab.event.UserAuthenticatedEvent;
import com.join.tab.service.JwtService;
import com.join.tab.service.RefreshTokenService;

@Component
public class TokenGenerationListener{

	private final RefreshTokenService refreshTokenService;
	private final JwtService jwtService;
	
	public TokenGenerationListener(JwtService jwtService, RefreshTokenService refreshTokenService) {
		this.refreshTokenService = refreshTokenService;
		this.jwtService = jwtService;
	}
	
	@EventListener
	public void onUserAuthenticated(UserAuthenticatedEvent event) {

		User user = event.getUser();
		CustomUserDetails userDetails = new CustomUserDetails(user);

		String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

		RefreshToken refreshTokenEntity = new RefreshToken();
		refreshTokenEntity.setToken(refreshToken);
		refreshTokenEntity.setUser(user);
		LocalDateTime expireTime = LocalDateTime.now().plus(jwtService.getExpirationTimeRefresh(), ChronoUnit.MILLIS);

		refreshTokenService.saveNewToken(user, refreshToken, expireTime);

		event.setAccessToken(accessToken);
		event.setRefreshToken(refreshToken);
	}
}

