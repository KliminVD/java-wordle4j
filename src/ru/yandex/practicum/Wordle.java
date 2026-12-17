package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

public class Wordle {

    private static final String DICTIONARY_FILE = "words_ru.txt";
    private static final String LOG_FILE = "log.txt";

    public static void main(String[] args) {
        PrintWriter log;
        try {
            log = createLog();
        } catch (LogInitializationException e) {
            System.out.println(e.getMessage()); // лога ещё нет, сообщение в консоли
            return;
        }

        try (log) {
            try {
                start(log);
            } catch (DictionaryLoadException | EmptyDictionaryException e) {
                e.printStackTrace(log);
                System.out.println("Не удалось запустить игру: " + e.getMessage());
            } catch (Exception e) {
                // общий catch: непредвиденные ошибки — в лог, игроку короткое сообщение
                e.printStackTrace(log);
                System.out.println("Внутренняя ошибка игры. Подробности в файле " + LOG_FILE);
            }
        }
    }

    private static PrintWriter createLog() throws LogInitializationException {
        try {
            return new PrintWriter(new FileWriter(LOG_FILE, StandardCharsets.UTF_8), true);
        } catch (IOException e) {
            throw new LogInitializationException("Не удалось создать лог-файл " + LOG_FILE, e);
        }
    }

    private static void start(PrintWriter log) throws DictionaryLoadException, EmptyDictionaryException {
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        WordleDictionary dictionary = loader.load(DICTIONARY_FILE);
        WordleGame game = new WordleGame(dictionary, log);
        playGame(game, log);
    }

    private static void playGame(WordleGame game, PrintWriter log) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            printRules();

            while (!game.isOver()) {
                System.out.println("Осталось попыток: " + game.getSteps());
                System.out.print("> ");

                String input = reader.readLine();
                if (input == null) {
                    log.println("Игра прервана: конец ввода");
                    System.out.println("Ввод завершён. Загаданное слово: " + game.getAnswer());
                    return;
                }
                input = input.trim();

                try {
                    if (input.isEmpty()) {
                        String hint = game.suggestWord();
                        System.out.println("Подсказка: " + hint);
                        continue;
                    }
                    String feedback = game.makeMove(input);
                    System.out.println(feedback);
                } catch (NoHintsLeftException e) {
                    log.println("Подсказка не выдана: " + e.getMessage());
                    System.out.println(e.getMessage());
                } catch (InvalidWordException | WordNotFoundInDictionary e) {
                    log.println("Отклонён ввод \"" + input + "\": " + e.getMessage());
                    System.out.println(e.getMessage() + ". Попытка не потрачена, попробуйте ещё раз.");
                } catch (GameOverException e) {
                    log.println("Ход после завершения игры: " + e.getMessage());
                    break;
                }
            }

            printResult(game);
        } catch (IOException e) {
            e.printStackTrace(log);
            System.out.println("Не удалось прочитать ввод. Игра завершена.");
        }
    }

    private static void printRules() {
        System.out.println("Угадайте слово из пяти русских букв. У вас 6 попыток.");
        System.out.println("+ буква на своём месте, ^ буква есть, но в другом месте, - буквы нет.");
        System.out.println("Пустой Enter — компьютер покажет подходящее слово. Попытка не тратится.");
    }

    private static void printResult(WordleGame game) {
        if (game.isWon()) {
            System.out.println("Победа! Загаданное слово: " + game.getAnswer());
        } else {
            System.out.println("Попытки закончились. Загаданное слово: " + game.getAnswer());
        }
    }
}