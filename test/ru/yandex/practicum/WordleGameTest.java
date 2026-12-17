package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameTest {

    private static PrintWriter log;
    private WordleDictionary dictionary;
    private WordleGame game;

    @BeforeAll
    static void setUpLog() {
        log = new PrintWriter(System.out, true);
    }
    @BeforeEach
    void setUp() throws EmptyDictionaryException {
        dictionary = new WordleDictionary(
                List.of("норка", "насос", "ветер", "лампа", "зебра",
                        "город", "какао", "бутон", "песец", "осока"), log);
        game = new WordleGame(dictionary, log, new Random(42));
    }

    private List<String> wrongWords(int count) {
        List<String> result = new ArrayList<>();
        for (String word : dictionary.getWords()) {
            if (!word.equals(game.getAnswer())) {
                result.add(word);
            }
            if (result.size() == count) {
                break;
            }
        }
        return result;
    }

    @Test
    void newGameHasSixStepsAndEmptyHistory() {
        assertAll(
                () -> assertEquals(6, game.getSteps()),
                () -> assertFalse(game.isOver()),
                () -> assertFalse(game.isWon()),
                () -> assertTrue(game.getHistory().isEmpty()),
                () -> assertTrue(dictionary.contains(game.getAnswer())),
                () -> assertEquals(dictionary.getSize(), game.getCandidates().size())
        );
    }

    @Test
    void correctGuessWins() throws Exception {
        String feedback = game.makeMove(game.getAnswer());

        assertAll(
                () -> assertEquals("+++++", feedback),
                () -> assertTrue(game.isWon()),
                () -> assertTrue(game.isOver()),
                () -> assertEquals(5, game.getSteps())
        );
    }

    @Test
    void wrongGuessConsumesStepAndIsRecorded() throws Exception {
        String word = wrongWords(1).get(0);
        String feedback = game.makeMove(word);

        assertAll(
                () -> assertEquals(WordleDictionary.compare(word, game.getAnswer()), feedback),
                () -> assertEquals(5, game.getSteps()),
                () -> assertFalse(game.isWon()),
                () -> assertEquals(1, game.getHistory().size()),
                () -> assertEquals(feedback, game.getHistory().get(word))
        );
    }

    @Test
    void invalidInputDoesNotConsumeStep() {
        assertAll(
                () -> assertThrows(InvalidWordException.class, () -> game.makeMove("кот")),
                () -> assertThrows(InvalidWordException.class, () -> game.makeMove("hello")),
                () -> assertThrows(InvalidWordException.class, () -> game.makeMove("")),
                () -> assertThrows(InvalidWordException.class, () -> game.makeMove(null)),
                () -> assertEquals(6, game.getSteps()),
                () -> assertTrue(game.getHistory().isEmpty())
        );
    }

    @Test
    void unknownWordDoesNotConsumeStep() {
        WordNotFoundInDictionary exception = assertThrows(WordNotFoundInDictionary.class,
                () -> game.makeMove("сахар"));

        assertAll(
                () -> assertEquals("сахар", exception.getWord()),
                () -> assertEquals(6, game.getSteps()),
                () -> assertTrue(game.getHistory().isEmpty())
        );
    }

    @Test
    void sixWrongGuessesLoseGame() throws Exception {
        List<String> words = wrongWords(6);
        int expectedSteps = 6;

        for (String word : words) {
            game.makeMove(word);
            expectedSteps--;
            assertEquals(expectedSteps, game.getSteps());
        }

        assertAll(
                () -> assertTrue(game.isOver()),
                () -> assertFalse(game.isWon()),
                () -> assertEquals(0, game.getSteps())
        );
    }

    @Test
    void moveAfterGameOverThrows() throws Exception {
        game.makeMove(game.getAnswer());
        assertThrows(GameOverException.class, () -> game.makeMove("норка"));
    }

    @Test
    void answerAlwaysStaysAmongCandidates() throws Exception {
        for (String word : wrongWords(3)) {
            game.makeMove(word);
            assertTrue(game.getCandidates().contains(game.getAnswer()),
                    "Ответ потерян после хода " + word);
        }
    }

    @Test
    void historyIsUnmodifiable() {
        assertThrows(UnsupportedOperationException.class,
                () -> game.getHistory().put("норка", "+++++"));
    }

    @Test
    void constructorRejectsNullArguments() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> new WordleGame(null, log)),
                () -> assertThrows(IllegalArgumentException.class, () -> new WordleGame(dictionary, null)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new WordleGame(dictionary, log, null))
        );
    }
}