package ru.yandex.practicum;

public class GameOverException extends Exception { // Попытка сделать ход или попросить подсказку после завершения игры
    public GameOverException(String message) {
        super(message);
    }
}