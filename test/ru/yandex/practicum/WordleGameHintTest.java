package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameHintTest {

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
    void suggestWordReturnsValidCandidateWithoutSpendingStep() throws Exception {
        String hint = game.suggestWord();

        assertAll(
                () -> assertTrue(dictionary.contains(hint)),
                () -> assertTrue(game.getCandidates().contains(hint)),
                () -> assertEquals(6, game.getSteps()),
                () -> assertTrue(game.getHistory().isEmpty())
        );
    }

    @Test
    void suggestWordDoesNotRepeatBeforeMove() throws Exception {
        Set<String> hints = new HashSet<>();

        for (int i = 0; i < 5; i++) {
            String hint = game.suggestWord();
            hints.add(hint);
            assertTrue(game.getCandidates().contains(hint));
        }

        assertAll(
                () -> assertEquals(5, hints.size()),
                () -> assertEquals(6, game.getSteps())
        );
    }

    @Test
    void hintRequestsDoNotChangeGameState() throws Exception {
        int candidatesBefore = game.getCandidates().size();

        for (int i = 0; i < 3; i++) {
            game.suggestWord();
        }

        assertAll(
                () -> assertEquals(6, game.getSteps()),
                () -> assertTrue(game.getHistory().isEmpty()),
                () -> assertEquals(candidatesBefore, game.getCandidates().size()),
                () -> assertFalse(game.isOver())
        );
    }

    @Test
    void suggestWordThrowsWhenAllCandidatesShown() throws Exception {
        Set<String> hints = new HashSet<>();

        for (int i = 0; i < dictionary.getSize(); i++) {
            hints.add(game.suggestWord());
        }

        assertAll(
                () -> assertEquals(dictionary.getSize(), hints.size()), // все подсказки различны
                () -> assertThrows(NoHintsLeftException.class, () -> game.suggestWord()),
                () -> assertEquals(6, game.getSteps()),
                () -> assertTrue(game.getHistory().isEmpty())
        );
    }

    @Test
    void suggestedWordCanBePlayedAsMove() throws Exception {
        String hint = game.suggestWord();
        String feedback = game.makeMove(hint);

        assertAll(
                () -> assertEquals(WordleDictionary.compare(hint, game.getAnswer()), feedback),
                () -> assertEquals(5, game.getSteps()),
                () -> assertTrue(game.getHistory().containsKey(hint))
        );
    }

    @Test
    void playedHintIsNotSuggestedAgain() throws Exception {
        String first = game.suggestWord();
        game.makeMove(first);

        if (game.isOver()) { // подсказка оказалась ответом
            assertThrows(GameOverException.class, () -> game.suggestWord());
            return;
        }

        String second = game.suggestWord();
        assertNotEquals(first, second);
    }

    @Test
    void hintAfterMoveIsStillCandidate() throws Exception {
        game.makeMove(wrongWords(1).get(0));

        String hint = game.suggestWord();

        assertAll(
                () -> assertTrue(game.getCandidates().contains(hint)),
                () -> assertFalse(game.getHistory().containsKey(hint)),
                () -> assertEquals(5, game.getSteps())
        );
    }

    @Test
    void suggestWordAfterGameOverThrows() throws Exception {
        game.makeMove(game.getAnswer());

        assertThrows(GameOverException.class, () -> game.suggestWord());
    }
}