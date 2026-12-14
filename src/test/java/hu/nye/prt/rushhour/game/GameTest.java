package hu.nye.prt.rushhour.game;

import hu.nye.prt.rushhour.io.BoardFormat;
import hu.nye.prt.rushhour.model.Board;
import hu.nye.prt.rushhour.model.Move;
import hu.nye.prt.rushhour.model.Side;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    private final List<String> shown = new ArrayList<>();

    /** A player that plays a fixed list of moves, then quits. */
    private static Player scripted(Move... moves) {
        Iterator<Move> iterator = List.of(moves).iterator();
        return (board, side) -> iterator.hasNext() ? Optional.of(iterator.next()) : Optional.empty();
    }

    @Test
    void humanWinsByDrivingAOutOnTheRight() {
        Board board = BoardFormat.parse("..AA\nBB..");
        Game game = new Game(board, scripted(new Move('A', 1)), scripted(), shown::add);
        assertEquals(Optional.of(Side.HUMAN), game.play());
        assertEquals(1, game.turns());
        assertTrue(shown.contains("You won in 1 turns!"));
    }

    @Test
    void computerWinsByDrivingBOutOnTheLeft() {
        Board board = BoardFormat.parse("AA..\n.BB.");
        Game game = new Game(board, scripted(new Move('A', 1)), scripted(new Move('B', -2)), shown::add);
        assertEquals(Optional.of(Side.COMPUTER), game.play());
        assertEquals(2, game.turns());
        assertTrue(game.board().vehicle('B').isEmpty());
    }

    @Test
    void humanMovesFirst() {
        Board board = BoardFormat.parse("AA..\n.BB.");
        List<Side> order = new ArrayList<>();
        Player recorder = (b, side) -> {
            order.add(side);
            return Optional.empty();
        };
        new Game(board, recorder, recorder, shown::add).play();
        assertEquals(List.of(Side.HUMAN), order);
    }

    @Test
    void illegalMoveFromAPlayerIsRejectedAndAskedAgain() {
        Board board = BoardFormat.parse("..AA\nBB..");
        Game game = new Game(board, scripted(new Move('A', 5), new Move('A', 1)), scripted(), shown::add);
        assertEquals(Optional.of(Side.HUMAN), game.play());
        assertTrue(shown.contains("Illegal move A+5, try again."));
    }

    @Test
    void quittingEndsTheGameWithoutWinner() {
        Game game = new Game(BoardFormat.parse("AA..\n.BB."), scripted(), scripted(), shown::add);
        assertEquals(Optional.empty(), game.play());
        assertEquals(0, game.turns());
    }

    @Test
    void gameIsADrawWhenNobodyCanMove() {
        Game game = new Game(BoardFormat.parse("AACC\nDDBB"), scripted(), scripted(), shown::add);
        assertEquals(Optional.empty(), game.play());
        assertTrue(shown.contains("You cannot move. The game ends in a draw."));
    }

    @Test
    void turnLimitStopsAnEndlessGame() {
        Player shuttle = (board, side) -> {
            char id = side.heroId();
            boolean atStart = board.vehicle(id).orElseThrow().start().col() == (side == Side.HUMAN ? 0 : 2);
            return Optional.of(new Move(id, atStart ? side.exitDirection() : -side.exitDirection()));
        };
        Game game = new Game(BoardFormat.parse("AA..\n..BB"), shuttle, shuttle, shown::add, 10);
        assertEquals(Optional.empty(), game.play());
        assertEquals(10, game.turns());
    }

    @Test
    void boardWithoutBothHeroesCannotBePlayed() {
        assertThrows(IllegalArgumentException.class,
                () -> new Game(BoardFormat.parse("AA..\n...."), scripted(), scripted(), shown::add));
        Board finished = BoardFormat.parse("..AA\nBB..").apply(new Move('A', 1), Side.HUMAN);
        assertThrows(IllegalArgumentException.class,
                () -> new Game(finished, scripted(), scripted(), shown::add));
    }

    @Test
    void randomComputerGameFinishesWithinTheTurnLimit() {
        Player randomHuman = new RandomComputerPlayer(new java.util.Random(1));
        Player computer = new RandomComputerPlayer(new java.util.Random(2));
        Game game = new Game(hu.nye.prt.rushhour.io.BoardFactory.defaultBoard(), randomHuman, computer,
                shown::add, 5000);
        game.play();
        assertTrue(game.turns() > 0);
    }
}
