package academy.fiveletters.bonus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.fiveletters.cli.ResultFormatter;
import academy.fiveletters.cli.SessionStats;
import academy.fiveletters.game.Game;
import academy.fiveletters.game.GameSession;
import academy.fiveletters.game.dictionary.Dictionary;
import academy.fiveletters.game.result.GameStatus;
import academy.fiveletters.game.result.GuessResult;
import academy.fiveletters.game.result.Hint;
import academy.fiveletters.game.settings.Category;
import academy.fiveletters.game.settings.Difficulty;
import academy.fiveletters.game.settings.GameSettings;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Проверки бонусных возможностей игровой модели. */
@DisplayName("Бонусы. Сложность, категории, подсказки, статистика, цвет")
class BonusGameTest {

    private static final Dictionary DICT = new Dictionary(List.of("озеро", "арбуз", "сорок", "книга"));

    @Test
    @DisplayName("Словари сложностей и категорий содержат минимум 50 слов по 5 букв")
    void bonusDictionariesAreValid() {
        for (Difficulty difficulty : Difficulty.values()) {
            assertValidDictionary(difficulty.dictionary());
        }
        for (Category category : Category.values()) {
            if (category != Category.GENERAL) {
                assertValidDictionary(category.dictionary());
            }
        }
    }

    private static void assertValidDictionary(Dictionary dictionary) {
        assertThat(dictionary.size()).isGreaterThanOrEqualTo(50);
        assertThat(dictionary.words())
                .allSatisfy(word -> assertThat(word).hasSize(5).matches("[а-яё]{5}"));
    }

    @Test
    @DisplayName("Уровни сложности меняют лимит попыток")
    void difficultiesChangeAttempts() {
        assertThat(Difficulty.EASY.maxAttempts()).isEqualTo(8);
        assertThat(Difficulty.NORMAL.maxAttempts()).isEqualTo(6);
        assertThat(Difficulty.HARD.maxAttempts()).isEqualTo(4);
        assertThat(Difficulty.NORMAL.next()).isEqualTo(Difficulty.HARD);
        assertThat(Difficulty.HARD.next()).isEqualTo(Difficulty.EASY);
        assertThat(Difficulty.EASY.next()).isEqualTo(Difficulty.NORMAL);
    }

    @Test
    @DisplayName("Настройки выбирают словарь категории и лимит попыток сложности")
    void settingsChooseCategoryAndDifficulty() {
        GameSettings settings = new GameSettings();

        assertThat(settings.difficulty()).isEqualTo(Difficulty.NORMAL);
        assertThat(settings.category()).isEqualTo(Category.GENERAL);
        assertThat(settings.maxAttempts()).isEqualTo(6);

        settings.nextCategory();
        settings.nextDifficulty();

        assertThat(settings.category()).isEqualTo(Category.ANIMALS);
        assertThat(settings.difficulty()).isEqualTo(Difficulty.HARD);
        assertThat(settings.maxAttempts()).isEqualTo(4);
        assertThat(settings.dictionary().words()).contains("кошка");

        GameSession first = settings.startGame(42L);
        GameSession second = settings.startGame(42L);
        assertThat(first.answer()).isEqualTo(second.answer());
        assertThat(settings.dictionary().contains(first.answer())).isTrue();
    }

    @Test
    @DisplayName("Подсказки открывают буквы, не тратят попытку и ограничены лимитом")
    void hintsRevealLettersWithoutSpendingAttempts() {
        GameSession session = new GameSession(DICT, "озеро", 6);

        assertThat(session.useHint()).contains(new Hint(0, 'о'));
        assertThat(session.useHint()).contains(new Hint(1, 'з'));
        assertThat(session.useHint()).isEmpty();

        assertThat(session.hints()).containsExactly(new Hint(0, 'о'), new Hint(1, 'з'));
        assertThat(session.hintsRemaining()).isZero();
        assertThat(session.attemptsUsed()).isZero();
        assertThat(session.status()).isEqualTo(GameStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("Подсказка пропускает уже угаданные на месте буквы и показывает их")
    void hintsSkipGuessedPositions() {
        Dictionary dictionary = new Dictionary(List.of("озеро", "осень"));
        GameSession session = new GameSession(dictionary, "озеро", 6);

        Game.applyGuess(session, "осень");

        assertThat(session.useHint()).contains(new Hint(1, 'з'));
        assertThat(session.revealedLetters()).containsExactly(new Hint(0, 'о'), new Hint(1, 'з'), new Hint(2, 'е'));
        assertThat(session.useHint()).contains(new Hint(3, 'р'));
        assertThat(session.hintsRemaining()).isZero();
        assertThat(session.attemptsUsed()).isEqualTo(1);
    }

    @Test
    @DisplayName("В завершённой партии подсказки недоступны")
    void hintsAreUnavailableAfterGameOver() {
        GameSession session = new GameSession(DICT, "озеро", 6);
        Game.applyGuess(session, "озеро");

        assertThatThrownBy(session::useHint).isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Статистика считает партии, победы, попытки и подсказки")
    void statisticsCountCompletedGames() {
        GameSession won = new GameSession(DICT, "озеро", 6);
        won.useHint();
        Game.applyGuess(won, "арбуз");
        Game.applyGuess(won, "озеро");

        GameSession lost = new GameSession(DICT, "озеро", 6);
        for (int i = 0; i < 6; i++) {
            Game.applyGuess(lost, "книга");
        }

        SessionStats stats = new SessionStats();
        stats.record(won);
        stats.record(lost);

        assertThat(stats.games()).isEqualTo(2);
        assertThat(stats.wins()).isEqualTo(1);
        assertThat(stats.losses()).isEqualTo(1);
        assertThat(stats.winRatePercent()).isEqualTo(50);
        assertThat(stats.averageAttempts()).isEqualTo(4.0);
        assertThat(stats.totalHints()).isEqualTo(1);
        assertThat(stats.summary())
                .contains(
                        "партий — 2",
                        "побед — 1",
                        "поражений — 1",
                        "процент побед — 50",
                        "среднее попыток — 4.00",
                        "подсказок — 1");
    }

    @Test
    @DisplayName("Цветной формат добавляет ANSI-цвета, обычный формат не меняется")
    void coloredFormatterPreservesPlainText() {
        ResultFormatter formatter = new ResultFormatter();
        GuessResult result = Game.applyGuess(new GameSession(DICT, "озеро", 6), "арбуз");

        assertThat(formatter.format(result)).isEqualTo("❌🟡❌❌🟡 арбуз");
        assertThat(formatter.formatColored(result))
                .contains("\u001B[33m", "\u001B[90m")
                .doesNotContain("\u001B[32m");
        assertThat(formatter.formatColored(result).replaceAll("\u001B\\[[0-9;]*m", ""))
                .isEqualTo(formatter.format(result));

        GuessResult win = Game.applyGuess(new GameSession(DICT, "озеро", 6), "озеро");
        assertThat(formatter.formatColored(win)).contains("\u001B[32m");
    }
}
