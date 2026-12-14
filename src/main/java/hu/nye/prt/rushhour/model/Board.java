package hu.nye.prt.rushhour.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * An immutable N x M Rush Hour board with its vehicles. This class holds all game rules.
 * Every change (adding a vehicle, making a move) returns a new Board, so a board
 * can be shared, tested and stored without being changed by accident.
 */
public final class Board {

    /** Smallest allowed number of rows or columns. */
    public static final int MIN_SIZE = 2;
    /** Largest allowed number of columns (one letter per column). */
    public static final int MAX_COLS = 26;
    /** Largest allowed number of rows. */
    public static final int MAX_ROWS = 20;

    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles;
    private final Side winner;

    /**
     * Creates an empty board.
     *
     * @param rows number of rows, {@value #MIN_SIZE}..{@value #MAX_ROWS}
     * @param cols number of columns, {@value #MIN_SIZE}..{@value #MAX_COLS}
     * @throws IllegalArgumentException if a size is out of range
     */
    public Board(int rows, int cols) {
        this(rows, cols, new TreeMap<>(), null);
        if (rows < MIN_SIZE || rows > MAX_ROWS || cols < MIN_SIZE || cols > MAX_COLS) {
            throw new IllegalArgumentException("Board size must be " + MIN_SIZE + "-" + MAX_ROWS
                    + " rows and " + MIN_SIZE + "-" + MAX_COLS + " columns, got " + rows + "x" + cols);
        }
    }

    /**
     * Internal constructor used to build changed copies.
     *
     * @param rows     number of rows
     * @param cols     number of columns
     * @param vehicles the vehicles by id; copied
     * @param winner   the side whose hero has left the board, or null
     */
    private Board(int rows, int cols, Map<Character, Vehicle> vehicles, Side winner) {
        this.rows = rows;
        this.cols = cols;
        this.vehicles = Collections.unmodifiableMap(new TreeMap<>(vehicles));
        this.winner = winner;
    }

    /**
     * Returns the number of rows.
     *
     * @return rows (N)
     */
    public int rows() {
        return rows;
    }

    /**
     * Returns the number of columns.
     *
     * @return columns (M)
     */
    public int cols() {
        return cols;
    }

    /**
     * Returns all vehicles, ordered by id.
     *
     * @return a read-only collection of the vehicles
     */
    public Collection<Vehicle> vehicles() {
        return vehicles.values();
    }

    /**
     * Looks up a vehicle by id.
     *
     * @param id the vehicle letter
     * @return the vehicle, or empty if there is none with that id
     */
    public Optional<Vehicle> vehicle(char id) {
        return Optional.ofNullable(vehicles.get(Character.toUpperCase(id)));
    }

    /**
     * Finds the vehicle covering a cell.
     *
     * @param position the cell
     * @return the vehicle on that cell, or empty if the cell is free
     */
    public Optional<Vehicle> vehicleAt(Position position) {
        return vehicles.values().stream().filter(v -> v.occupies(position)).findFirst();
    }

    /**
     * Checks whether a cell lies on the board.
     *
     * @param position the cell
     * @return true if the cell is inside the grid
     */
    public boolean isInside(Position position) {
        return position.row() >= 0 && position.row() < rows && position.col() >= 0 && position.col() < cols;
    }

    /**
     * Checks whether a cell is on the board and not covered by a vehicle.
     *
     * @param position the cell
     * @return true if a vehicle could move into the cell
     */
    public boolean isFree(Position position) {
        return isInside(position) && vehicleAt(position).isEmpty();
    }

    /**
     * Returns a copy of this board with one more vehicle (board editor).
     *
     * @param vehicle the vehicle to place
     * @return the new board
     * @throws IllegalArgumentException if the id is taken, or the vehicle leaves the board or overlaps another
     */
    public Board withVehicle(Vehicle vehicle) {
        if (vehicles.containsKey(vehicle.id())) {
            throw new IllegalArgumentException("There is already a vehicle " + vehicle.id());
        }
        for (Position cell : vehicle.cells()) {
            if (!isInside(cell)) {
                throw new IllegalArgumentException("Vehicle " + vehicle.id() + " does not fit on the board");
            }
            if (!isFree(cell)) {
                throw new IllegalArgumentException("Vehicle " + vehicle.id() + " overlaps another vehicle at "
                        + cell.label());
            }
        }
        Map<Character, Vehicle> copy = new TreeMap<>(vehicles);
        copy.put(vehicle.id(), vehicle);
        return new Board(rows, cols, copy, winner);
    }

