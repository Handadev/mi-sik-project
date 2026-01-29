package org.mesik.admin.config;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessagePreparator;

import java.io.InputStream;
import java.util.Properties;

/**
 * 메일 발송 설정
 * spring.mail.host가 설정되지 않은 경우 mock sender를 제공
 */
@Slf4j
@Configuration
public class MailConfig {

    /**
     * 로컬 개발용 Mock JavaMailSender
     * 실제 메일을 발송하지 않고 로그만 출력
     */
    @Bean
    @ConditionalOnProperty(name = "spring.mail.host", havingValue = "false", matchIfMissing = true)
    public JavaMailSender mockJavaMailSender() {
        log.warn("Using mock JavaMailSender - emails will not be sent");
        return new MockJavaMailSender();
    }

    private static class MockJavaMailSender implements JavaMailSender {

        @Override
        public MimeMessage createMimeMessage() {
            return new MimeMessage(Session.getInstance(new Properties()));
        }

        @Override
        public MimeMessage createMimeMessage(InputStream contentStream) throws MailException {
            return createMimeMessage();
        }

        @Override
        public void send(MimeMessage mimeMessage) throws MailException {
            try {
                log.info("[MOCK MAIL] To: {}, Subject: {}",
                        mimeMessage.getAllRecipients(),
                        mimeMessage.getSubject());
            } catch (Exception e) {
                log.info("[MOCK MAIL] Message sent (details unavailable)");
            }
        }

        @Override
        public void send(MimeMessage... mimeMessages) throws MailException {
            for (MimeMessage message : mimeMessages) {
                send(message);
            }
        }

        @Override
        public void send(MimeMessagePreparator mimeMessagePreparator) throws MailException {
            try {
                MimeMessage message = createMimeMessage();
                mimeMessagePreparator.prepare(message);
                send(message);
            } catch (Exception e) {
                log.info("[MOCK MAIL] Message prepared and sent");
            }
        }

        @Override
        public void send(MimeMessagePreparator... mimeMessagePreparators) throws MailException {
            for (MimeMessagePreparator preparator : mimeMessagePreparators) {
                send(preparator);
            }
        }

        @Override
        public void send(SimpleMailMessage simpleMessage) throws MailException {
            log.info("[MOCK MAIL] To: {}, Subject: {}",
                    simpleMessage.getTo(),
                    simpleMessage.getSubject());
        }

        @Override
        public void send(SimpleMailMessage... simpleMessages) throws MailException {
            for (SimpleMailMessage message : simpleMessages) {
                send(message);
            }
        }
    }
}
