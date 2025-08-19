package com.join.tab.service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${security.jwt.secret-key}")
    private String secretKey;

    @Value("${security.jwt.expiration-time-access}")
    private Long jwtExpirationAccess;

	@Value("${security.jwt.expiration-time-refresh}")
	private Long jwtExpirationRefresh;

	// extract information 

	/**
	 * Назначение: Извлекает все claims (данные, пары ключ-значение) из JWT.
	 * iss - кто выдал токен
	 * sub - атрибут по которому нужно искать объект
	 * ext - время истечение токена
	 * 
	 * Создает парсер JWT с секретным ключом
	 * Проверяет подпись токена.
	 * Возвращает тело токена (Claims).
	 * @param token
	 * @return
	 */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

	/**
	 * Общий метод для извлечения любой информации из JWT
	 * 
	 * Получает все claims через ExtractAllClaims(token)
	 * применяеть переданную функцию claimResolver для извлечения конкретного значения
	 * например (username, excpiration, roles)
	 * @param <T>
	 * @param token
	 * @param claimResolver
	 * @return
	 */
    public <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

	/**
	 * extract name or email from jwt
	 * 
	 * {
	 * 	other-field : value
	 * 	sub : recorded-user-email !!!
	 * 	other-field : value
	 * }
	 * 
	 * @param token
	 * @return
	 */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

	/**
	 * Назначение: Извлекает дату окончания срока действия токена.
	 * 
	 * Как работает: Использует метод extractClaim и обращается к Claims::getExpiration.
	 * @param token
	 * @return
	 */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

	// created token 

	

	/**
	 * Основная функция для создания токена
	 * 
	 * setClaims(extraClaims) — добавляет все дополнительные поля, например роли.
	 * setSubject(userDetails.getUsername()) — указывает, кто владелец токена.
	 * setIssuedAt(...) — время создания токена.
	 * setExpiration(...) — время жизни токена (jwtExpiration в миллисекундах).
	 * signWith(...) — подписывает токен секретным ключом.
	 * compact() — формирует строку JWT.
	 * @param extraClaims
	 * @param userDetails
	 * @param expiration
	 * @return
	 */
    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            Long expiration
    ) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

	/**
	 * Назначение: Проверяет валидность токена.
	 * 
	 * Проверяет, что username из токена совпадает с фактическим пользователем.
	 * Проверяет, что токен не истек (!isTokenExpired(token)).
	 * @param token
	 * @param userDetails
	 * @return
	 */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

	/**
	 * Назначение: Проверяет, истек ли токен.
	 * 
	 * Как работает: Сравнивает дату окончания срока действия токена с текущей датой.
	 * @param token
	 * @return
	 */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

	public boolean isAccessToken(String token) {
		String type = extractClaim(token, claims -> claims.get("token_type", String.class));
		return "access".equals(type);
	}
	
	public boolean isRefreshToken(String token) {
		String type = extractClaim(token, claims -> claims.get("token_type", String.class));
		return "refresh".equals(type);
	}
	
	/**
	 * Назначение: Генерирует объект Key для подписи JWT.
	 * 
	 * Декодирует секретный ключ из Base64.
	 * Создает ключ HMAC для подписи токена.
	 * @return
	 */
    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

	public Long getExpirationTimeAccess() {
		return jwtExpirationAccess;
	}

	public Long getExpirationTimeRefresh() {
		return jwtExpirationRefresh;
	}


	/**
	 * Creare refresh token
	 * Use this to get a new access token
	 * @param userDetails
	 * @return
	 */
	public String generateRefreshToken(UserDetails userDetails) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("token_type", "refresh"); 
		return buildToken(claims, userDetails, jwtExpirationRefresh);
	}

	/**
	 * Create access token
	 * @param userDetails
	 * @return
	 */
	public String generateAccessToken(UserDetails userDetails) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("token_type", "access");
		return buildToken(claims, userDetails, jwtExpirationAccess);
	}


}
