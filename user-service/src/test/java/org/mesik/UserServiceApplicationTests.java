package org.mesik;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

@SpringBootTest
@TestPropertySource(properties = {
        "jwt.private-key=${TEST_JWT_PRIVATE_KEY}",
        "jwt.public-key=${TEST_JWT_PUBLIC_KEY}"
})
class UserServiceApplicationTests {

    static {
        try {
            Path privateKeyPath = Path.of("src/test/resources/keys/private.pem");
            Path publicKeyPath = Path.of("src/test/resources/keys/public.pem");
            String privateKeyContent = Files.readString(privateKeyPath);
            String publicKeyContent = Files.readString(publicKeyPath);
            System.setProperty("TEST_JWT_PRIVATE_KEY", Base64.getEncoder().encodeToString(privateKeyContent.getBytes()));
            System.setProperty("TEST_JWT_PUBLIC_KEY", Base64.getEncoder().encodeToString(publicKeyContent.getBytes()));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load test JWT keys", e);
        }
    }

    @Test
    void contextLoads() {
    }
}
