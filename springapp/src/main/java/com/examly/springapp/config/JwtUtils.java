package com.examly.springapp.config;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {

    @Value("${API_JWT_SECRET}")
    private String secret;

    public String getKey() {

    return secret;

    }

    public Claims extractAllClaims(String token){

    return Jwts.parserBuilder()

    .setSigningKey(Keys.hmacShaKeyFor(Decoders.BASE64.decode(getKey())))

    .build()

    .parseClaimsJws(token)

    .getBody();

    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver){

    final Claims claims = extractAllClaims(token);

    return claimsResolver.apply(claims);

    }

    public String extractEmail(String token){

    return extractClaim(token, Claims::getSubject);

    }

    public Date extractExpiration(String token){

    return extractClaim(token, Claims::getExpiration);

    }

    public boolean isTokenExpired(String token){

    return extractExpiration(token).before(new Date());

    }

    public String createToken(Map<String, Object> claims, String subject){

    return Jwts.builder()

    .setClaims(claims)

    .setSubject(subject)

    .setIssuedAt(new Date(System.currentTimeMillis()))

    .setExpiration(new Date(System.currentTimeMillis() + 1000*60*60))

    .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(getKey())), SignatureAlgorithm.HS256)

    .compact();

    }

    public String generateToken(String username){

    Map<String, Object> claims = new HashMap<>();

    return createToken(claims, username);

    }

    public boolean validateToken(String token, UserDetails userDetails){

    String email = extractEmail(token);

    return (email.equals(userDetails.getUsername()))  && !isTokenExpired(token);  // getUsername() returns email 

    }

}
