package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class WordleTest {

    private static PrintWriter log;

    @BeforeAll
    static void setUpLog() {
        log = new PrintWriter(System.out, true); // не закрываем
    }

    private static Random fixedRandom(int index) {
        return new Random() {
            @Override
            public int nextInt(int bound) {
                if (index < 0 || index >= bound) {
                    throw new IllegalArgumentException("Индекс " + index + " вне границ " + bound);
                }
                return index;
            }
        };
    }

    private static int playAutomatically(WordleGame game) throws Exception {
        int moves = 0;
        while (!game.isOver()) {
            String hint = game.suggestWord();
            game.makeMove(hint);
            moves++;

            assertTrue(game.getCandidates().contains(game.getAnswer()),
                    "Ответ " + game.getAnswer() + " потерян после хода " + hint);
            if (moves > WordleGame.MAX_STEPS) {
                fail("Игра не завершилась за " + WordleGame.MAX_STEPS + " ходов");
            }
        }
        return moves;
    }

    private static void assertAllWordsSolved(WordleDictionary dictionary) throws Exception {
        for (int i = 0; i < dictionary.getSize(); i++) {
            WordleGame game = new WordleGame(dictionary, log, fixedRandom(i));
            int moves = playAutomatically(game);

            assertTrue(game.isWon(), "Компьютер не угадал слово " + game.getAnswer());
            assertTrue(moves <= WordleGame.MAX_STEPS,
                    "Слово " + game.getAnswer() + " угадано за " + moves + " ходов");
        }
    }

    @Test
    void computerWinsEveryWordOfSmallDictionary() throws Exception {
        WordleDictionary dictionary = new WordleDictionary(
                List.of("норка", "насос", "ветер", "лампа", "зебра",
                        "город", "какао", "бутон", "песец", "осока"), log);

        assertAllWordsSolved(dictionary);
    }

    @Test
    void computerWinsWordsWithRepeatedLetters() throws Exception {
        WordleDictionary dictionary = new WordleDictionary(
                List.of("какао", "топот", "город", "молот", "хохол",
                        "шакал", "сарай", "банан", "атака", "аллея"), log);

        assertAllWordsSolved(dictionary);
    }

    @Test
    void computerPlaysRealDictionary() throws Exception {
        Path file = Path.of("words_ru.txt");
        assumeTrue(Files.exists(file), "Файл words_ru.txt не найден — тест пропущен");
        try (PrintWriter quietLog = new PrintWriter(OutputStream.nullOutputStream())) {
            WordleDictionary dictionary = new WordleDictionaryLoader(quietLog).load(file.toString());

            int step = Math.max(1, dictionary.getSize() / 200);
            List<Integer> indices = new ArrayList<>();
            for (int i = 0; i < dictionary.getSize(); i += step) {
                indices.add(i);
            }

            int wins = 0;
            int movesSum = 0;
            List<String> failures = new ArrayList<>();

            for (int index : indices) {
                WordleGame game = new WordleGame(dictionary, quietLog, fixedRandom(index));
                movesSum += playAutomatically(game);
                if (game.isWon()) {
                    wins++;
                } else {
                    failures.add(game.getAnswer());
                }
            }

            int played = indices.size();
            System.out.println("Автоигра: " + wins + " побед из " + played
                    + ", среднее число ходов " + String.format("%.2f", (double) movesSum / played));
            if (!failures.isEmpty()) {
                System.out.println("Проигрыши: " + failures.subList(0, Math.min(10, failures.size())));
            }

            assertTrue(wins >= played * 0.9,
                    "Слишком мало побед: " + wins + " из " + played
                            + "; примеры проигрышей: " + failures.subList(0, Math.min(10, failures.size())));
        }
    }
}