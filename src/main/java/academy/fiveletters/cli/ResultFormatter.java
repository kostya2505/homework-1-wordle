package academy.fiveletters.cli;

import academy.fiveletters.game.result.GuessResult;
import academy.fiveletters.game.result.LetterStatus;

/** The ResultFormatter class formats the result of a guess for display in the console. */
public final class ResultFormatter {

    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String GRAY = "\u001B[90m";

    /**
     * Formats the GuessResult into a string for display.
     *
     * @param result the GuessResult to format
     * @return a string representing the formatted result
     */
    public String format(GuessResult result) {
        StringBuilder sb = new StringBuilder();
        for (LetterStatus status : result.statuses()) {
            sb.append(status.symbol());
        }
        return sb.append(' ').append(result.guess()).toString();
    }

    /**
     * Форматирует результат с ANSI-цветами: угаданные буквы слова окрашиваются в цвет статуса.
     *
     * @param result результат попытки
     * @return строка с ANSI-последовательностями
     */
    public String formatColored(GuessResult result) {
        StringBuilder sb = new StringBuilder();
        for (LetterStatus status : result.statuses()) {
            sb.append(status.symbol());
        }
        sb.append(' ');
        String guess = result.guess();
        for (int i = 0; i < guess.length(); i++) {
            sb.append(color(result.statuses().get(i))).append(guess.charAt(i)).append(RESET);
        }
        return sb.toString();
    }

    private static String color(LetterStatus status) {
        return switch (status) {
            case CORRECT -> GREEN;
            case PRESENT -> YELLOW;
            case ABSENT -> GRAY;
        };
    }
}
