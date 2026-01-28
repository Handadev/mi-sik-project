package org.mesik.admin.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mesik.admin.config.MailProperties;
import org.mesik.admin.exception.BusinessException;
import org.mesik.admin.exception.ErrorCode;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final MailProperties mailProperties;

    public Mono<Void> sendVerificationEmail(String to, String token) {
        return Mono.fromRunnable(() -> {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                helper.setFrom(mailProperties.getFromAddress(), mailProperties.getFromName());
                helper.setTo(to);
                helper.setSubject("[맛집 관리자] 이메일 인증을 완료해주세요");

                String verificationUrl = mailProperties.getBaseUrl() + "/auth/verify-email?token=" + token;
                String content = buildVerificationEmailContent(verificationUrl);
                helper.setText(content, true);

                mailSender.send(message);
                log.info("Verification email sent to: {}", to);
            } catch (MessagingException | java.io.UnsupportedEncodingException e) {
                log.error("Failed to send verification email to: {}", to, e);
                throw new BusinessException(ErrorCode.EMAIL_SEND_FAILED);
            }
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    private String buildVerificationEmailContent(String verificationUrl) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: 'Noto Sans KR', sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background: #2563eb; color: white; padding: 20px; text-align: center; }
                    .content { padding: 30px 20px; background: #f9fafb; }
                    .button { display: inline-block; background: #2563eb; color: white; padding: 12px 24px;
                              text-decoration: none; border-radius: 6px; margin: 20px 0; }
                    .footer { text-align: center; padding: 20px; color: #6b7280; font-size: 12px; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>맛집 관리자 시스템</h1>
                    </div>
                    <div class="content">
                        <h2>이메일 인증을 완료해주세요</h2>
                        <p>안녕하세요,</p>
                        <p>맛집 관리자 시스템에 가입해주셔서 감사합니다.</p>
                        <p>아래 버튼을 클릭하여 이메일 인증을 완료해주세요.</p>
                        <p style="text-align: center;">
                            <a href="%s" class="button">이메일 인증하기</a>
                        </p>
                        <p>이 링크는 24시간 동안 유효합니다.</p>
                        <p>본인이 요청하지 않은 경우 이 이메일을 무시해주세요.</p>
                    </div>
                    <div class="footer">
                        <p>© 2026 맛집 서비스. All rights reserved.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(verificationUrl);
    }
}
