package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryTest {

    private static PrintWriter log;

    @BeforeAll
    static void setUpLog() {
        log = new PrintWriter(System.out, true);
    }

    @Test
    void normalizeLowersCaseTrimsAndReplacesYo() {
        assertAll(
                () -> assertEquals("слезы", WordleDictionary.normalize("    СЛЁЗЫ ")),
                () -> assertEquals("слеза", WordleDictionary.normalize("СЛеЗа")),
                () -> assertEquals("", WordleDictionary.normalize(null)),
                () -> assertEquals("", WordleDictionary.normalize("   "))
        );
    }


    @Test
    void validWordIsFiveRussianLetters() {
        assertAll(
                () -> assertTrue(WordleDictionary.isValidWord("топот")),
                () -> assertFalse(WordleDictionary.isValidWord("топо")),
                () -> assertFalse(WordleDictionary.isValidWord("топтышечка")),
                () -> assertFalse(WordleDictionary.isValidWord("hello")),
                () -> assertFalse(WordleDictionary.isValidWord("топ0т")),
                () -> assertFalse(WordleDictionary.isValidWord(null))
        );
    }

    @Test
    void constructorKeepsOnlyValidUniqueWords() throws EmptyDictionaryException { // конструктор сам отсеит невалидные слова
        WordleDictionary dictionary = new WordleDictionary(List.of("смурф", "СМУРФ", "ёжик", "точка", "дон", "hello", "купец", "пчела", "пчёла"), log);
        assertEquals(4, dictionary.getSize());
        assertEquals(List.of("смурф", "точка", "купец", "пчела"), dictionary.getWords());
    }

    @Test
    void constructorRejectsEmptyResult() {
        assertThrows(EmptyDictionaryException.class,
                () -> new WordleDictionary(List.of("невалидные", "слова!", ""), log));
    }

    @Test
    void constructorRejectsNullArguments() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new WordleDictionary(null, log)),
                () -> assertThrows(IllegalArgumentException.class, () -> new WordleDictionary(List.of("слово"), null))
        );
    }

    @Test
    void containsNormalizesInput() throws EmptyDictionaryException { // метод contains нормализует сам слова
        WordleDictionary dictionary = new WordleDictionary(List.of("слово", "пекло"), log);
        assertAll(
                () -> assertTrue(dictionary.contains("слово")),
                () -> assertTrue(dictionary.contains("СЛОВО")),
                () -> assertTrue(dictionary.contains("пёкло")),
                () -> assertFalse(dictionary.contains("дом")),
                () -> assertFalse(dictionary.contains(""))
        );
    }

    @Test
    void wordsListIsUnmodifiable() throws EmptyDictionaryException { // словарь нельзя изменить
        WordleDictionary dictionary = new WordleDictionary(List.of("пчела"), log);
        assertThrows(UnsupportedOperationException.class, () -> dictionary.getWords().add("слово"));
    }

    @Test
    void compareMarksLetters() { // работоспособность основного функционала
        assertAll(
                () -> assertEquals("++---", WordleDictionary.compare("слово", "слеза")),
                () -> assertEquals("+++++", WordleDictionary.compare("пчела", "пчела")),
                () -> assertEquals("-----", WordleDictionary.compare("слово", "арбуз")),
                () -> assertEquals("+^^^^", WordleDictionary.compare("бваку", "буква"))
        );
    }

    @Test
    void compareHandlesRepeatedLetters() { // обработка нескольких одинаковых букв
        assertAll(
                () -> assertEquals("----+", WordleDictionary.compare("ооооо", "пекло")),
                () -> assertEquals("^+--^", WordleDictionary.compare("фигма", "аиооф")),
                () -> assertEquals("++^--", WordleDictionary.compare("тотем", "топот")),
                () -> assertEquals("+-+--", WordleDictionary.compare("ссссс", "сосок"))
        );
    }

    @Test
    void compareRejectsInvalidArguments() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> WordleDictionary.compare("дон", "фигма")),
                () -> assertThrows(IllegalArgumentException.class, () -> WordleDictionary.compare("hello", "фижма")),
                () -> assertThrows(IllegalArgumentException.class, () -> WordleDictionary.compare(null, "эээээ"))
        );
    }
}