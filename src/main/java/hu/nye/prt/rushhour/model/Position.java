package hu.nye.prt.rushhour.model;

/**
 * An immutable cell coordinate on the board (value object).
 * Rows and columns are counted from 0 inside the program. On screen the column
 * is a letter (a, b, c, ...) and the row a number from 1, so row 2, column 1 is "b3".
 *
 * @param row the zero-based row index
 * @param col the zero-based column index
 */
public record Position(int row, int col) {

    /**
     * Returns this position moved by a number of cells along an axis.
     *
     * @param orientation horizontal changes the column, vertical changes the row
     * @param distance    signed number of cells (negative = left or up)
     * @return the shifted position; it may lie outside the board
     */
    public Position shift(Orientation orientation, int distance) {
        return orientation == Orientation.HORIZONTAL
                ? new Position(row, col + distance)
                : new Position(row + distance, col);
    }

    /**
     * Parses a screen label such as "b3" or "C10".
     *
     * @param label a column letter followed by a 1-based row number
     * @return the position the label names
     * @throws IllegalArgumentException if the label is not in that form
     */
    public static Position parse(String label) {
        if (label == null || !label.trim().matches("[A-Za-z][0-9]{1,2}")) {
            throw new IllegalArgumentException("Bad position '" + label + "', expected e.g. b3");
        }
        String text = label.trim().toLowerCase();
        int col = text.charAt(0) - 'a';
        int row = Integer.parseInt(text.substring(1)) - 1;
        if (row < 0) {
            throw new IllegalArgumentException("Row numbers start at 1: " + label);
        }
        return new Position(row, col);
    }

    /**
     * Returns the screen label of this position.
     *
     * @return the label, for example "b3"
     */
    public String label() {
        return "" + (char) ('a' + col) + (row + 1);
    }
}
