package com.example.demo.config;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.ConcurrentHashMap.KeySetView;

import javax.crypto.SecretKey;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Component

public class JwtUntil {
	
	@Value("${jwt.secret}")
	private String jwtSecret;
	@Value("${jwt.expiration}")
	private int jwtExpiration;
	
	private SecretKey key;
	@PostConstruct
	public void init() {
		this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
	}
	
	public String generateToken(String username)
	{
		return Jwts.builder()
				.subject(username)
				.issuedAt(new Date())
				.expiration(new Date((new Date()).getTime() + jwtExpiration) )
				.signWith(key)
				.compact();
	}
	
	public String getUserFromToken(String token)
	{
		return Jwts.parser().verifyWith(key).build()
				.parseSignedClaims(token)
				.getPayload()
				.getSubject();
				
	}
	public boolean validateJwtToken(String token)
	{
		try {
			Jwts.parser().verifyWith(key).build()
			.parseSignedClaims(token);
			return true;
		}
		catch(Exception e)
		{
			LoggerFactory.getLogger("errore sul token" + e.getMessage());
		}
		return false;
	}

}
