package hu.nye.prt.rushhour.game;

import hu.nye.prt.rushhour.model.Board;
import hu.nye.prt.rushhour.model.Move;
import hu.nye.prt.rushhour.model.Side;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A player who types moves on the command line. It asks again until the move is legal.
 */
public class HumanPlayer implements Player {

    private final Supplier<String> input;
    private final Consumer<String> output;

    /**
     * Creates a human player.
     *
     * @param input  gives the next typed line, or null at end of input
     * @param output receives the prompts and messages
     */
    public HumanPlayer(Supplier<String> input, Consumer<String> output) {
        this.input = input;
        this.output = output;
    }

    /**
     * Reads moves until a legal one is typed. "moves" lists the legal moves, "quit" stops the game.
     *
     * @param board the current board
     * @param side  the side this player plays
     * @return the chosen legal move, or empty on "quit" or end of input
     */
    @Override
    public Optional<Move> chooseMove(Board board, Side side) {
        while (true) {
            output.accept("Your move (e.g. A +2 or C -1), 'moves' = list legal moves, 'quit' = back to menu:");
            String line = input.get();
            if (line == null || line.trim().equalsIgnoreCase("quit")) {
                return Optional.empty();
            }
            if (line.trim().equalsIgnoreCase("moves")) {
                output.accept("Legal moves: " + board.possibleMoves(side));
                continue;
            }
            try {
                Move move = Move.parse(line);
                if (board.isLegal(move, side)) {
                    return Optional.of(move);
                }
                output.accept("Move " + move + " is not allowed (blocked, off the board, or no such vehicle).");
            } catch (IllegalArgumentException e) {
                output.accept(e.getMessage());
            }
        }
    }
}
