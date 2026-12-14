package hu.nye.prt.rushhour.io;

import hu.nye.prt.rushhour.model.Board;
import hu.nye.prt.rushhour.model.Orientation;
import hu.nye.prt.rushhour.model.Position;
import hu.nye.prt.rushhour.model.Side;
import hu.nye.prt.rushhour.model.Vehicle;

import java.util.Optional;

/**
 * Draws a board for the console, with column letters, row numbers and the exits of the hero cars.
 * <pre>
 *     a b c d
 *  1  . . C C
 *  2  A A . .   -&gt; exit of A (you)
 * </pre>
 */
public class BoardPrinter {

    /**
     * Renders the board as console text.
     *
     * @param board the board to draw
     * @return the multi-line drawing
     */
    public String print(Board board) {
        StringBuilder text = new StringBuilder("    ");
        for (int col = 0; col < board.cols(); col++) {
            text.append((char) ('a' + col)).append(' ');
        }
        text.append('\n');
        for (int row = 0; row < board.rows(); row++) {
            text.append(String.format("%2d  ", row + 1));
            for (int col = 0; col < board.cols(); col++) {
                char symbol = board.vehicleAt(new Position(row, col))
                        .map(Vehicle::id)
                        .orElse(BoardFormat.EMPTY);
                text.append(symbol).append(' ');
            }
            text.append(exitMarker(board, row)).append('\n');
        }
        text.append(verticalExitNote(board));
        return text.toString();
    }

    /**
     * Returns the marker shown after a row that contains a horizontal hero car.
     *
     * @param board the board
     * @param row   the zero-based row
     * @return the marker text, or an empty string
     */
    private String exitMarker(Board board, int row) {
        StringBuilder marker = new StringBuilder();
        for (Side side : Side.values()) {
            Optional<Vehicle> hero = board.vehicle(side.heroId());
            if (hero.isPresent() && hero.get().orientation() == Orientation.HORIZONTAL
                    && hero.get().start().row() == row) {
                marker.append(side == Side.HUMAN
                        ? "  -> exit of A (you)"
                        : "  <- exit of B (computer) on the left");
            }
        }
        return marker.toString();
    }

    /**
     * Returns a note for hero cars standing vertically, whose exits are at the top or bottom.
     *
     * @param board the board
     * @return the note lines, or an empty string
     */
    private String verticalExitNote(Board board) {
        StringBuilder note = new StringBuilder();
        board.vehicle(Side.HUMAN.heroId())
                .filter(v -> v.orientation() == Orientation.VERTICAL)
                .ifPresent(v -> note.append("A (you) exits at the bottom\n"));
        board.vehicle(Side.COMPUTER.heroId())
                .filter(v -> v.orientation() == Orientation.VERTICAL)
                .ifPresent(v -> note.append("B (computer) exits at the top\n"));
        return note.toString();
    }
}
