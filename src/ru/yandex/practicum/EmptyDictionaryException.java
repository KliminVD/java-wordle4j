package ru.yandex.practicum;

public class EmptyDictionaryException extends Exception { // Не осталось ни одного слова после фильтрации
    public EmptyDictionaryException(String message) {
        super(message);
    }
}