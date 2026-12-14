package hu.nye.prt.rushhour.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * An immutable vehicle: a straight block of 2 or 3 cells with a fixed orientation (value object).
 * Moving a vehicle creates a new Vehicle object instead of changing this one.
 *
 * @param id          an upper-case letter; 'A' and 'B' are the hero cars
 * @param start       the top-left cell of the vehicle
 * @param length      number of cells, between {@link #MIN_LENGTH} and {@link #MAX_LENGTH}
 * @param orientation the axis the vehicle slides along
 */
public record Vehicle(char id, Position start, int length, Orientation orientation) {

    /** Shortest allowed vehicle. */
    public static final int MIN_LENGTH = 2;
    /** Longest allowed vehicle. */
    public static final int MAX_LENGTH = 3;

    /**
     * Validates the vehicle data.
     *
     * @throws IllegalArgumentException if the id is not an upper-case letter or the length is out of range
     */
    public Vehicle {
        if (id < 'A' || id > 'Z') {
            throw new IllegalArgumentException("Vehicle id must be a letter A-Z, got: " + id);
        }
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(orientation, "orientation");
        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Vehicle length must be " + MIN_LENGTH + "-" + MAX_LENGTH + ", got: " + length);
        }
    }

    /**
     * Lists the cells the vehicle covers, from top-left to bottom-right.
     *
     * @return the covered cells in order
     */
    public List<Position> cells() {
        List<Position> cells = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            cells.add(start.shift(orientation, i));
        }
        return cells;
    }

    /**
     * Checks whether the vehicle covers a cell.
     *
     * @param position the cell to check
     * @return true if the cell is part of this vehicle
     */
    public boolean occupies(Position position) {
        return cells().contains(position);
    }

    /**
     * Returns the end cell facing a direction.
     *
     * @param direction +1 for the right/bottom end, -1 for the left/top end
     * @return the leading cell when the vehicle moves in that direction
     */
    public Position front(int direction) {
        return direction > 0 ? start.shift(orientation, length - 1) : start;
    }

    /**
     * Returns a copy of this vehicle slid along its axis.
     *
     * @param delta signed number of cells
     * @return the moved vehicle
     */
    public Vehicle shifted(int delta) {
        return new Vehicle(id, start.shift(orientation, delta), length, orientation);
    }

    /**
     * Tells whether this is one of the two hero cars.
     *
     * @return true for 'A' and 'B'
     */
    public boolean isHero() {
        return Side.ofHero(id).isPresent();
    }
}
