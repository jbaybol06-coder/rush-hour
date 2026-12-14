package hu.nye.prt.rushhour.game;

import hu.nye.prt.rushhour.io.BoardFactory;
import hu.nye.prt.rushhour.io.BoardFormat;
import hu.nye.prt.rushhour.model.Board;
import hu.nye.prt.rushhour.model.Move;
import hu.nye.prt.rushhour.model.Side;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayersTest {

    private static Supplier<String> typed(String... lines) {
        Iterator<String> iterator = List.of(lines).iterator();
        return () -> iterator.hasNext() ? iterator.next() : null;
    }

    @Test
    void computerOnlyChoosesLegalMoves() {
        Board board = BoardFactory.defaultBoard();
        RandomComputerPlayer computer = new RandomComputerPlayer(new Random(42));
        List<Move> legal = board.possibleMoves(Side.COMPUTER);
        for (int i = 0; i < 200; i++) {
            assertTrue(legal.contains(computer.chooseMove(board, Side.COMPUTER).orElseThrow()));
        }
    }

    @Test
    void computerCanPickEveryLegalMove() {
        Board board = BoardFactory.defaultBoard();
        RandomComputerPlayer computer = new RandomComputerPlayer(new Random(7));
        Set<Move> seen = new HashSet<>();
        for (int i = 0; i < 2000; i++) {
            seen.add(computer.chooseMove(board, Side.COMPUTER).orElseThrow());
        }
        assertEquals(new HashSet<>(board.possibleMoves(Side.COMPUTER)), seen);
    }

    @Test
    void computerReturnsEmptyWhenNothingCanMove() {
        Board blocked = BoardFormat.parse("CC\nDD");
        assertEquals(Optional.empty(), new RandomComputerPlayer(new Random()).chooseMove(blocked, Side.COMPUTER));
    }

    @Test
    void humanIsAskedAgainUntilTheMoveIsLegal() {
        List<String> shown = new ArrayList<>();
        Board board = BoardFormat.parse("AA..\n.BB.");
        HumanPlayer human = new HumanPlayer(typed("hello", "B -2", "moves", "A +1"), shown::add);
        assertEquals(Optional.of(new Move('A', 1)), human.chooseMove(board, Side.HUMAN));
        assertTrue(shown.stream().anyMatch(line -> line.startsWith("Bad move")));
        assertTrue(shown.stream().anyMatch(line -> line.contains("not allowed")));
        assertTrue(shown.stream().anyMatch(line -> line.startsWith("Legal moves: [A+1")));
    }

    @Test
    void humanCanQuit() {
        Board board = BoardFormat.parse("AA..\n.BB.");
        assertEquals(Optional.empty(), new HumanPlayer(typed("quit"), s -> { }).chooseMove(board, Side.HUMAN));
        assertEquals(Optional.empty(), new HumanPlayer(typed(), s -> { }).chooseMove(board, Side.HUMAN));
    }
}
