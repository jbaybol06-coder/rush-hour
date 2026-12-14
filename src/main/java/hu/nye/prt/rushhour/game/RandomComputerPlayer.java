package hu.nye.prt.rushhour.game;

import hu.nye.prt.rushhour.model.Board;
import hu.nye.prt.rushhour.model.Move;
import hu.nye.prt.rushhour.model.Side;

import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * The machine opponent: it generates every board state reachable in one turn
 * (all legal moves) and picks one at random with uniform probability.
 */
public class RandomComputerPlayer implements Player {

    private final Random random;

    /**
     * Creates the computer player.
     *
     * @param random the random source; pass a seeded Random in tests to get repeatable moves
     */
    public RandomComputerPlayer(Random random) {
        this.random = random;
    }

    /**
     * Picks a uniformly random legal move.
     *
     * @param board the current board
     * @param side  the side this player plays
     * @return a random legal move, or empty if no move is possible
     */
    @Override
    public Optional<Move> chooseMove(Board board, Side side) {
        List<Move> moves = board.possibleMoves(side);
        if (moves.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(moves.get(random.nextInt(moves.size())));
    }
}
