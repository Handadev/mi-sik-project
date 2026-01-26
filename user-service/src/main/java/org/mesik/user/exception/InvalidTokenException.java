package org.mesik.user.exception;

/**
 * 유효하지 않은 JWT 토큰 예외
 */
public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException() {
        super("유효하지 않은 토큰입니다");
    }

    public InvalidTokenException(String message) {
        super(message);
    }
}
