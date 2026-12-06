package com.bmitracker.exception;

public class PersonNotFoundException extends Exception {
    public PersonNotFoundException(String name) {
        super("Пользователь с именем '" + name + "' не найден в системе.");
    }
}