package academy.fiveletters.cli;

import academy.fiveletters.game.GameSession;
import academy.fiveletters.game.result.GameStatus;
import java.util.Locale;

/** Статистика партий за один запуск программы. */
public final class SessionStats {

    private static final int PERCENT = 100;

    private int games;
    private int wins;
    private int losses;
    private int totalAttempts;
    private int totalHints;

    /** Учитывает завершённую партию. */
    public void record(GameSession session) {
        games++;
        if (session.status() == GameStatus.WON) {
            wins++;
        } else if (session.status() == GameStatus.LOST) {
            losses++;
        }
        totalAttempts += session.attemptsUsed();
        totalHints += session.hints().size();
    }

    /** Количество сыгранных партий. */
    public int games() {
        return games;
    }

    /** Количество побед. */
    public int wins() {
        return wins;
    }

    /** Количество поражений. */
    public int losses() {
        return losses;
    }

    /** Процент побед, округлённый вниз. */
    public int winRatePercent() {
        return games == 0 ? 0 : wins * PERCENT / games;
    }

    /** Среднее число попыток на партию. */
    public double averageAttempts() {
        return games == 0 ? 0 : (double) totalAttempts / games;
    }

    /** Количество использованных подсказок. */
    public int totalHints() {
        return totalHints;
    }

    /** Строка для вывода статистики в консоль. */
    public String summary() {
        return String.format(
                Locale.ROOT,
                "Статистика: партий — %d, побед — %d, поражений — %d, процент побед — %d%%, "
                        + "среднее попыток — %.2f, подсказок — %d",
                games,
                wins,
                losses,
                winRatePercent(),
                averageAttempts(),
                totalHints);
    }
}
