package org.mesik.admin.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "super-admin")
public class SuperAdminProperties {

    private boolean enabled = true;
    private String email = "superadmin@matzip.com";
    private String password = "SuperAdmin123!";
    private String name = "슈퍼 관리자";
}
