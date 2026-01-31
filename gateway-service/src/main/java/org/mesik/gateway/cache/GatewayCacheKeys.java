package org.mesik.gateway.cache;

/**
 * Gateway 서비스의 캐시 키 유틸리티.
 * Rate Limiting 및 Response Caching 관련 캐시 키를 생성합니다.
 */
public final class GatewayCacheKeys {

    public static final String TTL_PREFIX = "gateway:";
    private static final String RATE_PREFIX = TTL_PREFIX + "rate:";
    private static final String RESPONSE_PREFIX = TTL_PREFIX + "response:";

    private GatewayCacheKeys() {
        // 유틸리티 클래스이므로 인스턴스 생성 방지
    }

    /**
     * IP 기반 Rate Limit 캐시 키를 생성합니다.
     *
     * @param ip 클라이언트 IP 주소
     * @return gateway:rate:ip:{ip} 형식의 캐시 키
     * @throws IllegalArgumentException IP가 null이거나 빈 문자열인 경우
     */
    public static String rateByIp(String ip) {
        validateNotBlank(ip, "IP");
        return RATE_PREFIX + "ip:" + ip;
    }

    /**
     * 사용자 ID 기반 Rate Limit 캐시 키를 생성합니다.
     *
     * @param userId 사용자 ID
     * @return gateway:rate:user:{userId} 형식의 캐시 키
     * @throws IllegalArgumentException userId가 null이거나 빈 문자열인 경우
     */
    public static String rateByUser(String userId) {
        validateNotBlank(userId, "User ID");
        return RATE_PREFIX + "user:" + userId;
    }

    /**
     * 관리자 AI 요청 Rate Limit 캐시 키를 생성합니다.
     *
     * @param adminId 관리자 ID
     * @return gateway:rate:admin:{adminId} 형식의 캐시 키
     * @throws IllegalArgumentException adminId가 null이거나 빈 문자열인 경우
     */
    public static String rateByAdmin(String adminId) {
        validateNotBlank(adminId, "Admin ID");
        return RATE_PREFIX + "admin:" + adminId;
    }

    /**
     * 응답 캐시 키를 생성합니다.
     *
     * @param method HTTP 메서드
     * @param path 요청 경로
     * @return gateway:response:{method}:{path} 형식의 캐시 키
     */
    public static String response(String method, String path) {
        validateNotBlank(method, "Method");
        validateNotBlank(path, "Path");
        return RESPONSE_PREFIX + method + ":" + path;
    }

    /**
     * 응답 캐시 키를 생성합니다 (쿼리 파라미터 포함).
     *
     * @param method HTTP 메서드
     * @param path 요청 경로
     * @param queryString 쿼리 파라미터
     * @return gateway:response:{method}:{path}?{queryString} 형식의 캐시 키
     */
    public static String responseWithQuery(String method, String path, String queryString) {
        validateNotBlank(method, "Method");
        validateNotBlank(path, "Path");
        if (queryString == null || queryString.isBlank()) {
            return response(method, path);
        }
        return response(method, path) + "?" + queryString;
    }

    private static void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
    }
}
