package org.mesik.user.config;

import org.mesik.user.domain.enums.AuthProvider;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
public class AuthProviderReadConverter implements Converter<String, AuthProvider> {

    @Override
    public AuthProvider convert(String source) {
        return AuthProvider.valueOf(source);
    }
}
