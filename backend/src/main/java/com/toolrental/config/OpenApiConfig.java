package com.toolrental.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI toolRentalOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AssetSphere - Simple Skeleton API")
                        .description("Simplified REST API for inventory and asset management system")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("AssetSphere Team")
                                .email("admin@assetsphere.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Development Server"),
                        new Server()
                                .url("https://api.assetsphere.com")
                                .description("Production Server")))
                .tags(List.of(
                        new Tag()
                                .name("Health")
                                .description("Application health check endpoint"),
                        new Tag()
                                .name("Authentication")
                                .description("User authentication endpoints (login/logout)"),
                        new Tag()
                                .name("Users")
                                .description("User management endpoints (CRUD operations)"),
                        new Tag()
                                .name("Categories")
                                .description("Item category management endpoints"),
                        new Tag()
                                .name("Items")
                                .description("Inventory item management endpoints")));
    }
}