package com.expensetracker.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI Configuration for Swagger UI
 * 
 * Configures OpenAPI 3.0 documentation for the Expense Tracker API.
 * Provides Swagger UI at: http://localhost:8080/swagger-ui.html
 * 
 * Features:
 * - Complete API documentation
 * - JWT Bearer token authentication
 * - Multiple server environments
 * - Contact and license information
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Expense Tracker API",
        version = "1.0.0",
        description = "REST API for Expense Tracker Application - Manage your expenses efficiently",
        contact = @Contact(
            name = "Expense Tracker Team",
            email = "support@expensetracker.com",
            url = "https://expensetracker.com"
        ),
        license = @License(
            name = "MIT License",
            url = "https://opensource.org/licenses/MIT"
        )
    ),
    servers = {
        @Server(
            url = "http://localhost:8080/api",
            description = "Development Server - Local Testing"
        ),
        @Server(
            url = "https://api.expensetracker.com",
            description = "Production Server - Live API"
        ),
        @Server(
            url = "https://staging-api.expensetracker.com",
            description = "Staging Server - Pre-production Testing"
        )
    }
)
@SecurityScheme(
    name = "Bearer Authentication",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "Enter JWT token for API authentication",
    in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
    
    /**
     * OpenAPI configuration is defined through annotations above.
     * This class serves as a configuration holder for Swagger UI setup.
     * 
     * Features configured:
     * - API title, version, and description
     * - Contact information
     * - License information
     * - Multiple server endpoints (dev, staging, production)
     * - JWT Bearer authentication scheme
     */
    
}
