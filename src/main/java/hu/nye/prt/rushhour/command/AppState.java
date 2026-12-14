package hu.nye.prt.rushhour.command;

import hu.nye.prt.rushhour.model.Board;
import hu.nye.prt.rushhour.persistence.BoardDao;

import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Everything the menu commands share: the board being edited, the player, the database,
 * the console input and output, and whether the program keeps running.
 */
public class AppState {

    private final String playerName;
    private final BoardDao boardDao;
    private final Supplier<String> input;
    private final Consumer<String> output;
    private final Random random;
    private Board board;
    private boolean running = true;

    /**
     * Creates the application state.
     *
     * @param board      the starting board
     * @param playerName the name the user typed at start
     * @param boardDao   where boards are saved
     * @param input      gives the next typed line, or null at end of input
     * @param output     receives everything shown to the user
     * @param random     random source for the computer player
     */
    public AppState(Board board, String playerName, BoardDao boardDao,
                    Supplier<String> input, Consumer<String> output, Random random) {
        this.board = board;
        this.playerName = playerName;
        this.boardDao = boardDao;
        this.input = input;
        this.output = output;
        this.random = random;
    }

    /**
     * Returns the board being edited.
     *
     * @return the current board
     */
    public Board board() {
        return board;
    }

    /**
     * Replaces the board being edited.
     *
     * @param board the new board
     */
    public void setBoard(Board board) {
        this.board = board;
    }

    /**
     * Returns the player's name.
     *
     * @return the name typed at start
     */
    public String playerName() {
        return playerName;
    }

    /**
     * Returns the board storage.
     *
     * @return the DAO for saved boards
     */
    public BoardDao boardDao() {
        return boardDao;
    }

    /**
     * Returns the console input.
     *
     * @return the line supplier
     */
    public Supplier<String> input() {
        return input;
    }

    /**
     * Returns the console output.
     *
     * @return the line consumer
     */
    public Consumer<String> output() {
        return output;
    }

    /**
     * Shows a line to the user.
     *
     * @param message the text
     */
    public void print(String message) {
        output.accept(message);
    }

    /**
     * Returns the random source.
     *
     * @return the Random for the computer player
     */
    public Random random() {
        return random;
    }

    /**
     * Tells whether the menu loop should continue.
     *
     * @return false after the exit command
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Ends the menu loop.
     */
    public void stop() {
        running = false;
    }
}
