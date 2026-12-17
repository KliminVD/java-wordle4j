package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleConstraintsTest {

    private static PrintWriter log;

    @BeforeAll
    static void setUpLog() {
        log = new PrintWriter(System.out, true);
    }

    @Test
    void allowsEverythingBeforeFirstGuess() {
        WordleConstraints constraints = new WordleConstraints(log);
        assertAll(
                () -> assertTrue(constraints.accepts("ветер")),
                () -> assertTrue(constraints.accepts("лампа")),
                () -> assertEquals("?????", constraints.getFixedPattern())
        );
    }

    @Test
    void fixesGreenLettersAndForbidsPositions() {
        WordleConstraints constraints = new WordleConstraints(log);
        constraints.addGuess("насос", "+^-^-"); // загадано норка

        assertAll(
                () -> assertEquals("н????", constraints.getFixedPattern()),
                () -> assertTrue(constraints.accepts("норка")),
                () -> assertTrue(constraints.accepts("норма")),
                () -> assertFalse(constraints.accepts("насос")), // а запрещена на позиции 1
                () -> assertFalse(constraints.accepts("лампа"))  // на позиции 0 обязана быть н
        );
    }

    @Test
    void excludesAbsentLetters() {
        WordleConstraints constraints = new WordleConstraints(log);
        constraints.addGuess("песец", "-----"); // ни одной из этих букв нет

        assertAll(
                () -> assertTrue(constraints.accepts("норка")),
                () -> assertFalse(constraints.accepts("песец")),
                () -> assertFalse(constraints.accepts("пепел")) // другое слово, но с запрещёнными п и е
        );
    }

    @Test
    void limitsLetterCountWhenSomeMarksAreMisses() {
        WordleConstraints constraints = new WordleConstraints(log);
        constraints.addGuess("ааааа", "----+"); // загадано зебра, ровно одна а

        assertAll(
                () -> assertTrue(constraints.accepts("зебра")),
                () -> assertFalse(constraints.accepts("банан")), // две а
                () -> assertFalse(constraints.accepts("атака"))  // три а
        );
    }

    @Test
    void requiresAllOccurrencesOfRepeatedLetter() {
        WordleConstraints constraints = new WordleConstraints(log);
        constraints.addGuess("осока", "^-^--"); // загадано город

        assertAll(
                () -> assertTrue(constraints.accepts("город")),
                () -> assertFalse(constraints.accepts("бутон")) // только одна о
        );
    }

    @Test
    void answerNeverBecomesForbidden() {
        List<String> answers = List.of("ветер", "какао", "зебра", "лампа", "норка");
        List<String> guesses = List.of("ветер", "какао", "зебра", "лампа", "норка", "ааааа", "ооооо", "песец");

        for (String answer : answers) {
            WordleConstraints constraints = new WordleConstraints(log);
            for (String guess : guesses) {
                constraints.addGuess(guess, WordleDictionary.compare(guess, answer));
                assertTrue(constraints.accepts(answer),
                        "Ответ " + answer + " потерян после хода " + guess);
            }
        }
    }

    @Test
    void rejectsInvalidInput() {
        WordleConstraints constraints = new WordleConstraints(log);
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> constraints.addGuess("кот", "+++")),
                () -> assertThrows(IllegalArgumentException.class, () -> constraints.addGuess("ветер", "xxxxx")),
                () -> assertThrows(IllegalArgumentException.class, () -> constraints.addGuess("ветер", null)),
                () -> assertThrows(IllegalArgumentException.class, () -> new WordleConstraints(null))
        );
    }
}