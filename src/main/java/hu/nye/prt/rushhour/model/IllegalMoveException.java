package hu.nye.prt.rushhour.model;

/**
 * Thrown when a move breaks the rules: the path is blocked, it leaves the board
 * outside an exit, or the vehicle does not exist.
 */
public class IllegalMoveException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message what was wrong with the move
     */
    public IllegalMoveException(String message) {
        super(message);
    }
}
