package ru.yandex.practicum;

public class WordNotFoundInDictionary extends Exception {

    private final String word;

    public WordNotFoundInDictionary(String word) {
        super("Слова \"" + word + "\" нет в словаре");
        this.word = word;
    }

    public String getWord() {
        return word;
    }
}