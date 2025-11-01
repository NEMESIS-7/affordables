package org.reynolds.uniaffordables.modules.user.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.postgresql.util.PGobject;

import java.util.Map;

@Converter
public class HashMapConverter implements AttributeConverter<Map<String, String>, Object> {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Object convertToDatabaseColumn(Map<String, String> attribute) {
        if (attribute == null) {
            return null;
        }
        try {
            // Convert the map to a JSON string
            String json = mapper.writeValueAsString(attribute);

            // Create a PGobject and set its type to "jsonb"
            PGobject pgObject = new PGobject();
            pgObject.setType("jsonb");
            pgObject.setValue(json);

            return pgObject;
        } catch (Exception e) {
            throw new RuntimeException("Error converting Map to JSONB", e);
        }
    }



    @Override
    public Map<String, String> convertToEntityAttribute(Object dbData) {
        if (dbData == null) {
            return null;
        }
        try {
            // Convert the JSON string back to a Map
            String json = dbData.toString();
            return mapper.readValue(json, new TypeReference<Map<String, String>>() {});
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting JSONB to Map", e);
        }
    }
}