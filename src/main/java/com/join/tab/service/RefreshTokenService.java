package com.join.tab.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.join.tab.domain.RefreshToken;
import com.join.tab.domain.User;
import com.join.tab.repository.RefreshTokenRepository;

@Service
public class RefreshTokenService{
	
	private final RefreshTokenRepository tokenRepository;

	public RefreshTokenService(RefreshTokenRepository tokenRepository) {
		this.tokenRepository = tokenRepository;
	}

	public RefreshToken findAndValidateToken(String token) {
		RefreshToken tokenEntity = tokenRepository.findByToken(token)
            .orElseThrow(() -> new RuntimeException("Refresh token not found"));

		if (tokenEntity.getExpiresAt().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(tokenEntity);
            throw new RuntimeException("Refresh token expired. Please log in again.");
        }
        
        return tokenEntity;
	}

	public RefreshToken saveNewToken(User user, String newToken, LocalDateTime expireTime) {
        RefreshToken tokenEntity = new RefreshToken();
        tokenEntity.setToken(newToken);
        tokenEntity.setUser(user);
        tokenEntity.setExpiresAt(expireTime);
        return tokenRepository.save(tokenEntity);
    }

	public RefreshToken validateToken(String token) {
		RefreshToken entity = tokenRepository.findByToken(token)
			.orElseThrow(() -> new RuntimeException("refresh token not found"));
		
		if (entity.getExpiresAt().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(entity);
            throw new RuntimeException("Refresh token expired");
        }

        return entity;

	}

	public RefreshToken rotateToken(RefreshToken entity, String newToken, LocalDateTime newExpireTime) {
        entity.setToken(newToken);
        entity.setExpiresAt(newExpireTime);
        return tokenRepository.save(entity);
    }
}
