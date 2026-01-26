package org.mesik.user.service;

import org.mesik.user.domain.entity.User;
import org.springframework.stereotype.Service;

/**
 * JWT 토큰 생성/검증 서비스
 * Task 2.2에서 상세 구현 예정
 */
@Service
public class JwtService {

    /**
     * Access Token 생성
     */
    public String generateAccessToken(User user) {
        // Task 2.2에서 RS256 기반 구현 예정
        return "temporary-access-token";
    }

    /**
     * Access Token 만료 시간 (초 단위)
     */
    public Long getAccessTokenExpiry() {
        return 900L; // 15분
    }
}
