package com.alura.roomBooker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI roomBookerOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Room Booker API")
                .description("REST API for room reservation management")
                .version("v1.0.0")
                .contact(new Contact()
                    .name("Matheus Queiroz Zanutin")
                    .email("qzmatheus057@gmail.com"))
                .license(new License()
                    .name("Apache 2.0")
                    .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}
