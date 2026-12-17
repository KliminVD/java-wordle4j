package ru.yandex.practicum;

public class DictionaryLoadException extends Exception { // Ошибка при загрузке словаря - либо нет, либо не читается
    public DictionaryLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}