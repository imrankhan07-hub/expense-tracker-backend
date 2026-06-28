package com.expensetracker.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.config.annotation.ContentNegotiationConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC Configuration for Spring Boot
 * 
 * Configures:
 * - Static resource handling
 * - CORS (Cross-Origin Resource Sharing)
 * - Content negotiation
 * - Path matching
 * - Request interceptors
 * 
 * This configuration applies to all HTTP requests through the DispatcherServlet.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    /**
     * Configure CORS (Cross-Origin Resource Sharing)
     * 
     * Allows your frontend applications to call this API from different domains.
     * 
     * Configure allowed origins based on your environment:
     * - Development: localhost:3000, localhost:8000, localhost:5000
     * - Production: yourdomain.com, api.yourdomain.com
     * 
     * @param registry CORS registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                // Allowed origins (domains that can call this API)
                .allowedOrigins(
                        "http://localhost:3000",
                        "http://localhost:8000",
                        "http://localhost:5000",
                        "http://127.0.0.1:3000",
                        "http://127.0.0.1:8000"
                )
                // Allowed HTTP methods
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH", "HEAD")
                // Allowed request headers
                .allowedHeaders("*")
                // Allow credentials (cookies, authorization headers)
                .allowCredentials(true)
                // Cache CORS preflight requests for specified time (in seconds)
                .maxAge(3600);
        
        // Additional CORS configuration for Swagger UI
        registry.addMapping("/swagger-ui/**")
                .allowedOrigins("*")
                .allowedMethods("GET")
                .maxAge(3600);
        
        registry.addMapping("/v3/api-docs/**")
                .allowedOrigins("*")
                .allowedMethods("GET")
                .maxAge(3600);
    }
    
    /**
     * Configure static resource handling
     * 
     * Maps static resources (CSS, JS, images, etc.) to specific locations.
     * By default, Spring Boot serves static resources from:
     * - classpath:/static/
     * - classpath:/public/
     * - classpath:/resources/
     * - classpath:/META-INF/resources/
     * 
     * This method allows custom configurations if needed.
     * 
     * @param registry resource handler registry
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve static resources with cache headers (1 year)
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(31536000);
        
        // Serve Swagger UI resources
        registry.addResourceHandler("/swagger-ui/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/swagger-ui/");
    }
    
    /**
     * Configure content negotiation strategy
     * 
     * Determines how Spring should interpret requests based on:
     * - Accept header
     * - File extension
     * - Request parameter
     * 
     * Example:
     * - /api/users.json -> application/json
     * - /api/users.xml -> application/xml
     * 
     * @param configurer content negotiation configurer
     */
    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer
                // Use Accept header as primary strategy (recommended)
                .defaultContentTypeStrategy(
                        (request) -> null  // Return null to use default behavior
                )
                // Default to JSON if no accept header
                .defaultContentType(MediaType.APPLICATION_JSON)
                // Media type mappings for different file extensions
                .mediaType("json", MediaType.APPLICATION_JSON)
                .mediaType("xml", MediaType.APPLICATION_XML)
                .mediaType("pdf", MediaType.APPLICATION_PDF)
                .mediaType("csv", new MediaType("text", "csv"));
    }
    
    /**
     * Configure path matching for request URLs
     * 
     * Controls how Spring matches incoming URLs to handler methods.
     * 
     * Configuration:
     * - useSuffixPatternMatch: Whether to match ".json", ".xml" suffixes
     * - useRegisteredSuffixPatternMatch: Whether to match registered suffixes only
     * 
     * @param configurer path match configurer
     */
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        // Disable suffix pattern matching (.json, .xml, etc.)
        // This prevents URLs like /api/users.json from matching /api/users
        configurer.setUseSuffixPatternMatch(false);
        
        // Use ";" separated path parameters instead
        // Example: /api/users;id=123 instead of /api/users/123
        // configurer.setUseRegisteredSuffixPatternMatch(true);
    }
    
    /**
     * Configure request interceptors
     * 
     * Interceptors allow you to:
     * - Log incoming requests
     * - Add request/response headers
     * - Authenticate requests
     * - Transform requests/responses
     * 
     * Note: For JWT authentication, use Spring Security filters instead.
     * This is useful for logging, monitoring, etc.
     * 
     * @param registry interceptor registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Example: Add request/response logging interceptor
        // registry.addInterceptor(new LoggingInterceptor());
        
        // Note: JWT authentication is handled by Spring Security filters,
        // not here. The security configuration is in SecurityConfig class.
    }
    
    /**
     * CORS Configuration Reference
     * 
     * Common CORS scenarios:
     * 
     * 1. Development with multiple local ports:
     *    .allowedOrigins("http://localhost:3000", "http://localhost:8000")
     * 
     * 2. Production with specific domain:
     *    .allowedOrigins("https://yourdomain.com", "https://app.yourdomain.com")
     * 
     * 3. Allow all origins (not recommended for production):
     *    .allowedOrigins("*")
     * 
     * 4. Dynamic origins based on environment:
     *    - Use @Value annotation to inject from application.properties
     *    - Parse comma-separated list
     * 
     * HTTP Methods to allow:
     * - GET: Retrieve resources
     * - POST: Create resources
     * - PUT: Update resources
     * - DELETE: Delete resources
     * - PATCH: Partial updates
     * - OPTIONS: CORS preflight requests (automatically handled)
     * 
     * Headers:
     * - Authorization: For JWT tokens
     * - Content-Type: For JSON/XML requests
     * - Accept: For response format
     * - Custom-Header: Any custom headers your frontend sends
     */
}
