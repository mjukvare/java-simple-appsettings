package com.mjukvare.simpleappsettings.springjpa;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mjukvare.simpleappsettings.core.Parameters;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA AttributeConverter that serializes/deserializes Parameters objects to/from JSON.
 * Uses Jackson ObjectMapper for JSON processing.
 */
@Converter
public class ParametersConverter implements AttributeConverter<Parameters, String> {
    public ParametersConverter() {
        this(new ObjectMapper());
    }

    public ParametersConverter(ObjectMapper mapper) {
        this.objectMapper = mapper;
    }

    private final ObjectMapper objectMapper;

    @Override
    public String convertToDatabaseColumn(Parameters parameters) {
        if (parameters == null) {
            return null;
        }

        try {
            // Create a wrapper to store both the type and the data
            ParametersWrapper wrapper = new ParametersWrapper(
                parameters.getClass().getName(),
                parameters
            );
            return objectMapper.writeValueAsString(wrapper);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize Parameters to JSON", e);
        }
    }

    @Override
    public Parameters convertToEntityAttribute(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }

        try {
            // First, deserialize to get the type information
            ParametersWrapper wrapper = objectMapper.readValue(json, ParametersWrapper.class);

            // Load the actual class
            Class<?> parameterClass = Class.forName(wrapper.type());

            // Deserialize the data to the correct type
            return (Parameters) objectMapper.convertValue(wrapper.data(), parameterClass);
        } catch (JsonProcessingException | ClassNotFoundException e) {
            throw new IllegalArgumentException("Failed to deserialize Parameters from JSON", e);
        }
    }

    /**
     * Internal wrapper to store type information with the serialized data
     */
    private record ParametersWrapper(String type, Object data) {}
}
