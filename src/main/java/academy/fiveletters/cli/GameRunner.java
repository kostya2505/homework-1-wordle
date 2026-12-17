package academy.fiveletters.cli;

import academy.fiveletters.game.Game;
import academy.fiveletters.game.GameSession;
import academy.fiveletters.game.InvalidGuessException;
import academy.fiveletters.game.result.GameStatus;
import academy.fiveletters.game.result.GuessResult;
import academy.fiveletters.game.result.Hint;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.Optional;

/**
 * The GameRunner class handles the execution of a game session in the console. It interacts with the user to receive
 * guesses and provides feedback on the progress of the game.
 */
public final class GameRunner {

    private static final int DECIMAL_BASE = 10;
    private static final int HUNDRED_BASE = 100;

    private static final int TEENS_FROM = 11;
    private static final int TEENS_TO = 14;
    private static final int FEW_FROM = 2;
    private static final int FEW_TO = 4;
    private static final int ONE = 1;

    private final BufferedReader in;
    private final PrintStream out;
    private final GameSession gameSession;
    private final ResultFormatter formatter = new ResultFormatter();
    private final boolean extended;
    private final boolean colored;

    /**
     * Constructs a new GameRunner with the specified input, output, and game session.
     *
     * @param in the input stream to read user commands
     * @param out the output stream to print game messages
     * @param gameSession the game session to manage
     */
    public GameRunner(BufferedReader in, PrintStream out, GameSession gameSession) {
        this(in, out, gameSession, false);
    }

    /**
     * Конструктор с расширенными возможностями: подсказки и цветной вывод.
     *
     * @param in поток ввода
     * @param out поток вывода
     * @param gameSession текущая партия
     * @param extended включить ли подсказки и цветной вывод
     */
    public GameRunner(BufferedReader in, PrintStream out, GameSession gameSession, boolean extended) {
        this.in = Objects.requireNonNull(in);
        this.out = Objects.requireNonNull(out);
        this.gameSession = Objects.requireNonNull(gameSession);
        this.extended = extended;
        this.colored = extended && colorSupported();
    }

    /** Runs the game session, allowing the user to make guesses and receive feedback until the game is complete. */
    public void run() {
        if (extended) {
            out.println("Введите слово или ? для подсказки. Подсказок: " + gameSession.hintsRemaining() + ".");
        }
        while (!gameSession.state().isGameOver()) {
            out.print("> ");
            out.flush();

            String line = readLine();
            if (line == null) {
                return;
            }
            if (extended && "?".equals(line.strip())) {
                printHint();
                continue;
            }

            try {
                GuessResult result = Game.applyGuess(gameSession, line);

                out.println(colored ? formatter.formatColored(result) : formatter.format(result));

                GameStatus status = gameSession.status();
                if (status == GameStatus.WON) {
                    out.println("Победа! Слово угадано за "
                            + gameSession.attemptsUsed() + " "
                            + attemptsWord(gameSession.attemptsUsed()));
                } else if (status == GameStatus.LOST) {
                    out.println("Неудача. Загаданное слово: " + gameSession.answer());
                } else {
                    out.println("Осталось попыток: " + (gameSession.maxAttempts() - gameSession.attemptsUsed()));
                }
            } catch (InvalidGuessException e) {
                out.println(e.getMessage());
            }
        }
    }

    private void printHint() {
        Optional<Hint> issued = gameSession.useHint();
        if (issued.isEmpty()) {
            out.println(gameSession.hintsRemaining() == 0 ? "Подсказки закончились." : "Все буквы уже известны.");
            return;
        }

        StringBuilder mask = new StringBuilder();
        for (int position = 0; position < gameSession.answer().length(); position++) {
            if (position > 0) {
                mask.append(' ');
            }
            char letter = '_';
            for (Hint hint : gameSession.revealedLetters()) {
                if (hint.position() == position) {
                    letter = hint.letter();
                }
            }
            mask.append(letter);
        }
        out.println("Подсказка: " + mask);
        out.println("Осталось подсказок: " + gameSession.hintsRemaining());
    }

    private static boolean colorSupported() {
        String forceColor = System.getenv("FORCE_COLOR");
        if (forceColor != null && !"0".equals(forceColor)) {
            return true;
        }
        return System.getenv("NO_COLOR") == null;
    }

    /**
     * Determines the correct word to use in messages based on the number of attempts.
     *
     * @param attempts the number of attempts made
     * @return a string representing the number of attempts
     */
    static String attemptsWord(int attempts) {
        int mod10 = attempts % DECIMAL_BASE;
        int mod100 = attempts % HUNDRED_BASE;
        if (mod100 >= TEENS_FROM && mod100 <= TEENS_TO) {
            return "попыток";
        }
        if (mod10 == ONE) {
            return "попытку";
        }
        if (mod10 >= FEW_FROM && mod10 <= FEW_TO) {
            return "попытки";
        }
        return "попыток";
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
