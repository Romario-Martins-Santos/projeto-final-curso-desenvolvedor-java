package com.financa.financapessoal.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração dos metadados da documentação interativa da API (Swagger / OpenAPI).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Finanças Pessoais")
                        .version("1.0.0")
                        .description("API RESTful para controle de finanças pessoais com autenticação OAuth2 (Google), "
                                + "isolamento de dados por usuário e controle de acesso por perfis (ADMIN e CLIENTE).")
                        .contact(new Contact()
                                .name("Romário Martins Santos")
                                .url("https://github.com/Romario-Martins-Santos/projeto-final-curso-desenvolvedor-java")));
    }
}