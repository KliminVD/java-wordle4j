package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.Arrays;

/**
 * Ограничения на загаданное слово, накопленные из истории ходов.
 * Знает, какие буквы зафиксированы, какие запрещены на позициях
 * и сколько раз каждая буква может встречаться.
 */
public class WordleConstraints {

    private static final int LENGTH = WordleDictionary.WORD_LENGTH;
    private static final int LETTERS = 'я' - 'а' + 1;

    private final char[] fixed = new char[LENGTH];
    private final boolean[][] forbidden = new boolean[LENGTH][LETTERS];
    private final int[] minCount = new int[LETTERS];
    private final int[] maxCount = new int[LETTERS];
    private final PrintWriter log;

    public WordleConstraints(PrintWriter log) {
        if (log == null) {
            throw new IllegalArgumentException("Лог не может быть null");
        }
        this.log = log;
        Arrays.fill(maxCount, LENGTH);
    }

    public void addGuess(String guess, String feedback) { // учитывает очередной ход
        if (!WordleDictionary.isValidWord(guess) || feedback == null || feedback.length() != LENGTH) {
            throw new IllegalArgumentException("Некорректные данные хода: " + guess + ", " + feedback);
        }

        int[] marks = new int[LETTERS]; // сколько раз буква получила '+' или '^'
        boolean[] hasMiss = new boolean[LETTERS]; // получала ли буква '-'

        for (int i = 0; i < LENGTH; i++) {
            char letter = guess.charAt(i);
            int index = letter - 'а';
            char mark = feedback.charAt(i);

            switch (mark) {
                case '+':
                    if (fixed[i] != 0 && fixed[i] != letter) {
                        throw new IllegalStateException(
                                "Позиция " + i + " уже зафиксирована буквой '" + fixed[i] + "', получена '" + letter + "'");
                    }
                    fixed[i] = letter;
                    marks[index]++;
                    break;
                case '^':
                    forbidden[i][index] = true;
                    marks[index]++;
                    break;
                case '-':
                    forbidden[i][index] = true;
                    hasMiss[index] = true;
                    break;
                default:
                    throw new IllegalArgumentException("Неизвестный символ подсказки: '" + mark + "'");
            }
        }

        for (int c = 0; c < LETTERS; c++) {
            if (marks[c] > minCount[c]) {
                minCount[c] = marks[c];
            }
            if (hasMiss[c] && marks[c] < maxCount[c]) {
                maxCount[c] = marks[c];
            }
            if (minCount[c] > maxCount[c]) {
                throw new IllegalStateException("Противоречие для буквы '" + (char) ('а' + c)
                        + "': минимум " + minCount[c] + " больше максимума " + maxCount[c]);
            }
        }
        log.println("Ограничения: " + this);
    }

    public boolean accepts(String word) { // Может ли слово быть загаданным при текущих ограничениях
        if (!WordleDictionary.isValidWord(word)) {
            return false;
        }

        int[] counts = new int[LETTERS];
        for (int i = 0; i < LENGTH; i++) {
            char letter = word.charAt(i);
            int index = letter - 'а';
            if (fixed[i] != 0 && letter != fixed[i])
                return false;
            if (forbidden[i][index])
                return false;
            counts[index]++;
        }
        for (int c = 0; c < LETTERS; c++) {
            if (counts[c] < minCount[c] || counts[c] > maxCount[c]) {
                return false;
            }
        }
        return true;
    }

    public String getFixedPattern() {
        StringBuilder pattern = new StringBuilder(LENGTH);
        for (char letter : fixed) {
            pattern.append(letter == 0 ? '?' : letter);
        }
        return pattern.toString();
    }

    @Override
    public String toString() {
        StringBuilder description = new StringBuilder("позиции=").append(getFixedPattern());
        description.append("; минимум:");
        for (int c = 0; c < LETTERS; c++) {
            if (minCount[c] > 0) {
                description.append(' ').append((char) ('а' + c)).append(">=").append(minCount[c]);
            }
        }
        description.append("; максимум:");
        for (int c = 0; c < LETTERS; c++) {
            if (maxCount[c] < LENGTH) {
                description.append(' ').append((char) ('а' + c)).append("<=").append(maxCount[c]);
            }
        }
        return description.toString();
    }
}