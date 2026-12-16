package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryLoaderTest {

    private static PrintWriter log;

    @BeforeAll
    static void setUpLog() {
        log = new PrintWriter(System.out, true);
    }

    @TempDir
    Path tempDir;

    @Test
    void loadsUtf8File() throws Exception {
        Path file = tempDir.resolve("words.txt");
        Files.write(file, List.of("смурф", "пчела", "домик", "дон", "", "почка"), StandardCharsets.UTF_8);

        WordleDictionary dictionary = new WordleDictionaryLoader(log).load(file.toString());
        assertEquals(4, dictionary.getSize());
        assertTrue(dictionary.contains("почка"));
    }

    @Test
    void missingFileThrowsLoadException() {
        Path missing = tempDir.resolve("no-such-file.txt");
        assertThrows(DictionaryLoadException.class,
                () -> new WordleDictionaryLoader(log).load(missing.toString()));
    }

    @Test
    void fileWithoutFiveLetterWordsThrowsEmptyException() throws Exception {
        Path file = tempDir.resolve("no-words.txt");
        Files.write(file, List.of("невалидные", "словааа", ""), StandardCharsets.UTF_8);

        assertThrows(EmptyDictionaryException.class,
                () -> new WordleDictionaryLoader(log).load(file.toString()));
    }

    @Test
    void rejectsNullLog() {
        assertThrows(IllegalArgumentException.class, () -> new WordleDictionaryLoader(null));
    }
}