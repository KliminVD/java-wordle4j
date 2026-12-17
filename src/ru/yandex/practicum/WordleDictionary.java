package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class WordleDictionary {

    public static final int WORD_LENGTH = 5;
    private static final String WORD_PATTERN = "[а-я]{" + WORD_LENGTH + "}";
    private static final int LETTERS_COUNT = 'я' - 'а' + 1;
    private final List<String> words;
    private final Set<String> index;
    private final PrintWriter log;

    public WordleDictionary(List<String> rawWords, PrintWriter log) throws EmptyDictionaryException {
        if (rawWords == null || log == null) {
            throw new IllegalArgumentException("Список слов и лог не могут быть null");
        }
        this.log = log;

        Set<String> unique = new LinkedHashSet<>();
        for (String raw : rawWords) {
            String word = normalize(raw);
            if (isValidWord(word)) {
                unique.add(word);
            }
        }
        if (unique.isEmpty()) {
            throw new EmptyDictionaryException("В словаре нет ни одного слова из " + WORD_LENGTH + " русских букв");
        }

        this.words = List.copyOf(unique);
        this.index = new HashSet<>(this.words);
        log.println("Словарь готов: " + words.size() + " подходящих слов из " + rawWords.size() + " строк");
    }

    public int getSize() {
        return words.size();
    }

    public List<String> getWords() {
        return words;
    }

    public static String normalize(String raw) { // нормализация слов
        if (raw == null) {
            return "";
        }
        return raw.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

    public static boolean isValidWord(String word) { // проверка, что слово состоит из 5 русских букв
        return word != null && word.length() == WORD_LENGTH && word.matches(WORD_PATTERN);
    }

    public boolean contains(String word) {
        String normalized = normalize(word);
        return isValidWord(normalized) && index.contains(normalized);
    }

    public String randomWord(Random random) { // выдает рандомное слово
        return words.get(random.nextInt(words.size()));
    }

    public static String compare(String guess, String answer) { // Сравнение догадки с ответом
        if (!isValidWord(guess) || !isValidWord(answer)) {
            throw new IllegalArgumentException("Ожидались два нормализованных слова из " + WORD_LENGTH + " букв: " + guess + ", " + answer);
        }
        int[] rest = new int[LETTERS_COUNT];
        for (int i = 0; i < WORD_LENGTH; i++) {
            rest[answer.charAt(i) - 'а']++;
        }
        StringBuilder result = new StringBuilder("-".repeat(WORD_LENGTH));

        // проход 1: точные совпадения
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                result.setCharAt(i, '+');
                rest[guess.charAt(i) - 'а']--;
            }
        }
        // вторая проходка если буква в другом месте
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (result.charAt(i) == '+') {
                continue;
            }
            int letter = guess.charAt(i) - 'а';
            if (rest[letter] > 0) {
                result.setCharAt(i, '^');
                rest[letter]--;
            }
        }
        return result.toString();
    }
}