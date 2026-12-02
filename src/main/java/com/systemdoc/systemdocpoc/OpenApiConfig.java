package com.systemdoc.systemdocpoc;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfig {

    @Bean
    OpenAPI systemDocPocOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("SystemDoc POC API")
                        .description("API de gestão de documentos, tramitação, assinatura e unidades tramitadoras")
                        .version("v1"));
    }
}
