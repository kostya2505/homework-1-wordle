package academy.fiveletters.game;

import academy.fiveletters.game.dictionary.Dictionary;
import academy.fiveletters.game.result.GameStatus;
import academy.fiveletters.game.result.Hint;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Represents a game session with a specific answer, maximum attempts, and history of attempts. */
public class GameSession {

    /** Максимальное число подсказок за партию. */
    public static final int MAX_HINTS = 2;

    private final Dictionary dictionary;

    /** The answer to be guessed in the game. */
    private final String answer;

    /** The maximum number of attempts allowed in the game. */
    private final int maxAttempts;

    /** A history of attempts made in the game. */
    private final List<String> attemptsHistory = new ArrayList<>();

    /** The current state of the game. */
    private GameState state = new InProgressState();

    /** Выданные в этой партии подсказки. */
    private final List<Hint> hints = new ArrayList<>();

    /**
     * Constructs a new game session with the given answer and maximum attempts.
     *
     * @param answer the answer to be guessed
     * @param maxAttempts the maximum number of attempts allowed
     * @throws IllegalArgumentException if the answer is null or does not have the correct length
     * @throws IllegalArgumentException if the maximum attempts is less than 1
     */
    public GameSession(Dictionary dictionary, String answer, int maxAttempts) {
        this.dictionary = Objects.requireNonNull(dictionary, "dictionary");
        Objects.requireNonNull(answer, "answer");
        if (answer.length() != Dictionary.WORD_LENGTH) {
            throw new IllegalArgumentException("Слова должны иметь только " + Dictionary.WORD_LENGTH
                    + " букв, получено: " + answer.length() + " букв");
        }
        if (!dictionary.contains(answer)) {
            throw new IllegalArgumentException("Загаданное слово отсутствует в словаре: \"" + answer + "\"");
        }
        if (maxAttempts < 1) {
            throw new IllegalArgumentException("Максимальное количество попыток должно быть больше 0: " + maxAttempts);
        }
        this.answer = answer;
        this.maxAttempts = maxAttempts;
    }

    /**
     * Returns the answer to be guessed in the game.
     *
     * @return the answer
     */
    public String answer() {
        return answer;
    }

    /**
     * Returns the maximum number of attempts allowed in the game.
     *
     * @return the maximum number of attempts
     */
    public int maxAttempts() {
        return maxAttempts;
    }

    /**
     * Returns the number of attempts already used in the game.
     *
     * @return the number of attempts used
     */
    public int attemptsUsed() {
        return attemptsHistory.size();
    }

    /**
     * Returns an unmodifiable list of attempts made in the game.
     *
     * @return an unmodifiable list of attempts
     */
    public List<String> attemptsHistory() {
        return Collections.unmodifiableList(attemptsHistory);
    }

    /**
     * Выдаёт очередную подсказку: открывает первую позицию, которая ещё не была угадана на своём месте и не была
     * открыта предыдущей подсказкой.
     *
     * <p>Подсказка не тратит попытку. После завершения партии подсказки недоступны, а когда лимит исчерпан,
     * возвращается пустой {@code Optional}.
     *
     * @return новая подсказка или пустой {@code Optional}, если подсказки закончились
     * @throws IllegalStateException если партия уже завершена
     */
    public Optional<Hint> useHint() {
        if (state.isGameOver()) {
            throw new IllegalStateException("Игра уже завершена со статусом: " + state.getStatus());
        }
        if (hints.size() >= MAX_HINTS) {
            return Optional.empty();
        }
        boolean[] revealed = revealedPositions();
        for (int position = 0; position < answer.length(); position++) {
            if (!revealed[position]) {
                Hint hint = new Hint(position, answer.charAt(position));
                hints.add(hint);
                return Optional.of(hint);
            }
        }
        return Optional.empty();
    }

    /**
     * Возвращает все уже известные буквы ответа: правильно угаданные на своём месте и открытые подсказками.
     *
     * @return неизменяемый список известных букв в порядке позиций
     */
    public List<Hint> revealedLetters() {
        boolean[] revealed = revealedPositions();
        List<Hint> result = new ArrayList<>();
        for (int position = 0; position < revealed.length; position++) {
            if (revealed[position]) {
                result.add(new Hint(position, answer.charAt(position)));
            }
        }
        return List.copyOf(result);
    }

    private boolean[] revealedPositions() {
        boolean[] revealed = new boolean[answer.length()];
        for (Hint hint : hints) {
            revealed[hint.position()] = true;
        }
        for (String attempt : attemptsHistory) {
            for (int position = 0; position < answer.length(); position++) {
                if (attempt.charAt(position) == answer.charAt(position)) {
                    revealed[position] = true;
                }
            }
        }
        return revealed;
    }

    /**
     * Возвращает выданные подсказки.
     *
     * @return неизменяемый список подсказок
     */
    public List<Hint> hints() {
        return List.copyOf(hints);
    }

    /**
     * Возвращает, сколько подсказок ещё осталось.
     *
     * @return остаток подсказок
     */
    public int hintsRemaining() {
        return MAX_HINTS - hints.size();
    }

    /**
     * Returns the current state of the game.
     *
     * @return the game state
     */
    public GameState state() {
        return state;
    }

    /**
     * Returns the current status of the game.
     *
     * @return the game status
     */
    public GameStatus status() {
        return state.getStatus();
    }

    Dictionary dictionary() {
        return dictionary;
    }

    /**
     * Adds a new attempt to the game session.
     *
     * @param attempt the attempt to add
     * @throws IllegalStateException if the game session is not in progress
     */
    void addAttempt(String attempt) {
        if (state.isGameOver()) {
            throw new IllegalStateException("Игра уже завершена со статусом: " + state.getStatus());
        }
        attemptsHistory.add(attempt);
    }

    /**
     * Sets a new state for the game session.
     *
     * @param newState the new state to set
     * @throws IllegalArgumentException if the new state is null
     */
    void setState(GameState newState) {
        this.state = Objects.requireNonNull(newState, "newState");
    }
}
