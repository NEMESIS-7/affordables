package org.reynolds.uniaffordables.modules.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.reynolds.uniaffordables.modules.user.enums.Roles;
import org.reynolds.uniaffordables.modules.user.models.Users;
import org.reynolds.uniaffordables.modules.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

@Service
public class JWTService {
    private final UserRepository userRepository;

    @Value("${jwt.secret}")
    private String secretKey;

    public JWTService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public String generateRefreshToken(String username, Roles role, UUID userID) {
        long refreshTokenExp = 15552000000L;
        return generateToken(username, refreshTokenExp, role, userID);
    }

    public String generateToken(String username, long expirationTime, Roles role, UUID userId) {
        Users user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User with id " + userId + " not found"));

        Map<String, Object> claims = new HashMap<>();

        //todo fetch seller from seller table using user id

//        if(user.getSellers() != null){
//            claims.put("sellerID", user.getSellers().getSellerId().toString());
//        }
        claims.put("userID", user.getUserId().toString());
        claims.put("role", role);

        return Jwts.builder().claims().add(claims).subject(username).issuedAt(new Date(System.currentTimeMillis())).expiration(new Date(System.currentTimeMillis() + expirationTime)).and().signWith(getKey()).compact();
    }

    public UUID extractSellerId(String token) {
        Claims claims = extractAllClaim(token);



        if (claims.containsKey("sellerID")) {
            String sellerIdStr = claims.get("sellerID", String.class);
            if (sellerIdStr != null) {
                return UUID.fromString(sellerIdStr);
            }
        }
        return null;
    }

    public UUID extractUserId(String token) {
        Claims claims = extractAllClaim(token);
        if (claims.containsKey("userID")) {
            String userIDStr = claims.get("userID", String.class);
            if (userIDStr != null) {
                UUID userID = UUID.fromString(userIDStr);
                return userID;
            }
        }
        return null;
    }


    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaim(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaim(String token) {
        return Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token).getPayload();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public String extractRole(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role", String.class);
    }

    public UUID getUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String userToken = authHeader.substring(7);
        return extractUserId(userToken);
    }

    public UUID getSellerId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String userToken = authHeader.substring(7);
        return extractSellerId(userToken);
    }
}
