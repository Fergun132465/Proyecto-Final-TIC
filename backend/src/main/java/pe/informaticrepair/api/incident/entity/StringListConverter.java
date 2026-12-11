package pe.informaticrepair.api.incident.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.List;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** Guarda una lista de textos como un arreglo JSON (columnas {@code jsonb}). */
@Converter
public class StringListConverter implements AttributeConverter<List<String>, String> {
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Override
    public String convertToDatabaseColumn(List<String> attribute) {
        return attribute == null ? null : JSON.writeValueAsString(attribute);
    }

    @Override
    public List<String> convertToEntityAttribute(String dbData) {
        return dbData == null ? null : JSON.readValue(dbData, new TypeReference<List<String>>() {});
    }
}
