package br.com.ifba.infrastructure.mapper;

import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

/** Converts request DTOs and entities at the HTTP boundary. */
@Component
public class ObjectMapperUtil {

    private final ObjectMapper objectMapper;

    public ObjectMapperUtil(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public <Input, Output> Output map(Input source, Class<Output> destinationType) {
        return objectMapper.convertValue(source, destinationType);
    }

    public <Input, Output> List<Output> mapAll(List<Input> source, Class<Output> destinationType) {
        return source.stream()
                .map(value -> map(value, destinationType))
                .toList();
    }
}
