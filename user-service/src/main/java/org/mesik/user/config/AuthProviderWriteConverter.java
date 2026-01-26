package org.mesik.user.config;

import org.mesik.user.domain.enums.AuthProvider;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
public class AuthProviderWriteConverter implements Converter<AuthProvider, String> {

    @Override
    public String convert(AuthProvider source) {
        return source.name();
    }
}
