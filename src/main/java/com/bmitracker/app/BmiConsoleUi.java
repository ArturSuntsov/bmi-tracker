package com.bmitracker.app;

import com.bmitracker.exception.PersonNotFoundException;
import com.bmitracker.exception.StorageException;
import com.bmitracker.exception.UnrealisticMetricsException;
import com.bmitracker.model.Adult;
import com.bmitracker.model.Athlete;
import com.bmitracker.model.BmiMeasurement;
import com.bmitracker.model.Person;
import com.bmitracker.service.BmiService;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class BmiConsoleUi {
    private final BmiService service;
    private final Scanner scanner;

    public BmiConsoleUi(BmiService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        while (true) {
            printMenu();
            String choice = readLine("Выберите действие: ");

            switch (choice) {
                case "1" -> handleAddPerson();
                case "2" -> handleAddMeasurement();
                case "3" -> handleShowAll();
                case "4" -> handleShowHistory();
                case "5" -> handleFindByName();
                case "6" -> handleShowAverageBmi();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Неизвестная команда.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n1. Добавить пользователя");
        System.out.println("2. Добавить новый замер пользователю");
        System.out.println("3. Показать всех (сортировка по текущему ИМТ)");
        System.out.println("4. Показать отсортированную историю замеров и рекомендацию");
        System.out.println("5. Найти пользователя по имени");
        System.out.println("6. Показать средний ИМТ по группе");
        System.out.println("0. Выход");
    }

    private void handleAddPerson() {
        String name = readLine("Имя: ");
        String type = readLine("Тип (1 - Взрослый, 2 - Спортсмен): ");
        double weight = readDouble("Вес (кг): ");
        double height = readDouble("Рост (см): ");

        try {
            Person person = createPerson(type, name, weight, height);
            service.addPerson(person);
            System.out.println("Пользователь добавлен и сохранён.");
        } catch (UnrealisticMetricsException | IllegalArgumentException | StorageException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private Person createPerson(String type, String name, double weight, double height) {
        return switch (type) {
            case "1" -> new Adult(name, weight, height);
            case "2" -> new Athlete(name, weight, height);
            default -> throw new IllegalArgumentException("Неверный тип пользователя: выберите 1 или 2.");
        };
    }

    private void handleAddMeasurement() {
        Person selected = selectPerson();
        if (selected == null) {
            return;
        }

        double weight = readDouble("Новый вес (кг): ");
        double height = readDouble("Новый рост (см): ");

        try {
            service.addMeasurement(selected, weight, height, LocalDate.now());
            System.out.println("Замер добавлен и сохранён: " + selected.getLatestMeasurement());
        } catch (UnrealisticMetricsException | IllegalArgumentException | StorageException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void handleShowAll() {
        if (service.isEmpty()) {
            System.out.println("Список пользователей пуст.");
            return;
        }
        for (Person person : service.getSortedByBmi()) {
            System.out.println(person);
        }
    }

    private void handleShowHistory() {
        Person selected = selectPerson();
        if (selected == null) {
            return;
        }
        System.out.println("История замеров (по возрастанию ИМТ):");
        for (BmiMeasurement measurement : selected.getSortedHistoryByBmi()) {
            System.out.println("  " + measurement);
        }
        System.out.println("Рекомендация: " + selected.getRecommendation());
    }

    private void handleFindByName() {
        String name = readLine("Введите имя для поиска: ");
        try {
            Person found = service.findByName(name);
            System.out.println("Найден: " + found);
            System.out.println("Рекомендация: " + found.getRecommendation());
        } catch (PersonNotFoundException | IllegalArgumentException e) {
            System.out.println("Ошибка поиска: " + e.getMessage());
        }
    }

    private void handleShowAverageBmi() {
        try {
            System.out.printf("Средний ИМТ по группе: %.2f%n", service.getAverageBmi());
        } catch (IllegalStateException e) {
            System.out.println("Ошибка расчёта: " + e.getMessage());
        }
    }

    private Person selectPerson() {
        if (service.isEmpty()) {
            System.out.println("Список пользователей пуст.");
            return null;
        }
        List<Person> people = service.getAll();
        for (int i = 0; i < people.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, people.get(i).getName());
        }
        int index = readInt("Выберите номер: ") - 1;
        try {
            return service.getByIndex(index);
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Ошибка выбора: " + e.getMessage());
            return null;
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private double readDouble(String prompt) {
        while (true) {
            String input = readLine(prompt).replace(',', '.');
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка ввода: введите число.");
            }
        }
    }

    private int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка ввода: введите целое число.");
            }
        }
    }
}