package hu.nye.prt.rushhour.game;

import hu.nye.prt.rushhour.model.Board;
import hu.nye.prt.rushhour.model.Move;
import hu.nye.prt.rushhour.model.Side;

import java.util.Optional;

/**
 * Someone who chooses moves (Strategy pattern). The game calls every player the same way,
 * whether it is a person at the keyboard or the computer.
 */
public interface Player {

    /**
     * Chooses the next move.
     *
     * @param board the current board
     * @param side  the side this player plays
     * @return a legal move, or empty if the player stops the game
     */
    Optional<Move> chooseMove(Board board, Side side);
}
