package ru.yandex.practicum;

public class NoHintsLeftException extends Exception { // все подходящие слова уже показаны как подсказки
    public NoHintsLeftException(String message) {
        super(message);
    }
}