package com.join.tab.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.join.tab.domain.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

	Optional<RefreshToken> findByToken(String token);
}
