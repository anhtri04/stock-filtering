package com.vnstock.filtering.infrastructure.vnstock;

import com.vnstock.kbs.VnstockKbsClient;
import com.vnstock.kbs.config.KbsConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class VnstockClientConfig {
    
    @Bean
    public VnstockKbsClient vnstockKbsClient() {
        KbsConfig config = KbsConfig.builder()
            .connectTimeout(Duration.ofSeconds(15))
            .readTimeout(Duration.ofSeconds(60))
            .maxRetries(5)
            .language(1)
            .build();
        
        return new VnstockKbsClient(config);
    }
}
