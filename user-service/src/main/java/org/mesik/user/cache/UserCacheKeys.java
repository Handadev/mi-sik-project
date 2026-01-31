package org.mesik.user.cache;

/**
 * User 서비스의 캐시 키 유틸리티.
 * 사용자 프로필, JWT 검증, Refresh Token 관련 캐시 키를 생성합니다.
 */
public final class UserCacheKeys {

    public static final String TTL_PREFIX = "user:";
    private static final String REFRESH_PREFIX = TTL_PREFIX + "refresh:";
    private static final String JWT_VERIFY_PREFIX = "jwt:verify:";

    private UserCacheKeys() {
        // 유틸리티 클래스이므로 인스턴스 생성 방지
    }

    /**
     * 사용자 프로필 캐시 키를 생성합니다.
     *
     * @param userId 사용자 ID
     * @return user:{userId}:profile 형식의 캐시 키
     * @throws IllegalArgumentException userId가 null이거나 빈 문자열인 경우
     */
    public static String userProfile(String userId) {
        validateNotBlank(userId, "User ID");
        return TTL_PREFIX + userId + ":profile";
    }

    /**
     * JWT 검증 결과 캐시 키를 생성합니다.
     *
     * @param userId 사용자 ID
     * @return user:{userId}:jwt 형식의 캐시 키
     * @throws IllegalArgumentException userId가 null이거나 빈 문자열인 경우
     */
    public static String jwtValidation(String userId) {
        validateNotBlank(userId, "User ID");
        return TTL_PREFIX + userId + ":jwt";
    }

    /**
     * Refresh Token 캐시 키를 생성합니다.
     *
     * @param tokenHash 토큰 해시값
     * @return user:refresh:{tokenHash} 형식의 캐시 키
     * @throws IllegalArgumentException tokenHash가 null이거나 빈 문자열인 경우
     */
    public static String refreshToken(String tokenHash) {
        validateNotBlank(tokenHash, "Token hash");
        return REFRESH_PREFIX + tokenHash;
    }

    /**
     * JWT 검증 결과 캐시 키를 생성합니다. (토큰 해시 기반)
     *
     * @param tokenHash 토큰 SHA-256 해시값
     * @return jwt:verify:{tokenHash} 형식의 캐시 키
     * @throws IllegalArgumentException tokenHash가 null이거나 빈 문자열인 경우
     */
    public static String jwtVerify(String tokenHash) {
        validateNotBlank(tokenHash, "Token hash");
        return JWT_VERIFY_PREFIX + tokenHash;
    }

    private static void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
    }
}
