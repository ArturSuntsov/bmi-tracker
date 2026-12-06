package com.bmitracker.service;

import com.bmitracker.exception.PersonNotFoundException;
import com.bmitracker.model.Person;
import com.bmitracker.storage.JsonBmiStorage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BmiService {
    private final List<Person> people = new ArrayList<>();
    private final JsonBmiStorage storage;

    public BmiService() {
        this.storage = null;
    }

    public BmiService(JsonBmiStorage storage) {
        this.storage = storage;
        this.people.addAll(storage.load());
    }

    public void addPerson(Person person) {
        if (person == null) {
            throw new IllegalArgumentException("Нельзя добавить null вместо пользователя.");
        }
        people.add(person);
        persist();
    }

    public void addMeasurement(Person person, double weightKg, double heightCm, LocalDate date) {
        if (person == null) {
            throw new IllegalArgumentException("Пользователь не может быть null.");
        }
        person.addMeasurement(weightKg, heightCm, date);
        persist();
    }

    public Person findByName(String name) throws PersonNotFoundException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя для поиска не может быть пустым.");
        }
        for (Person person : people) {
            if (person.getName().equalsIgnoreCase(name.trim())) {
                return person;
            }
        }
        throw new PersonNotFoundException(name.trim());
    }

    public Person getByIndex(int index) {
        if (index < 0 || index >= people.size()) {
            throw new IndexOutOfBoundsException("Пользователя с номером " + (index + 1) + " не существует.");
        }
        return people.get(index);
    }

    public List<Person> getAll() {
        return Collections.unmodifiableList(people);
    }

    public List<Person> getSortedByBmi() {
        List<Person> sorted = new ArrayList<>(people);
        Collections.sort(sorted);
        return sorted;
    }

    public double getAverageBmi() {
        if (people.isEmpty()) {
            throw new IllegalStateException("Невозможно рассчитать средний ИМТ: список пользователей пуст.");
        }
        double sum = 0.0;
        for (Person person : people) {
            sum += person.getCurrentBmi();
        }
        return sum / people.size();
    }

    public boolean isEmpty() {
        return people.isEmpty();
    }

    private void persist() {
        if (storage != null) {
            storage.save(people);
        }
    }
}