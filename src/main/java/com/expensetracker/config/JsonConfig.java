package com.expensetracker.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.text.SimpleDateFormat;
import java.util.TimeZone;

/**
 * JSON Configuration for Spring Boot
 * 
 * Configures Jackson ObjectMapper for JSON serialization and deserialization.
 * Handles:
 * - Java 8+ date/time types (LocalDate, LocalDateTime, etc.)
 * - Custom date formatting
 * - Feature toggles for serialization/deserialization
 * 
 * Key Features:
 * - Automatic handling of LocalDate/LocalDateTime
 * - ISO 8601 date format
 * - Timezone handling (UTC)
 * - Failure on unknown properties disabled (flexible parsing)
 * - Pretty printing in development mode
 */
@Configuration
public class JsonConfig {
    
    /**
     * Configures the main ObjectMapper bean for the application
     * 
     * This ObjectMapper handles:
     * - Java 8 date/time types (LocalDate, LocalDateTime, ZonedDateTime, etc.)
     * - Custom date formatting
     * - Serialization features (indent, timezone)
     * - Deserialization features (flexibility)
     * 
     * @return configured ObjectMapper instance
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        // Register Java 8+ date/time module
        mapper.registerModule(new JavaTimeModule());
        
        // ==================== SERIALIZATION FEATURES ====================
        
        // Don't serialize dates as timestamps (use formatted strings instead)
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // Enable pretty printing for readable JSON
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        
        // Write null values for fields (can be disabled if needed)
        // mapper.disable(SerializationFeature.WRITE_NULL_MAP_VALUES);
        
        // Fail on empty beans (optional - useful for debugging)
        // mapper.enable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        
        // Use ISO-8601 date format (YYYY-MM-DD)
        mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss"));
        
        // Set default timezone to UTC
        mapper.setTimeZone(TimeZone.getTimeZone("UTC"));
        
        // ==================== DESERIALIZATION FEATURES ====================
        
        // Don't fail if JSON has unknown properties
        // This allows graceful handling of extra fields in API requests
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        
        // Accept single values as arrays (for flexibility)
        mapper.enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);
        
        // Accept empty string as null
        mapper.enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);
        
        // ==================== ADDITIONAL CONFIGURATION ====================
        
        // Enable default typing for polymorphic types (optional)
        // mapper.enableDefaultTyping(ObjectMapper.DefaultTyping.NON_FINAL);
        
        return mapper;
    }
    
    /**
     * Alternative approach: Using Jackson2ObjectMapperBuilder
     * This method demonstrates the builder pattern for ObjectMapper configuration
     * 
     * Note: Only one ObjectMapper bean should be active. 
     * Uncomment below and comment above method if you prefer the builder approach.
     * 
     * @return configured ObjectMapper instance via builder
     */
    // @Bean
    public ObjectMapper objectMapperBuilder() {
        return Jackson2ObjectMapperBuilder
                .json()
                .modules(new JavaTimeModule())
                .featuresToDisable(
                        SerializationFeature.WRITE_DATES_AS_TIMESTAMPS
                )
                .featuresToEnable(
                        SerializationFeature.INDENT_OUTPUT
                )
                .featuresToDisable(
                        DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES
                )
                .timeZone(TimeZone.getTimeZone("UTC"))
                .dateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss"))
                .build();
    }
    
    /**
     * Custom date format configuration
     * 
     * Supported date formats in JSON responses:
     * - LocalDate: "2024-01-15"
     * - LocalDateTime: "2024-01-15T10:30:45"
     * - ZonedDateTime: "2024-01-15T10:30:45+00:00"
     * - Instant: "2024-01-15T10:30:45Z"
     * 
     * Configure these in your DTO fields using @JsonFormat:
     * 
     * @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
     * private LocalDateTime createdAt;
     * 
     * @JsonFormat(pattern = "yyyy-MM-dd")
     * private LocalDate expenseDate;
     */
}
