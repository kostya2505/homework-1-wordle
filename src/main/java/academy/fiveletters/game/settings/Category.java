package academy.fiveletters.game.settings;

import academy.fiveletters.game.dictionary.Dictionary;
import academy.fiveletters.game.dictionary.DictionaryLoader;
import java.util.Locale;

/** Категория слов. Общая категория берёт словарь выбранного уровня сложности. */
public enum Category {
    GENERAL("общая", ""),
    ANIMALS("животные", "/dictionary-animals.txt"),
    FOOD("еда", "/dictionary-food.txt"),
    CITIES("города", "/dictionary-cities.txt");

    private final String label;
    private final String resource;

    Category(String label, String resource) {
        this.label = label;
        this.resource = resource;
    }

    /** Человекочитаемое название категории. */
    public String label() {
        return label;
    }

    /** Словарь категории; у общей категории своего словаря нет. */
    public Dictionary dictionary() {
        if (resource.isEmpty()) {
            throw new IllegalStateException("Для общей категории словарь задаётся сложностью");
        }
        return DictionaryLoader.load(resource);
    }

    /** Следующая категория по кругу — для переключения в меню. */
    public Category next() {
        return switch (this) {
            case GENERAL -> ANIMALS;
            case ANIMALS -> FOOD;
            case FOOD -> CITIES;
            case CITIES -> GENERAL;
        };
    }

    /** Разбирает имя категории из аргумента командной строки без учёта регистра. */
    public static Category fromName(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Неизвестная категория: " + value, e);
        }
    }
}
