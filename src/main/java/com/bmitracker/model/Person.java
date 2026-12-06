package com.bmitracker.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Adult.class, name = "ADULT"),
        @JsonSubTypes.Type(value = Athlete.class, name = "ATHLETE")
})
public abstract class Person implements Comparable<Person> {
    private final String name;
    private final List<BmiMeasurement> history = new ArrayList<>();

    protected Person(String name, double weightKg, double heightCm) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя пользователя не может быть пустым.");
        }
        this.name = name.trim();
        addMeasurement(weightKg, heightCm, LocalDate.now());
    }

    protected Person(String name, List<BmiMeasurement> history) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя пользователя не может быть пустым.");
        }
        if (history == null || history.isEmpty()) {
            throw new IllegalArgumentException("История замеров не может быть пустой.");
        }
        this.name = name.trim();
        this.history.addAll(history);
    }

    public abstract BmiCategory determineCategory(double bmi);

    public final void addMeasurement(double weightKg, double heightCm, LocalDate date) {
        if (weightKg <= 0 || heightCm <= 0) {
            throw new IllegalArgumentException("Вес и рост должны быть строго больше нуля.");
        }
        double heightM = heightCm / 100.0;
        double bmi = weightKg / (heightM * heightM);
        BmiCategory category = determineCategory(bmi);
        history.add(new BmiMeasurement(date, weightKg, heightCm, bmi, category));
    }

    public List<BmiMeasurement> getHistory() {
        return Collections.unmodifiableList(history);
    }

    @JsonIgnore
    public BmiMeasurement getLatestMeasurement() {
        return history.get(history.size() - 1);
    }

    @JsonIgnore
    public List<BmiMeasurement> getSortedHistoryByBmi() {
        List<BmiMeasurement> sorted = new ArrayList<>(history);
        Collections.sort(sorted);
        return sorted;
    }

    @JsonIgnore
    public String getRecommendation() {
        BmiCategory current = getLatestMeasurement().category();
        return switch (current) {
            case UNDERWEIGHT -> "Увеличьте калорийность рациона и проконсультируйтесь со специалистом.";
            case NORMAL -> "Показатели в норме. Поддерживайте текущий режим питания и активности.";
            case OVERWEIGHT -> "Рекомендуется скорректировать рацион и добавить кардионагрузки.";
            case OBESE -> "Высокий риск (уровень " + current.getRiskLevel() + "). Необходима консультация врача.";
        };
    }

    public String getName() {
        return name;
    }

    @JsonIgnore
    public double getCurrentBmi() {
        return getLatestMeasurement().bmi();
    }

    @Override
    public int compareTo(Person other) {
        return Double.compare(this.getCurrentBmi(), other.getCurrentBmi());
    }

    @Override
    public String toString() {
        return String.format("%s (%s) — %s",
                name, getClass().getSimpleName(), getLatestMeasurement());
    }
}