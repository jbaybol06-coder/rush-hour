package hu.nye.prt.rushhour.io;

import hu.nye.prt.rushhour.model.Board;
import hu.nye.prt.rushhour.model.Orientation;
import hu.nye.prt.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardIoTest {

    @Test
    void formatAndParseAreInverse() {
        Board board = BoardFactory.defaultBoard();
        assertEquals(BoardFactory.DEFAULT_LAYOUT, BoardFormat.format(board));
        assertEquals(board, BoardFormat.parse(BoardFormat.format(board)));
    }

    @Test
    void parseFindsOrientationAndLength() {
        Board board = BoardFormat.parse("# comment\n\nAAA.\n...C\n...C\n");
        Vehicle a = board.vehicle('A').orElseThrow();
        Vehicle c = board.vehicle('C').orElseThrow();
        assertEquals(3, a.length());
        assertEquals(Orientation.HORIZONTAL, a.orientation());
        assertEquals(Orientation.VERTICAL, c.orientation());
        assertEquals(3, board.rows());
        assertEquals(4, board.cols());
    }

    @Test
    void parseRejectsBadBoards() {
        assertThrows(IllegalArgumentException.class, () -> BoardFormat.parse(""));
        assertThrows(IllegalArgumentException.class, () -> BoardFormat.parse("AA..\n..."));
        assertThrows(IllegalArgumentException.class, () -> BoardFormat.parse("A...\n...."));
        assertThrows(IllegalArgumentException.class, () -> BoardFormat.parse("CC\nC."));
        assertThrows(IllegalArgumentException.class, () -> BoardFormat.parse("C.C.\n...."));
        assertThrows(IllegalArgumentException.class, () -> BoardFormat.parse("AA1.\n...."));
    }

    @Test
    void defaultBoardIsReadyToPlay() {
        Board board = BoardFactory.defaultBoard();
        assertEquals(6, board.rows());
        assertEquals(12, board.cols());
        assertTrue(board.hasBothHeroes());
    }

    @Test
    void levelIsReadFromAFile() throws IOException {
        Path file = Files.createTempFile("level", ".txt");
        Files.writeString(file, "AA..\n.BB.\n");
        Board board = BoardFactory.fromFile(file);
        assertTrue(board.hasBothHeroes());
        assertEquals(board, BoardFactory.fromFileOrDefault(file));
        Files.delete(file);
    }

    @Test
    void missingOrInvalidFileFallsBackToTheDefaultBoard() throws IOException {
        Board defaults = BoardFactory.defaultBoard();
        assertEquals(defaults, BoardFactory.fromFileOrDefault(null));
        assertEquals(defaults, BoardFactory.fromFileOrDefault(Path.of("no-such-level.txt")));
        Path bad = Files.createTempFile("bad", ".txt");
        Files.writeString(bad, "not a board!");
        assertEquals(defaults, BoardFactory.fromFileOrDefault(bad));
        Files.delete(bad);
    }

    @Test
    void emptyBoardHasTheRequestedSize() {
        Board board = BoardFactory.emptyBoard(4, 5);
        assertEquals(4, board.rows());
        assertTrue(board.vehicles().isEmpty());
    }

    @Test
    void printerShowsCoordinatesVehiclesAndExits() {
        String text = new BoardPrinter().print(BoardFormat.parse("AA..\n.BB."));
        assertTrue(text.startsWith("    a b c d"));
        assertTrue(text.contains(" 1  A A . .   -> exit of A (you)"));
        assertTrue(text.contains(" 2  . B B .   <- exit of B (computer) on the left"));
        String vertical = new BoardPrinter().print(BoardFormat.parse("A.B\nA.B"));
        assertTrue(vertical.contains("A (you) exits at the bottom"));
        assertTrue(vertical.contains("B (computer) exits at the top"));
    }
}
