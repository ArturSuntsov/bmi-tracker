package com.bmitracker.app;

import com.bmitracker.exception.StorageException;
import com.bmitracker.model.Adult;
import com.bmitracker.model.Athlete;
import com.bmitracker.service.BmiService;
import com.bmitracker.storage.JsonBmiStorage;
import com.bmitracker.app.BmiConsoleUi;

import java.nio.file.Path;
import java.time.LocalDate;

public class BmiTrackerApp {
    private static final Path STORAGE_PATH = Path.of("data", "people.json");

    public static void main(String[] args) {
        JsonBmiStorage storage = new JsonBmiStorage(STORAGE_PATH);
        BmiService service;

        try {
            service = new BmiService(storage);
        } catch (StorageException e) {
            System.out.println("Ошибка загрузки хранилища: " + e.getMessage());
            return;
        }

        initializeStorageIfEmpty(service);
        new BmiConsoleUi(service).start();
    }

    private static void initializeStorageIfEmpty(BmiService service) {
        if (service.isEmpty()) {
            Adult sampleAdult = new Adult("Иван", 82.0, 178.0);
            sampleAdult.addMeasurement(76.5, 178.0, LocalDate.now().plusDays(14));
            service.addPerson(sampleAdult);

            Athlete sampleAthlete = new Athlete("Алексей", 88.0, 182.0);
            sampleAthlete.addMeasurement(85.0, 182.0, LocalDate.now().plusDays(14));
            service.addPerson(sampleAthlete);

            System.out.println("Создано новое хранилище с начальными данными: " + STORAGE_PATH);
        } else {
            System.out.println("Загружено пользователей из файла " + STORAGE_PATH + ": " + service.getAll().size());
        }
    }
}