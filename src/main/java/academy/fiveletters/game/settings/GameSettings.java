package academy.fiveletters.game.settings;

import academy.fiveletters.game.Game;
import academy.fiveletters.game.GameSession;
import academy.fiveletters.game.dictionary.Dictionary;

/** Текущие настройки игры: сложность, категория и способ выбрать словарь. */
public final class GameSettings {

    private Difficulty difficulty = Difficulty.NORMAL;
    private Category category = Category.GENERAL;

    /** Текущий уровень сложности. */
    public Difficulty difficulty() {
        return difficulty;
    }

    /** Текущая категория. */
    public Category category() {
        return category;
    }

    /** Переключает сложность на следующую по кругу. */
    public void nextDifficulty() {
        difficulty = difficulty.next();
    }

    /** Переключает категорию на следующую по кругу. */
    public void nextCategory() {
        category = category.next();
    }

    /** Лимит попыток текущего уровня. */
    public int maxAttempts() {
        return difficulty.maxAttempts();
    }

    /** Словарь для текущих сложности и категории. */
    public Dictionary dictionary() {
        return loadDictionary(difficulty, category);
    }

    /**
     * Выбирает словарь по сложности и категории.
     *
     * @param difficulty уровень сложности
     * @param category категория слов
     * @return словарь, из которого будет выбрано слово
     */
    public static Dictionary loadDictionary(Difficulty difficulty, Category category) {
        return category == Category.GENERAL ? difficulty.dictionary() : category.dictionary();
    }

    /** Запускает новую партию с текущими настройками и заданным seed. */
    public GameSession startGame(long seed) {
        return Game.startGame(dictionary(), maxAttempts(), seed);
    }
}
