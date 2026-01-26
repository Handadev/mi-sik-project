package org.mesik.user.config;

import org.mesik.user.domain.enums.UserStatus;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class UserStatusReadConverter implements Converter<String, UserStatus> {

    @Override
    public UserStatus convert(String source) {
        return UserStatus.valueOf(source);
    }
}
