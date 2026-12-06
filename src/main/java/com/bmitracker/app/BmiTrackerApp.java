package com.bmitracker.app;

import com.bmitracker.exception.PersonNotFoundException;
import com.bmitracker.exception.StorageException;
import com.bmitracker.exception.UnrealisticMetricsException;
import com.bmitracker.model.Adult;
import com.bmitracker.model.Athlete;
import com.bmitracker.model.BmiMeasurement;
import com.bmitracker.model.Person;
import com.bmitracker.service.BmiService;
import com.bmitracker.storage.JsonBmiStorage;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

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

        if (service.isEmpty()) {
            seedInitialData(service);
            System.out.println("Создано новое хранилище с начальными данными: " + STORAGE_PATH);
        } else {
            System.out.println("Загружено пользователей из файла " + STORAGE_PATH + ": " + service.getAll().size());
        }

        runInteractiveMenu(service);
    }

    private static void seedInitialData(BmiService service) {
        Adult sampleAdult = new Adult("Иван", 82.0, 178.0);
        sampleAdult.addMeasurement(76.5, 178.0, LocalDate.now().plusDays(14));
        service.addPerson(sampleAdult);

        Athlete sampleAthlete = new Athlete("Алексей", 88.0, 182.0);
        sampleAthlete.addMeasurement(85.0, 182.0, LocalDate.now().plusDays(14));
        service.addPerson(sampleAthlete);
    }

    private static void runInteractiveMenu(BmiService service) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n1. Добавить пользователя");
            System.out.println("2. Добавить новый замер пользователю");
            System.out.println("3. Показать всех (сортировка по текущему ИМТ)");
            System.out.println("4. Показать отсортированную историю замеров и рекомендацию");
            System.out.println("5. Найти пользователя по имени");
            System.out.println("6. Показать средний ИМТ по группе");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> {
                    try {
                        System.out.print("Имя: ");
                        String name = scanner.nextLine().trim();
                        System.out.print("Тип (1 - Взрослый, 2 - Спортсмен): ");
                        String type = scanner.nextLine().trim();
                        System.out.print("Вес (кг): ");
                        double weight = Double.parseDouble(scanner.nextLine().trim());
                        System.out.print("Рост (см): ");
                        double height = Double.parseDouble(scanner.nextLine().trim());

                        Person person = switch (type) {
                            case "1" -> new Adult(name, weight, height);
                            case "2" -> new Athlete(name, weight, height);
                            default -> throw new IllegalArgumentException("Неверный тип пользователя: выберите 1 или 2.");
                        };

                        service.addPerson(person);
                        System.out.println("Пользователь добавлен и сохранён.");
                    } catch (NumberFormatException e) {
                        System.out.println("Ошибка ввода: вес и рост должны быть числами.");
                    } catch (UnrealisticMetricsException | IllegalArgumentException | StorageException e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
                case "2" -> {
                    Person selected = selectPerson(service, scanner);
                    if (selected != null) {
                        try {
                            System.out.print("Новый вес (кг): ");
                            double weight = Double.parseDouble(scanner.nextLine().trim());
                            System.out.print("Новый рост (см): ");
                            double height = Double.parseDouble(scanner.nextLine().trim());
                            service.addMeasurement(selected, weight, height, LocalDate.now());
                            System.out.println("Замер добавлен и сохранён: " + selected.getLatestMeasurement());
                        } catch (NumberFormatException e) {
                            System.out.println("Ошибка ввода: вес и рост должны быть числами.");
                        } catch (UnrealisticMetricsException | IllegalArgumentException | StorageException e) {
                            System.out.println("Ошибка: " + e.getMessage());
                        }
                    }
                }
                case "3" -> {
                    if (service.isEmpty()) {
                        System.out.println("Список пользователей пуст.");
                    } else {
                        for (Person person : service.getSortedByBmi()) {
                            System.out.println(person);
                        }
                    }
                }
                case "4" -> {
                    Person selected = selectPerson(service, scanner);
                    if (selected != null) {
                        System.out.println("История замеров (по возрастанию ИМТ):");
                        for (BmiMeasurement measurement : selected.getSortedHistoryByBmi()) {
                            System.out.println("  " + measurement);
                        }
                        System.out.println("Рекомендация: " + selected.getRecommendation());
                    }
                }
                case "5" -> {
                    System.out.print("Введите имя для поиска: ");
                    String name = scanner.nextLine().trim();
                    try {
                        Person found = service.findByName(name);
                        System.out.println("Найден: " + found);
                        System.out.println("Рекомендация: " + found.getRecommendation());
                    } catch (PersonNotFoundException | IllegalArgumentException e) {
                        System.out.println("Ошибка поиска: " + e.getMessage());
                    }
                }
                case "6" -> {
                    try {
                        System.out.printf("Средний ИМТ по группе: %.2f%n", service.getAverageBmi());
                    } catch (IllegalStateException e) {
                        System.out.println("Ошибка расчёта: " + e.getMessage());
                    }
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неизвестная команда.");
            }
        }
    }

    private static Person selectPerson(BmiService service, Scanner scanner) {
        if (service.isEmpty()) {
            System.out.println("Список пользователей пуст.");
            return null;
        }
        List<Person> people = service.getAll();
        for (int i = 0; i < people.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, people.get(i).getName());
        }
        System.out.print("Выберите номер: ");
        try {
            int index = Integer.parseInt(scanner.nextLine().trim()) - 1;
            return service.getByIndex(index);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка ввода: введите целое число.");
            return null;
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Ошибка выбора: " + e.getMessage());
            return null;
        }
    }
}