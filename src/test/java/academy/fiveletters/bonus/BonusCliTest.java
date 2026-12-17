package academy.fiveletters.bonus;

import static org.assertj.core.api.Assertions.assertThat;

import academy.fiveletters.cli.CheckCommand;
import academy.fiveletters.cli.ConsoleApp;
import academy.fiveletters.cli.GameRunner;
import academy.fiveletters.cli.ResultFormatter;
import academy.fiveletters.game.Game;
import academy.fiveletters.game.GameSession;
import academy.fiveletters.game.dictionary.Dictionary;
import academy.fiveletters.game.settings.Category;
import academy.fiveletters.game.settings.Difficulty;
import academy.fiveletters.game.settings.GameSettings;
import academy.fiveletters.support.CliRunner;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Проверки бонусных возможностей интерфейса. */
@DisplayName("Бонусы. Меню, подсказки в консоли, replay")
class BonusCliTest {

    private static final Dictionary DICT = new Dictionary(List.of("озеро", "арбуз", "сорок", "книга"));

    @Test
    @DisplayName("Подсказка вводится знаком ? и не тратит попытку")
    void hintWorksInConsole() {
        GameSession session = new GameSession(DICT, "озеро", 6);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        GameRunner runner = new GameRunner(new BufferedReader(new StringReader("?\nозеро\n")), out, session, true);

        runner.run();

        assertThat(bytes.toString(StandardCharsets.UTF_8))
                .contains("Подсказка: о _ _ _ _")
                .contains("Победа!");
        assertThat(session.attemptsUsed()).isEqualTo(1);
        assertThat(session.hints()).hasSize(1);
    }

    @Test
    @DisplayName("Подсказка в консоли показывает угаданные буквы и не повторяет их")
    void hintShowsCorrectlyGuessedLetters() {
        Dictionary dictionary = new Dictionary(List.of("озеро", "осень"));
        GameSession session = new GameSession(dictionary, "озеро", 6);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        GameRunner runner = new GameRunner(new BufferedReader(new StringReader("осень\n?\n")), out, session, true);

        runner.run();

        assertThat(bytes.toString(StandardCharsets.UTF_8)).contains("Подсказка: о з е _ _");
        assertThat(session.hints()).hasSize(1);
        assertThat(session.revealedLetters()).hasSize(3);
    }

    @Test
    @DisplayName("Расширенное меню переключает сложность и категорию и показывает статистику")
    void extendedMenuCyclesSettings() {
        GameSettings settings = new GameSettings();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        ConsoleApp app = new ConsoleApp(new BufferedReader(new StringReader("2\n3\n4\n0\n")), out, settings);

        app.run();

        assertThat(bytes.toString(StandardCharsets.UTF_8))
                .contains("Сложность: сложная")
                .contains("Категория: животные")
                .contains("Статистика:")
                .contains("До свидания!");
        assertThat(settings.difficulty()).isEqualTo(Difficulty.HARD);
        assertThat(settings.category()).isEqualTo(Category.ANIMALS);
    }

    @Test
    @DisplayName("Replay по seed и попыткам воспроизводит те же результаты")
    void checkBySeedReplaysTheSameResults() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        List<String> guesses = List.of("арбуз", "книга", "озеро");

        int exit = new CheckCommand(out, DICT).run(new String[] {
            "--seed", "42", "--guess", guesses.get(0), "--guess", guesses.get(1), "--guess", guesses.get(2)
        });

        assertThat(exit).isZero();

        GameSession session = Game.startGame(DICT, Game.DEFAULT_MAX_ATTEMPTS, 42L);
        StringBuilder expected = new StringBuilder();
        ResultFormatter formatter = new ResultFormatter();
        for (String guess : guesses) {
            if (session.state().isGameOver()) {
                break;
            }
            expected.append(formatter.format(Game.applyGuess(session, guess))).append(System.lineSeparator());
        }
        assertThat(bytes.toString(StandardCharsets.UTF_8)).isEqualTo(expected.toString());
    }

    @Test
    @DisplayName("Команда replay детерминирована при одинаковых seed, настройках и попытках")
    void replayCommandIsDeterministic() {
        String[] args = {"replay", "--seed", "2026", "--difficulty", "easy", "--category", "animals", "--guess", "кошка"
        };

        var first = CliRunner.run(args);
        var second = CliRunner.run(args);

        assertThat(first.exitCode()).isZero();
        assertThat(second.exitCode()).isZero();
        assertThat(first.stdout()).isEqualTo(second.stdout()).contains("кошка");
    }
}
