package saf.integration.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Component
@Data
@ConfigurationProperties(prefix = "email")
public class EmailConfig {
    
    private String username;

    private String password;

    private String smtpHost;

    private String recipients;


}
