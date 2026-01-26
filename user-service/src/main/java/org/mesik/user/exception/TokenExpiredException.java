package org.mesik.user.exception;

/**
 * JWT 토큰 만료 예외
 */
public class TokenExpiredException extends RuntimeException {

    public TokenExpiredException() {
        super("토큰이 만료되었습니다");
    }

    public TokenExpiredException(String message) {
        super(message);
    }
}
