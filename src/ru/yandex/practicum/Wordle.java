package ru.yandex.practicum;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Random;

public class Wordle {

    private static final String DICTIONARY_FILE = "words_ru.txt";
    private static final String LOG_FILE = "log.txt";

    public static void main(String[] args) {
        PrintWriter log;
        try {
            log = createLog();
        } catch (LogInitializationException e) {
            System.out.println(e.getMessage()); // Лога ещё нет, сообщение в консоли
            return;
        }
        try (log) {
            run(log);
        }
    }

    private static PrintWriter createLog() throws LogInitializationException {
        try {
            return new PrintWriter(new FileWriter(LOG_FILE, StandardCharsets.UTF_8), true);
        } catch (IOException e) {
            throw new LogInitializationException("Не удалось создать лог-файл " + LOG_FILE, e);
        }
    }

    private static void run(PrintWriter log) {
        try {
            WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
            WordleDictionary dictionary = loader.load(DICTIONARY_FILE);
            System.out.println("Словарь загружен: " + dictionary.getSize() + " слов");
            System.out.println("Пример слова: " + dictionary.randomWord(new Random()));
        } catch (DictionaryLoadException | EmptyDictionaryException e) {
            e.printStackTrace(log);
            System.out.println("Не удалось запустить игру: " + e.getMessage());
        }
    }
}