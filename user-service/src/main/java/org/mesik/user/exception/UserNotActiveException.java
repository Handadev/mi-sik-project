package org.mesik.user.exception;

/**
 * 비활성 사용자 예외
 */
public class UserNotActiveException extends RuntimeException {

    public UserNotActiveException() {
        super("비활성화된 계정입니다");
    }

    public UserNotActiveException(String message) {
        super(message);
    }
}
