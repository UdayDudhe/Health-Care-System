package com.cdac.rest.security;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.cdac.rest.entities.LoginEntity;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private static final Logger log = LoggerFactory.getLogger(JwtService.class);

	private final SecretKey signingKey;
	private final long expirationMs;

	public JwtService(
			@Value("${app.jwt.secret:}") String configuredSecret,
			@Value("${app.jwt.expiration-ms:86400000}") long expirationMs) {
		this.signingKey = buildSigningKey(configuredSecret);
		this.expirationMs = expirationMs;
	}

	private SecretKey buildSigningKey(String configuredSecret) {
		if (configuredSecret == null || configuredSecret.isBlank()) {
			byte[] randomKey = new byte[32];
			new SecureRandom().nextBytes(randomKey);
			log.warn("JWT_SECRET is not set; using an ephemeral random signing key. Tokens will reset on restart.");
			return Keys.hmacShaKeyFor(randomKey);
		}
		byte[] bytes = configuredSecret.getBytes(StandardCharsets.UTF_8);
		if (bytes.length < 32) {
			throw new IllegalStateException("app.jwt.secret must be at least 32 bytes long");
		}
		return Keys.hmacShaKeyFor(bytes);
	}

	public String generateToken(LoginEntity login) {
		Instant now = Instant.now();
		String roleName = login.getRole_id() != null ? login.getRole_id().getRolename().toUpperCase() : "USER";
		int roleId = login.getRole_id() != null ? login.getRole_id().getRoleid() : 0;

		return Jwts.builder()
				.subject(login.getUsername())
				.claim("loginId", login.getLogin_id())
				.claim("roleId", roleId)
				.claim("role", roleName)
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plusMillis(expirationMs)))
				.signWith(signingKey)
				.compact();
	}

	public Optional<AuthenticatedUser> parseToken(String token) {
		try {
			Claims claims = Jwts.parser()
					.verifyWith(signingKey)
					.build()
					.parseSignedClaims(token)
					.getPayload();

			String username = claims.getSubject();
			Integer loginId = claims.get("loginId", Integer.class);
			Integer roleId = claims.get("roleId", Integer.class);
			String roleName = claims.get("role", String.class);

			if (username == null || loginId == null || roleName == null) {
				return Optional.empty();
			}
			return Optional.of(new AuthenticatedUser(loginId, username, roleId != null ? roleId : 0, roleName));
		} catch (JwtException | IllegalArgumentException ex) {
			return Optional.empty();
		}
	}
}
