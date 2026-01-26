package org.mesik.user.dto.request;

import jakarta.validation.constraints.Size;

/**
 * 사용자 정보 수정 요청 DTO
 */
public record UserUpdateRequest(
        @Size(min = 2, max = 50, message = "닉네임은 2~50자 이내여야 합니다")
        String nickname,

        @Size(max = 500, message = "프로필 이미지 URL은 500자 이내여야 합니다")
        String profileImageUrl
) {
}
