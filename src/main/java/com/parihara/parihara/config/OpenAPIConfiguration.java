package com.parihara.parihara.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfiguration {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Parihara Application")
                .version("v1.0")
                .description("This is a parihara application helps citizens to report the problem.")
                .termsOfService("https://example.com/terms")
                .contact(new Contact()
                        .name("Subramanya")
                        .email("support@example.com")
                        .url("https://example.com/contact")));
    }

}
