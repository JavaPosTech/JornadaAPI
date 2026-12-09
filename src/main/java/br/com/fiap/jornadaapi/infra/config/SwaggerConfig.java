package br.com.fiap.jornadaapi.infra.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("JornadaAPI")
                        .version("1.0.0")
                        .description("Microsserviço do Zelo que abre a jornada de cuidado de cada paciente, controla as etapas e os prazos das Leis dos 30 e dos 60 dias, emite alertas antes do vencimento e monta a fila priorizada do navegador."));
    }
}