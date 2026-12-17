package academy.fiveletters.game.settings;

import academy.fiveletters.game.Game;
import academy.fiveletters.game.dictionary.Dictionary;
import academy.fiveletters.game.dictionary.DictionaryLoader;
import java.util.Locale;

/** Уровень сложности: набор слов по умолчанию и лимит попыток. */
public enum Difficulty {
    EASY("лёгкая", "/dictionary-easy.txt"),
    NORMAL("обычная", "/dictionary.txt"),
    HARD("сложная", "/dictionary-hard.txt");

    private static final int EASY_ATTEMPTS = 8;
    private static final int HARD_ATTEMPTS = 4;

    private final String label;
    private final String resource;

    Difficulty(String label, String resource) {
        this.label = label;
        this.resource = resource;
    }

    /** Человекочитаемое название уровня. */
    public String label() {
        return label;
    }

    /** Лимит попыток для уровня. */
    public int maxAttempts() {
        return switch (this) {
            case EASY -> EASY_ATTEMPTS;
            case NORMAL -> Game.DEFAULT_MAX_ATTEMPTS;
            case HARD -> HARD_ATTEMPTS;
        };
    }

    /** Словарь уровня: используется, если категория не выбрана. */
    public Dictionary dictionary() {
        return DictionaryLoader.load(resource);
    }

    /** Следующий уровень по кругу — для переключения в меню. */
    public Difficulty next() {
        return switch (this) {
            case EASY -> NORMAL;
            case NORMAL -> HARD;
            case HARD -> EASY;
        };
    }

    /** Разбирает имя уровня из аргумента командной строки без учёта регистра. */
    public static Difficulty fromName(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Неизвестная сложность: " + value, e);
        }
    }
}
