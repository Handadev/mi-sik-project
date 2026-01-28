package org.mesik.admin.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mesik.admin.config.MailProperties;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import reactor.test.StepVerifier;

import jakarta.mail.internet.MimeMessage;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmailService 테스트")
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private MimeMessage mimeMessage;

    private MailProperties mailProperties;
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        mailProperties = new MailProperties();
        mailProperties.setFromAddress("noreply@matzip.com");
        mailProperties.setFromName("맛집 관리자");
        mailProperties.setBaseUrl("http://localhost:3001");

        emailService = new EmailService(mailSender, mailProperties);
    }

    @Test
    @DisplayName("이메일 인증 메일을 발송한다")
    void should_send_verification_email() {
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        doNothing().when(mailSender).send(any(MimeMessage.class));

        StepVerifier.create(emailService.sendVerificationEmail("admin@test.com", "test-token"))
                .verifyComplete();

        verify(mailSender, times(1)).send(any(MimeMessage.class));
    }
}