    /**
     * Returns a copy of this board without a vehicle (board editor).
     *
     * @param id the vehicle letter
     * @return the new board
     * @throws IllegalArgumentException if there is no such vehicle
     */
    public Board withoutVehicle(char id) {
        char key = Character.toUpperCase(id);
        if (!vehicles.containsKey(key)) {
            throw new IllegalArgumentException("There is no vehicle " + key);
        }
        Map<Character, Vehicle> copy = new TreeMap<>(vehicles);
        copy.remove(key);
        return new Board(rows, cols, copy, winner);
    }

    /**
     * Tells whether both hero cars are on the board, which a game needs.
     *
     * @return true if vehicles A and B are both present
     */
    public boolean hasBothHeroes() {
        return vehicles.containsKey(Side.HUMAN.heroId()) && vehicles.containsKey(Side.COMPUTER.heroId());
    }

    /**
     * Checks a move against the rules. A vehicle slides along its axis over free cells only.
     * It may leave the board only if it is the mover's own hero car, heading to its exit,
     * and the move ends exactly one cell past the edge.
     *
     * @param move  the move to check
     * @param mover the side making the move
     * @return true if the move is allowed
     */
    public boolean isLegal(Move move, Side mover) {
        Optional<Vehicle> found = vehicle(move.vehicleId());
        if (found.isEmpty() || winner != null) {
            return false;
        }
        Vehicle vehicle = found.get();
        int direction = Integer.signum(move.delta());
        int steps = Math.abs(move.delta());
        Position front = vehicle.front(direction);
        for (int step = 1; step <= steps; step++) {
            Position next = front.shift(vehicle.orientation(), direction * step);
            if (!isInside(next)) {
                return step == steps && isExit(vehicle, direction, mover);
            }
            if (!isFree(next)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Tells whether sliding a vehicle off the board in a direction is a winning exit.
     *
     * @param vehicle   the vehicle reaching the edge
     * @param direction +1 or -1
     * @param mover     the side making the move
     * @return true if it is the mover's own hero going through its exit
     */
    private boolean isExit(Vehicle vehicle, int direction, Side mover) {
        return vehicle.id() == mover.heroId() && direction == mover.exitDirection();
    }

    /**
     * Applies a move and returns the resulting board. If the move takes a hero
     * through its exit, the hero leaves the board and its side becomes the winner.
     *
     * @param move  the move to make
     * @param mover the side making the move
     * @return the board after the move
     * @throws IllegalMoveException if the move is not legal
     */
    public Board apply(Move move, Side mover) {
        if (!isLegal(move, mover)) {
            throw new IllegalMoveException("Illegal move " + move);
        }
        Vehicle moved = vehicle(move.vehicleId()).orElseThrow().shifted(move.delta());
        Map<Character, Vehicle> copy = new TreeMap<>(vehicles);
        boolean leftBoard = moved.cells().stream().anyMatch(cell -> !isInside(cell));
        if (leftBoard) {
            copy.remove(moved.id());
            return new Board(rows, cols, copy, mover);
        }
        copy.put(moved.id(), moved);
        return new Board(rows, cols, copy, null);
    }

    /**
     * Generates every legal move for a side: the state space reachable in one turn.
     * Any vehicle may be moved, including the opponent's hero.
     *
     * @param mover the side to move
     * @return all legal moves, ordered by vehicle id, then left/up before right/down
     */
    public List<Move> possibleMoves(Side mover) {
        List<Move> moves = new ArrayList<>();
        if (winner != null) {
            return moves;
        }
        for (Vehicle vehicle : vehicles.values()) {
            for (int direction : new int[] {-1, 1}) {
                for (int step = 1; ; step++) {
                    Move move = new Move(vehicle.id(), direction * step);
                    if (!isLegal(move, mover)) {
                        break;
                    }
                    moves.add(move);
                }
            }
        }
        return moves;
    }

    /**
     * Returns the side that has won.
     *
     * @return the winner, or empty while the game is still running
     */
    public Optional<Side> winner() {
        return Optional.ofNullable(winner);
    }

    /**
     * Compares boards by size, vehicles and winner.
     *
     * @param other the object to compare with
     * @return true if both boards are in the same state
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Board board)) {
            return false;
        }
        return rows == board.rows && cols == board.cols
                && vehicles.equals(board.vehicles) && winner == board.winner;
    }

    /**
     * Computes a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return java.util.Objects.hash(rows, cols, vehicles, winner);
    }

    /**
     * Describes the board briefly, for logs.
     *
     * @return for example "Board 6x12 with 8 vehicles"
     */
    @Override
    public String toString() {
        return "Board " + rows + "x" + cols + " with " + vehicles.size() + " vehicles";
    }
}
