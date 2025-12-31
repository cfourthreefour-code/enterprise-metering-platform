package com.meteringplatform1.meteringplatform.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger/OpenAPI configuration
 * Provides API documentation at /swagger-ui.html
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI meteringPlatformOpenAPI() {
        Server devServer = new Server();
        devServer.setUrl("http://localhost:8080");
        devServer.setDescription("Development Server");

        Server prodServer = new Server();
        prodServer.setUrl("https://api.meteringplatform.com");
        prodServer.setDescription("Production Server");

        Contact contact = new Contact();
        contact.setEmail("support@meteringplatform.com");
        contact.setName("Metering Platform Support");

        License license = new License()
                .name("Apache 2.0")
                .url("https://www.apache.org/licenses/LICENSE-2.0.html");

        Info info = new Info()
                .title("Enterprise Consumption Metering Platform API")
                .version("1.0.0")
                .contact(contact)
                .description("""
                        REST API for the Enterprise Consumption Metering Platform.
                        
                        This platform provides:
                        - Multi-tenant usage tracking and metering
                        - Tiered pricing calculations (Starter, Professional, Enterprise)
                        - Quota management and enforcement
                        - Invoice generation and billing cycles
                        - Analytics and reporting
                        
                        **Key Features:**
                        - Complete tenant isolation for data security
                        - Real-time usage tracking with quota validation
                        - Flexible billing cycle management
                        - Comprehensive analytics and metrics
                        
                        **Authentication:**
                        Currently, authentication is not implemented. In production, this would use
                        OAuth2, JWT tokens, or API keys for secure access.
                        """)
                .termsOfService("https://meteringplatform.com/terms")
                .license(license);

        return new OpenAPI()
                .info(info)
                .servers(List.of(devServer, prodServer));
    }
}
