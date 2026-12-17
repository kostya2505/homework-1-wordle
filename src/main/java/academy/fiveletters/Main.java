package academy.fiveletters;

import academy.fiveletters.cli.CheckCommand;
import academy.fiveletters.cli.ConsoleApp;
import academy.fiveletters.game.settings.GameSettings;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Точка входа в игру «5 букв». */
public final class Main {

    /** Приватный конструктор для запрета создания экземпляров этого класса. */
    private Main() {}

    /**
     * Основной метод программы, который запускает приложение.
     *
     * @param args Массив строковых аргументов, переданных при запуске программы.
     */
    static void main(String[] args) {
        if (args.length > 0 && ("check".equals(args[0]) || "replay".equals(args[0]))) {
            int exit = new CheckCommand(System.out).run(Arrays.copyOfRange(args, 1, args.length));
            System.exit(exit);
        }

        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        new ConsoleApp(in, System.out, new GameSettings()).run();
    }
}
