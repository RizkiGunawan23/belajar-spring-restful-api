package rizkigunawan.spring.restful.external.wilayah.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class WilayahClientConfig {
    
    @Bean
    RestClient wilayahApiRestClient() {
        return RestClient.builder()
                .baseUrl("https://wilayah.id/api")
                .build();
    }

}
