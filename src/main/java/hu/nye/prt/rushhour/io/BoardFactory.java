package hu.nye.prt.rushhour.io;

import hu.nye.prt.rushhour.model.Board;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

/**
 * Creates boards: the built-in default level, an empty board, or a level read from a .txt file
 * (Factory Method pattern: one place with clearly named ways to build a board).
 */
public final class BoardFactory {

    /** The built-in 6x12 two-player level used when no level file is given. */
    public static final String DEFAULT_LAYOUT = String.join("\n",
            "....CC......",
            "..D.....F...",
            "AAD.....F...",
            "...GGG..F.BB",
            "......H.....",
            "......H.....");

    private static final Logger LOG = Logger.getLogger(BoardFactory.class.getName());

    /**
     * Utility class, not instantiated.
     */
    private BoardFactory() {
    }

    /**
     * Builds the default level.
     *
     * @return a new 6x12 board with both hero cars and some obstacles
     */
    public static Board defaultBoard() {
        return BoardFormat.parse(DEFAULT_LAYOUT);
    }

    /**
     * Builds an empty board for the editor.
     *
     * @param rows number of rows
     * @param cols number of columns
     * @return a board with no vehicles
     */
    public static Board emptyBoard(int rows, int cols) {
        return new Board(rows, cols);
    }

    /**
     * Reads a level from a text file in {@link BoardFormat}.
     *
     * @param path the file
     * @return the board in the file
     * @throws IOException              if the file cannot be read
     * @throws IllegalArgumentException if the file content is not a valid board
     */
    public static Board fromFile(Path path) throws IOException {
        return BoardFormat.parse(Files.readString(path, StandardCharsets.UTF_8));
    }

    /**
     * Reads a level file, falling back to the default level if the file is missing or invalid.
     *
     * @param path the file, or null for none
     * @return the board from the file, or the default board
     */
    public static Board fromFileOrDefault(Path path) {
        if (path == null) {
            return defaultBoard();
        }
        try {
            Board board = fromFile(path);
            LOG.info(() -> "Loaded level " + path);
            return board;
        } catch (IOException | IllegalArgumentException e) {
            LOG.warning(() -> "Cannot load level " + path + " (" + e.getMessage() + "), using default board");
            return defaultBoard();
        }
    }
}
