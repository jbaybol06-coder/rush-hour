package hu.nye.prt.rushhour.io;

import hu.nye.prt.rushhour.model.Board;
import hu.nye.prt.rushhour.model.Orientation;
import hu.nye.prt.rushhour.model.Position;
import hu.nye.prt.rushhour.model.Vehicle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Converts a board to and from its text form. The same text is used for level files
 * and for the database. One line per row, '.' for a free cell, a letter for a vehicle:
 * <pre>
 * ....CC......
 * AAD.....F...
 * </pre>
 * Lines that are empty or start with '#' are ignored.
 */
public final class BoardFormat {

    /** Character used for a free cell. */
    public static final char EMPTY = '.';

    /**
     * Utility class, not instantiated.
     */
    private BoardFormat() {
    }

    /**
     * Writes a board as text.
     *
     * @param board the board
     * @return one line per row, rows separated by '\n'
     */
    public static String format(Board board) {
        char[][] grid = new char[board.rows()][board.cols()];
        for (char[] row : grid) {
            java.util.Arrays.fill(row, EMPTY);
        }
        for (Vehicle vehicle : board.vehicles()) {
            for (Position cell : vehicle.cells()) {
                grid[cell.row()][cell.col()] = vehicle.id();
            }
        }
        List<String> lines = new ArrayList<>();
        for (char[] row : grid) {
            lines.add(new String(row));
        }
        return String.join("\n", lines);
    }

    /**
     * Reads a board from text.
     *
     * @param text the board text
     * @return the board
     * @throws IllegalArgumentException if the text is empty, ragged, has bad characters or bad vehicles
     */
    public static Board parse(String text) {
        List<String> lines = text.lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .toList();
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("The board text is empty");
        }
        int cols = lines.get(0).length();
        Map<Character, List<Position>> cells = new TreeMap<>();
        for (int row = 0; row < lines.size(); row++) {
            String line = lines.get(row);
            if (line.length() != cols) {
                throw new IllegalArgumentException("Row " + (row + 1) + " has " + line.length()
                        + " cells, expected " + cols);
            }
            for (int col = 0; col < cols; col++) {
                char ch = line.charAt(col);
                if (ch == EMPTY) {
                    continue;
                }
                if (!Character.isLetter(ch)) {
                    throw new IllegalArgumentException("Unexpected character '" + ch + "' in row " + (row + 1));
                }
                cells.computeIfAbsent(Character.toUpperCase(ch), id -> new ArrayList<>())
                        .add(new Position(row, col));
            }
        }
        Board board = new Board(lines.size(), cols);
        for (Map.Entry<Character, List<Position>> entry : cells.entrySet()) {
            board = board.withVehicle(toVehicle(entry.getKey(), entry.getValue()));
        }
        return board;
    }

    /**
     * Builds a vehicle from the cells marked with its letter.
     *
     * @param id    the vehicle letter
     * @param cells the marked cells in row-major order
     * @return the vehicle
     * @throws IllegalArgumentException if the cells do not form one straight, unbroken line
     */
    private static Vehicle toVehicle(char id, List<Position> cells) {
        if (cells.size() < Vehicle.MIN_LENGTH) {
            throw new IllegalArgumentException("Vehicle " + id + " must cover at least "
                    + Vehicle.MIN_LENGTH + " cells");
        }
        Position first = cells.get(0);
        boolean sameRow = cells.stream().allMatch(p -> p.row() == first.row());
        boolean sameCol = cells.stream().allMatch(p -> p.col() == first.col());
        if (!sameRow && !sameCol) {
            throw new IllegalArgumentException("Vehicle " + id + " is not a straight line");
        }
        Orientation orientation = sameRow ? Orientation.HORIZONTAL : Orientation.VERTICAL;
        Vehicle vehicle = new Vehicle(id, first, cells.size(), orientation);
        if (!vehicle.cells().equals(cells)) {
            throw new IllegalArgumentException("Vehicle " + id + " has a gap");
        }
        return vehicle;
    }
}
