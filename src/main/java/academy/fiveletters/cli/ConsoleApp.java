package academy.fiveletters.cli;

import academy.fiveletters.game.GameSession;
import academy.fiveletters.game.result.GameStatus;
import academy.fiveletters.game.settings.GameSettings;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.Random;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

/** Represents a console application for playing the "5 letters" game. */
public final class ConsoleApp {

    private final BufferedReader in;
    private final PrintStream out;
    private final @Nullable Supplier<GameSession> sessionFactory;
    private final @Nullable GameSettings settings;
    private final SessionStats stats = new SessionStats();
    private final Random random = new Random();

    /**
     * Constructs a new ConsoleApp with the specified input, output, and game session factory.
     *
     * <p>Этот конструктор сохраняет базовое меню «1 / 0» и используется тестами с заранее известным ответом.
     *
     * @param in the input stream to read user commands
     * @param out the output stream to print game messages
     * @param sessionFactory the supplier to create a new game session
     */
    public ConsoleApp(BufferedReader in, PrintStream out, Supplier<GameSession> sessionFactory) {
        this.in = Objects.requireNonNull(in);
        this.out = Objects.requireNonNull(out);
        this.sessionFactory = Objects.requireNonNull(sessionFactory);
        this.settings = null;
    }

    /**
     * Конструктор с уровнями сложности, категориями и статистикой.
     *
     * @param in поток ввода
     * @param out поток вывода
     * @param settings текущие настройки игры
     */
    public ConsoleApp(BufferedReader in, PrintStream out, GameSettings settings) {
        this.in = Objects.requireNonNull(in);
        this.out = Objects.requireNonNull(out);
        this.sessionFactory = null;
        this.settings = Objects.requireNonNull(settings);
    }

    /** Runs the console application. */
    public void run() {
        out.println("Добро пожаловать в \"5 букв\"!");

        while (true) {
            printMenu();
            String line = readLine();
            if (line == null) {
                out.println();
                return;
            }

            if (!handleCommand(line.trim())) {
                return;
            }
        }
    }

    private boolean handleCommand(String command) {
        switch (command) {
            case "1" -> playOneGame();
            case "2" -> changeDifficulty();
            case "3" -> changeCategory();
            case "4" -> printStatistics();
            case "0" -> {
                out.println("До свидания!");
                return false;
            }
            default -> printInvalid();
        }
        return true;
    }

    private void playOneGame() {
        GameSession session;
        if (settings != null) {
            long seed = random.nextLong();
            out.println("Сложность: " + settings.difficulty().label() + " (" + settings.maxAttempts()
                    + " попыток), категория: " + settings.category().label());
            out.println("Seed: " + seed);
            session = settings.startGame(seed);
        } else {
            session = Objects.requireNonNull(sessionFactory).get();
        }

        new GameRunner(in, out, session, settings != null).run();

        if (settings != null && session.status() != GameStatus.IN_PROGRESS) {
            stats.record(session);
            out.println(stats.summary());
        }
    }

    private void changeDifficulty() {
        if (settings == null) {
            printInvalid();
            return;
        }
        settings.nextDifficulty();
        out.println("Сложность: " + settings.difficulty().label() + " (" + settings.maxAttempts() + " попыток)");
    }

    private void changeCategory() {
        if (settings == null) {
            printInvalid();
            return;
        }
        settings.nextCategory();
        out.println("Категория: " + settings.category().label());
    }

    private void printStatistics() {
        if (settings == null) {
            printInvalid();
            return;
        }
        out.println(stats.summary());
    }

    private void printInvalid() {
        out.println(settings == null ? "Введите 1 или 0." : "Введите номер пункта меню.");
    }

    /** Prints the main menu options. */
    private void printMenu() {
        out.println();
        out.println("1 - новая игра");
        if (settings != null) {
            out.println(
                    "2 - сложность: " + settings.difficulty().label() + " (" + settings.maxAttempts() + " попыток)");
            out.println("3 - категория: " + settings.category().label());
            out.println("4 - статистика");
        }
        out.println("0 - выход");
        out.print("> ");
        out.flush();
    }

    /**
     * Reads a line of input from the user.
     *
     * @return the line of input, or null if the input stream is closed
     */
    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
