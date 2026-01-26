package org.mesik.user.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.user.config.JwtProperties;
import org.mesik.user.domain.entity.User;
import org.mesik.user.exception.InvalidTokenException;
import org.mesik.user.exception.TokenExpiredException;
import org.springframework.stereotype.Service;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Date;

/**
 * JWT 토큰 생성/검증 서비스
 * RS256 알고리즘 사용
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    private final RSAPrivateKey privateKey;
    private final RSAPublicKey publicKey;
    private final JwtProperties jwtProperties;

    /**
     * Access Token 생성
     *
     * @param user 사용자 엔티티
     * @return JWT Access Token
     */
    public String generateAccessToken(User user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtProperties.getAccessTokenExpiry().toMillis());

        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("email", user.getEmail())
                .claim("role", "USER")
                .issuedAt(now)
                .expiration(expiry)
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    /**
     * 토큰 검증
     *
     * @param token JWT 토큰
     * @return 유효 여부
     * @throws TokenExpiredException   토큰 만료 시
     * @throws InvalidTokenException   유효하지 않은 토큰 시
     */
    public boolean validateToken(String token) {
        if (token == null || token.isBlank()) {
            throw new InvalidTokenException("토큰이 비어있습니다");
        }

        try {
            Jwts.parser()
                    .verifyWith(publicKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.debug("Token expired: {}", e.getMessage());
            throw new TokenExpiredException();
        } catch (MalformedJwtException | SignatureException | IllegalArgumentException e) {
            log.debug("Invalid token: {}", e.getMessage());
            throw new InvalidTokenException();
        }
    }

    /**
     * 토큰에서 Claims 추출
     *
     * @param token JWT 토큰
     * @return Claims
     */
    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 토큰에서 사용자 ID 추출
     *
     * @param token JWT 토큰
     * @return 사용자 ID
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = getClaims(token);
        return Long.parseLong(claims.getSubject());
    }

    /**
     * Access Token 만료 시간 (초 단위)
     */
    public Long getAccessTokenExpiry() {
        return jwtProperties.getAccessTokenExpirySeconds();
    }
}
