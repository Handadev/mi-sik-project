package org.mesik.gateway.logging;

import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.ILoggingEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 로그에서 민감 정보를 마스킹하는 Logback Pattern Layout
 * PRD 8.2.2 민감정보 로깅 - 비밀번호, 토큰 등 마스킹 처리
 */
public class MaskingPatternLayout extends PatternLayout {

    private static final String MASK = "***MASKED***";
    private final List<Pattern> maskPatterns = new ArrayList<>();

    public MaskingPatternLayout() {
        // password 필드 마스킹 (JSON 형식)
        maskPatterns.add(Pattern.compile("\"password\"\\s*:\\s*\"[^\"]*\"", Pattern.CASE_INSENSITIVE));

        // accessToken 필드 마스킹
        maskPatterns.add(Pattern.compile("\"accessToken\"\\s*:\\s*\"[^\"]*\"", Pattern.CASE_INSENSITIVE));

        // refreshToken 필드 마스킹
        maskPatterns.add(Pattern.compile("\"refreshToken\"\\s*:\\s*\"[^\"]*\"", Pattern.CASE_INSENSITIVE));

        // token 필드 마스킹 (일반)
        maskPatterns.add(Pattern.compile("\"token\"\\s*:\\s*\"[^\"]*\"", Pattern.CASE_INSENSITIVE));

        // secret 필드 마스킹
        maskPatterns.add(Pattern.compile("\"secret\"\\s*:\\s*\"[^\"]*\"", Pattern.CASE_INSENSITIVE));

        // otpSecret 필드 마스킹
        maskPatterns.add(Pattern.compile("\"otpSecret\"\\s*:\\s*\"[^\"]*\"", Pattern.CASE_INSENSITIVE));

        // tempToken 필드 마스킹
        maskPatterns.add(Pattern.compile("\"tempToken\"\\s*:\\s*\"[^\"]*\"", Pattern.CASE_INSENSITIVE));

        // Bearer 토큰 마스킹 (Authorization 헤더)
        maskPatterns.add(Pattern.compile("Bearer\\s+[A-Za-z0-9-_=]+\\.[A-Za-z0-9-_=]+\\.[A-Za-z0-9-_.+/=]*", Pattern.CASE_INSENSITIVE));

        // 쿼리 파라미터의 password 마스킹
        maskPatterns.add(Pattern.compile("password=[^&\\s]*", Pattern.CASE_INSENSITIVE));

        // 쿼리 파라미터의 token 마스킹
        maskPatterns.add(Pattern.compile("token=[^&\\s]*", Pattern.CASE_INSENSITIVE));
    }

    @Override
    public String doLayout(ILoggingEvent event) {
        return maskMessage(super.doLayout(event));
    }

    private String maskMessage(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }

        String maskedMessage = message;
        for (Pattern pattern : maskPatterns) {
            Matcher matcher = pattern.matcher(maskedMessage);
            if (matcher.find()) {
                maskedMessage = maskSensitiveData(maskedMessage, pattern);
            }
        }
        return maskedMessage;
    }

    private String maskSensitiveData(String message, Pattern pattern) {
        Matcher matcher = pattern.matcher(message);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String match = matcher.group();

            // JSON 필드인 경우: "fieldName": "***MASKED***"
            if (match.contains(":")) {
                int colonIndex = match.indexOf(':');
                String fieldPart = match.substring(0, colonIndex + 1);
                matcher.appendReplacement(sb, Matcher.quoteReplacement(fieldPart + " \"" + MASK + "\""));
            }
            // Bearer 토큰인 경우
            else if (match.toLowerCase().startsWith("bearer")) {
                matcher.appendReplacement(sb, "Bearer " + MASK);
            }
            // 쿼리 파라미터인 경우: param=***MASKED***
            else if (match.contains("=")) {
                int eqIndex = match.indexOf('=');
                String paramPart = match.substring(0, eqIndex + 1);
                matcher.appendReplacement(sb, Matcher.quoteReplacement(paramPart + MASK));
            }
            else {
                matcher.appendReplacement(sb, MASK);
            }
        }
        matcher.appendTail(sb);
        return sb.toString();
    }
}
