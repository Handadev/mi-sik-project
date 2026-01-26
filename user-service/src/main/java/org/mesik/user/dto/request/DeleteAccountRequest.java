package org.mesik.user.dto.request;

/**
 * 회원 탈퇴 요청 DTO
 * Google 전용 계정은 비밀번호 없이 탈퇴 가능하므로 @NotBlank 제거
 */
public record DeleteAccountRequest(
        String password
) {
}
