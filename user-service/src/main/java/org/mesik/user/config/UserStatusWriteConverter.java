package org.mesik.user.config;

import org.mesik.user.domain.enums.UserStatus;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
public class UserStatusWriteConverter implements Converter<UserStatus, String> {

    @Override
    public String convert(UserStatus source) {
        return source.name();
    }
}
