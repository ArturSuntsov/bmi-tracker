package com.bmitracker.storage;

import com.bmitracker.exception.StorageException;
import com.bmitracker.model.Person;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonBmiStorage {
    private final Path filePath;
    private final ObjectMapper objectMapper;

    public JsonBmiStorage(Path filePath) {
        this.filePath = filePath;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public List<Person> load() {
        if (Files.notExists(filePath)) {
            return new ArrayList<>();
        }
        try {
            if (Files.size(filePath) == 0) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(filePath.toFile(), new TypeReference<>() {});
        } catch (IOException e) {
            throw new StorageException("Не удалось загрузить данные из файла: " + filePath, e);
        }
    }

    public void save(List<Person> people) {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            objectMapper.writerFor(new TypeReference<List<Person>>() {})
                    .writeValue(filePath.toFile(), people);
        } catch (IOException e) {
            throw new StorageException("Не удалось сохранить данные в файл: " + filePath, e);
        }
    }
}