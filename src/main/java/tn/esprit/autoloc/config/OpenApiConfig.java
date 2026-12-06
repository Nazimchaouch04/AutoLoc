package tn.esprit.autoloc.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI autoLocOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AutoLoc API")
                        .version("1.0.0")
                        .description("API REST de la plateforme de gestion de location de véhicules multi-agences AutoLoc")
                        .contact(new Contact()
                                .name("Équipe ASI — ESPRIT")
                                .email("contact@autoloc.tn")));
    }
}
