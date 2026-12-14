package hu.nye.prt.rushhour.model;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One turn: slide a vehicle a number of cells along its axis (immutable value object).
 * A positive delta moves right or down, a negative delta moves left or up.
 *
 * @param vehicleId the id of the vehicle to move
 * @param delta     signed number of cells, never 0
 */
public record Move(char vehicleId, int delta) {

    private static final Pattern FORMAT = Pattern.compile("\\s*([A-Za-z])\\s*([+-]?\\d{1,2})\\s*");

    /**
     * Validates the move.
     *
     * @throws IllegalArgumentException if the delta is 0
     */
    public Move {
        if (delta == 0) {
            throw new IllegalArgumentException("A move must slide at least one cell");
        }
        vehicleId = Character.toUpperCase(vehicleId);
    }

    /**
     * Parses a move typed by the player, such as "A +2", "c -1" or "D3".
     *
     * @param text the vehicle letter followed by a signed number of cells
     * @return the parsed move
     * @throws IllegalArgumentException if the text is not in that form
     */
    public static Move parse(String text) {
        Matcher matcher = FORMAT.matcher(text == null ? "" : text);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Bad move '" + text + "', expected e.g. A +2 or C -1");
        }
        return new Move(matcher.group(1).charAt(0), Integer.parseInt(matcher.group(2)));
    }

    /**
     * Returns the move in the same short form the player types.
     *
     * @return for example "A+2" or "C-1"
     */
    @Override
    public String toString() {
        return vehicleId + (delta > 0 ? "+" : "") + delta;
    }
}
