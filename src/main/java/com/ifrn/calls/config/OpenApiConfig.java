package com.ifrn.calls.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI chamadosOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Sistema de Chamados do IFRN")
                .version("v2")
                .description("API para abertura e acompanhamento de chamados."));
    }
}
