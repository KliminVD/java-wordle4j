package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class WordleDictionaryLoader {
    private final PrintWriter log;

    public WordleDictionaryLoader(PrintWriter log) {
        if (log == null) {
            throw new IllegalArgumentException("Лог не может быть null");
        }
        this.log = log;
    }

    public WordleDictionary load(String fileName) throws DictionaryLoadException, EmptyDictionaryException { // загрузка слов из файла
        log.println("Читаю словарь: " + fileName);
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while (line != null) {
                lines.add(line);
                line = reader.readLine();
            }
        } catch (IOException e) {
            e.printStackTrace(log);
            throw new DictionaryLoadException("Не удалось прочитать файл словаря: " + fileName, e);
        }

        log.println("Прочитано строк: " + lines.size());
        return new WordleDictionary(lines, log);
    }
}