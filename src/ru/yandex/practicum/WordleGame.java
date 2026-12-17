package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class WordleGame {

    public static final int MAX_STEPS = 6;

    private final String answer;
    private int steps;
    private final WordleDictionary dictionary;
    private final PrintWriter log;
    private final Random random;
    private final Map<String, String> history; // слово -> подсказка
    private final WordleConstraints constraints;
    private List<String> candidates; // слова, которые ещё могут быть ответом
    private boolean won;

    public WordleGame(WordleDictionary dictionary, PrintWriter log) {
        this(dictionary, log, new Random());
    }

    public WordleGame(WordleDictionary dictionary, PrintWriter log, Random random) {
        if (dictionary == null || log == null || random == null) {
            throw new IllegalArgumentException("Словарь, лог и генератор не могут быть null");
        }
        this.dictionary = dictionary;
        this.log = log;
        this.random = random;
        this.steps = MAX_STEPS;
        this.history = new LinkedHashMap<>();
        this.constraints = new WordleConstraints(log);
        this.candidates = new ArrayList<>(dictionary.getWords());
        this.answer = dictionary.randomWord(random);

        log.println("Новая игра: загадано слово \"" + answer + "\", попыток " + steps
                + ", кандидатов " + candidates.size());
    }

    public String makeMove(String input) // Ход игрока, возвращает шаблон ответа
            throws InvalidWordException, WordNotFoundInDictionary, GameOverException {
        if (isOver()) {
            throw new GameOverException("Игра уже завершена");
        }

        String word = WordleDictionary.normalize(input);
        if (!WordleDictionary.isValidWord(word)) {
            throw new InvalidWordException(
                    "Введите слово из " + WordleDictionary.WORD_LENGTH + " русских букв");
        }
        if (word.equals(answer)) {
            return registerMove(word);
        }
        if (!dictionary.contains(word)) {
            throw new WordNotFoundInDictionary(word);
        }
        return registerMove(word);
    }

    private String registerMove(String word) {
        String feedback = WordleDictionary.compare(word, answer);
        steps--;
        won = word.equals(answer);
        history.put(word, feedback);
        constraints.addGuess(word, feedback);
        candidates = filterCandidates(candidates);

        log.println("Ход: " + word + " -> " + feedback + "; осталось попыток " + steps
                + "; кандидатов " + candidates.size());

        if (steps < 0) {
            throw new IllegalStateException("Попытки ушли в минус: " + steps);
        }
        if (!candidates.contains(answer)) {
            throw new IllegalStateException("Загаданное слово потеряно среди кандидатов: " + answer);
        }
        return feedback;
    }

    private List<String> filterCandidates(List<String> current) {
        List<String> filtered = new ArrayList<>();
        for (String word : current) {
            if (constraints.accepts(word)) {
                filtered.add(word);
            }
        }
        return filtered;
    }

    public int getSteps() {
        return steps;
    }

    public boolean isOver() {
        return won || steps <= 0;
    }

    public boolean isWon() {
        return won;
    }

    public String getAnswer() {
        return answer;
    }

    public Map<String, String> getHistory() {
        return Collections.unmodifiableMap(history);
    }

    public List<String> getCandidates() {
        return Collections.unmodifiableList(candidates);
    }
}