package org.mesik.admin.config;

import io.r2dbc.spi.ConnectionFactory;
import org.mesik.admin.domain.enums.AdminRole;
import org.mesik.admin.domain.enums.AdminStatus;
import org.mesik.admin.domain.enums.LoginResult;
import org.mesik.admin.domain.enums.ReportReason;
import org.mesik.admin.domain.enums.ReportStatus;
import org.mesik.admin.domain.enums.ReportTargetType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.r2dbc.convert.R2dbcCustomConversions;
import org.springframework.data.r2dbc.dialect.DialectResolver;
import org.springframework.data.r2dbc.dialect.R2dbcDialect;
import org.springframework.lang.NonNull;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class R2dbcConfig {

    @Bean
    public R2dbcCustomConversions r2dbcCustomConversions(ConnectionFactory connectionFactory) {
        R2dbcDialect dialect = DialectResolver.getDialect(connectionFactory);

        List<Converter<?, ?>> converters = new ArrayList<>();

        // AdminRole converters
        converters.add(new AdminRoleReadConverter());
        converters.add(new AdminRoleWriteConverter());

        // AdminStatus converters
        converters.add(new AdminStatusReadConverter());
        converters.add(new AdminStatusWriteConverter());

        // LoginResult converters
        converters.add(new LoginResultReadConverter());
        converters.add(new LoginResultWriteConverter());

        // ReportTargetType converters
        converters.add(new ReportTargetTypeReadConverter());
        converters.add(new ReportTargetTypeWriteConverter());

        // ReportReason converters
        converters.add(new ReportReasonReadConverter());
        converters.add(new ReportReasonWriteConverter());

        // ReportStatus converters
        converters.add(new ReportStatusReadConverter());
        converters.add(new ReportStatusWriteConverter());

        // Instant converters (MariaDB TIMESTAMP 호환)
        converters.add(new InstantReadConverter());
        converters.add(new InstantWriteConverter());

        return R2dbcCustomConversions.of(dialect, converters);
    }

    // AdminRole Converters
    @ReadingConverter
    static class AdminRoleReadConverter implements Converter<String, AdminRole> {
        @Override
        public AdminRole convert(@NonNull String source) {
            return AdminRole.valueOf(source);
        }
    }

    @WritingConverter
    static class AdminRoleWriteConverter implements Converter<AdminRole, String> {
        @Override
        public String convert(@NonNull AdminRole source) {
            return source.name();
        }
    }

    // AdminStatus Converters
    @ReadingConverter
    static class AdminStatusReadConverter implements Converter<String, AdminStatus> {
        @Override
        public AdminStatus convert(@NonNull String source) {
            return AdminStatus.valueOf(source);
        }
    }

    @WritingConverter
    static class AdminStatusWriteConverter implements Converter<AdminStatus, String> {
        @Override
        public String convert(@NonNull AdminStatus source) {
            return source.name();
        }
    }

    // LoginResult Converters
    @ReadingConverter
    static class LoginResultReadConverter implements Converter<String, LoginResult> {
        @Override
        public LoginResult convert(@NonNull String source) {
            return LoginResult.valueOf(source);
        }
    }

    @WritingConverter
    static class LoginResultWriteConverter implements Converter<LoginResult, String> {
        @Override
        public String convert(@NonNull LoginResult source) {
            return source.name();
        }
    }

    // ReportTargetType Converters
    @ReadingConverter
    static class ReportTargetTypeReadConverter implements Converter<String, ReportTargetType> {
        @Override
        public ReportTargetType convert(@NonNull String source) {
            return ReportTargetType.valueOf(source);
        }
    }

    @WritingConverter
    static class ReportTargetTypeWriteConverter implements Converter<ReportTargetType, String> {
        @Override
        public String convert(@NonNull ReportTargetType source) {
            return source.name();
        }
    }

    // ReportReason Converters
    @ReadingConverter
    static class ReportReasonReadConverter implements Converter<String, ReportReason> {
        @Override
        public ReportReason convert(@NonNull String source) {
            return ReportReason.valueOf(source);
        }
    }

    @WritingConverter
    static class ReportReasonWriteConverter implements Converter<ReportReason, String> {
        @Override
        public String convert(@NonNull ReportReason source) {
            return source.name();
        }
    }

    // ReportStatus Converters
    @ReadingConverter
    static class ReportStatusReadConverter implements Converter<String, ReportStatus> {
        @Override
        public ReportStatus convert(@NonNull String source) {
            return ReportStatus.valueOf(source);
        }
    }

    @WritingConverter
    static class ReportStatusWriteConverter implements Converter<ReportStatus, String> {
        @Override
        public String convert(@NonNull ReportStatus source) {
            return source.name();
        }
    }

    // Instant Converters (MariaDB TIMESTAMP 호환)
    @ReadingConverter
    static class InstantReadConverter implements Converter<LocalDateTime, Instant> {
        @Override
        public Instant convert(@NonNull LocalDateTime source) {
            return source.atZone(ZoneId.systemDefault()).toInstant();
        }
    }

    @WritingConverter
    static class InstantWriteConverter implements Converter<Instant, LocalDateTime> {
        @Override
        public LocalDateTime convert(@NonNull Instant source) {
            return LocalDateTime.ofInstant(source, ZoneId.systemDefault());
        }
    }
}
