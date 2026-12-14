package hu.nye.prt.rushhour;

import hu.nye.prt.rushhour.command.AppState;
import hu.nye.prt.rushhour.command.Menu;
import hu.nye.prt.rushhour.io.BoardFactory;
import hu.nye.prt.rushhour.model.Board;
import hu.nye.prt.rushhour.persistence.BoardDao;
import hu.nye.prt.rushhour.persistence.JdbcBoardDao;
import hu.nye.prt.rushhour.persistence.PersistenceException;

import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Entry point of the two-player Rush Hour command line game.
 */
public final class Main {

    /** JDBC URL of the local SQLite database file. */
    public static final String DATABASE_URL = "jdbc:sqlite:rushhour.db";

    /**
     * Utility class, not instantiated.
     */
    private Main() {
    }

    /**
     * Starts the program: asks the player's name, loads the level and opens the menu.
     *
     * @param args optional path of a level file; the default level is used if it is missing or invalid
     */
    public static void main(String[] args) {
        LoggingConfig.configure(Path.of("logs"));
        Scanner scanner = new Scanner(System.in);
        Supplier<String> input = () -> scanner.hasNextLine() ? scanner.nextLine() : null;
        Consumer<String> output = System.out::println;

        output.accept("=== Two-player Rush Hour ===");
        output.accept("Your name:");
        String name = input.get();
        if (name == null || name.isBlank()) {
            name = "Player";
        }

        Board board = BoardFactory.fromFileOrDefault(args.length > 0 ? Path.of(args[0]) : null);
        BoardDao boardDao;
        try {
            boardDao = new JdbcBoardDao(DATABASE_URL);
        } catch (PersistenceException e) {
            output.accept("Cannot open the database: " + e.getMessage());
            return;
        }

        AppState state = new AppState(board, name.trim(), boardDao, input, output, new Random());
        output.accept("Hello, " + state.playerName() + "! Type 'help' for the commands, 'play' to start.");
        Menu.standard().run(state);
    }
}
