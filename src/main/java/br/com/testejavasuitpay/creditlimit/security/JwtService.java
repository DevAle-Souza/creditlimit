package br.com.testejavasuitpay.creditlimit.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Component
public class JwtService {

	private final Key key;
	private final long accessTtlSeconds;
	private final long refreshTtlSeconds;

	public JwtService(
			@Value("${app.jwt.secret}") String secret,
			@Value("${app.jwt.access-ttl-seconds:900}") long accessTtlSeconds,
			@Value("${app.jwt.refresh-ttl-seconds:2592000}") long refreshTtlSeconds) {
		this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
		this.accessTtlSeconds = accessTtlSeconds;
		this.refreshTtlSeconds = refreshTtlSeconds;
	}

	public String generateAccess(String subject, String rolesCsv) {
		return build(subject, rolesCsv, accessTtlSeconds);
	}

	public String generateRefresh(String subject) {
		return build(subject, null, refreshTtlSeconds);
	}

	private String build(String sub, String rolesCsv, long ttlSec) {
		Instant now = Instant.now();
		JwtBuilder builder = Jwts.builder()
				.setSubject(sub)
				.setIssuedAt(Date.from(now))
				.setExpiration(Date.from(now.plusSeconds(ttlSec)))
				.signWith(key, SignatureAlgorithm.HS256);
		if (rolesCsv != null) builder.addClaims(Map.of("roles", rolesCsv));
		return builder.compact();
	}

	public Jws<Claims> parse(String token) {
		return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
	}
}


