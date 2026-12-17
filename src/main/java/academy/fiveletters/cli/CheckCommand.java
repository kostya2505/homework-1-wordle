package academy.fiveletters.cli;

import academy.fiveletters.game.Game;
import academy.fiveletters.game.GameSession;
import academy.fiveletters.game.InvalidGuessException;
import academy.fiveletters.game.dictionary.Dictionary;
import academy.fiveletters.game.dictionary.DictionaryLoader;
import academy.fiveletters.game.result.GuessResult;
import academy.fiveletters.game.settings.Category;
import academy.fiveletters.game.settings.Difficulty;
import academy.fiveletters.game.settings.GameSettings;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Represents a command to check word guesses against an answer. */
public final class CheckCommand {

    private final PrintStream out;
    private final Dictionary dictionary;

    /**
     * Constructs a new CheckCommand with the specified output stream and dictionary.
     *
     * @param out the output stream to use for printing messages
     * @param dictionary the dictionary to use for the game
     */
    public CheckCommand(PrintStream out, Dictionary dictionary) {
        this.out = Objects.requireNonNull(out);
        this.dictionary = Objects.requireNonNull(dictionary);
    }

    /**
     * Constructs a new CheckCommand with the specified output stream and a default dictionary.
     *
     * @param out the output stream to use for printing messages
     */
    public CheckCommand(PrintStream out) {
        this(out, DictionaryLoader.load());
    }

    /**
     * Runs the command with the provided arguments.
     *
     * @param args the command line arguments
     * @return the exit code (0 for success, non-zero for failure)
     */
    public int run(String[] args) {
        Options options;
        try {
            options = parse(args);
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
            return 1;
        }

        if (options.hasAnswer && options.hasSeed) {
            out.println("Нельзя одновременно указывать --answer и --seed");
            return 1;
        }
        if (!options.hasAnswer && !options.hasSeed) {
            out.println("Не указан --answer или --seed");
            return 1;
        }
        if (options.guesses.isEmpty()) {
            out.println("Не указаны --guess");
            return 1;
        }

        GameSession gameSession;
        try {
            gameSession = createSession(options);
        } catch (IllegalArgumentException e) {
            out.println("Некорректные параметры: " + e.getMessage());
            return 1;
        }

        ResultFormatter formatter = new ResultFormatter();
        for (String guess : options.guesses) {
            if (gameSession.state().isGameOver()) {
                break;
            }
            try {
                GuessResult result = Game.applyGuess(gameSession, guess);
                out.println(formatter.format(result));
            } catch (InvalidGuessException e) {
                out.println(e.getMessage());
                return 1;
            }
        }
        return 0;
    }

    private GameSession createSession(Options options) {
        Dictionary activeDictionary = options.difficulty == Difficulty.NORMAL && options.category == Category.GENERAL
                ? dictionary
                : GameSettings.loadDictionary(options.difficulty, options.category);
        int maxAttempts = Math.max(options.guesses.size(), options.difficulty.maxAttempts());
        return options.hasSeed
                ? Game.startGame(activeDictionary, maxAttempts, options.seed)
                : new GameSession(activeDictionary, options.answer, maxAttempts);
    }

    private Options parse(String[] args) {
        Options options = new Options();
        int i = 0;
        while (i < args.length) {
            String flag = args[i];
            switch (flag) {
                case "--answer" -> {
                    options.answer = requireValue(args, ++i, "--answer");
                    options.hasAnswer = true;
                    i++;
                }
                case "--guess" -> {
                    options.guesses.add(requireValue(args, ++i, "--guess"));
                    i++;
                }
                case "--seed" -> {
                    options.seed = Long.parseLong(requireValue(args, ++i, "--seed"));
                    options.hasSeed = true;
                    i++;
                }
                case "--difficulty" -> {
                    options.difficulty = Difficulty.fromName(requireValue(args, ++i, "--difficulty"));
                    i++;
                }
                case "--category" -> {
                    options.category = Category.fromName(requireValue(args, ++i, "--category"));
                    i++;
                }
                default -> throw new IllegalArgumentException("Неизвестный аргумент: " + flag);
            }
        }
        return options;
    }

    /**
     * Requires a value for a command line flag.
     *
     * @param args the command line arguments
     * @param i the index of the flag value
     * @param s the flag name
     * @return the flag value
     * @throws IllegalArgumentException if the flag value is missing
     */
    private String requireValue(String[] args, int i, String s) {
        if (i >= args.length) {
            throw new IllegalArgumentException("Флаг " + s + " требует значения");
        }
        return args[i];
    }

    /** Разобранные аргументы команды. */
    private static final class Options {
        private String answer = "";
        private boolean hasAnswer;
        private boolean hasSeed;
        private long seed;
        private Difficulty difficulty = Difficulty.NORMAL;
        private Category category = Category.GENERAL;
        private final List<String> guesses = new ArrayList<>();
    }
}
