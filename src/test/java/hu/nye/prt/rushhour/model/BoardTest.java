package hu.nye.prt.rushhour.model;

import hu.nye.prt.rushhour.io.BoardFormat;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardTest {

    private static Board board(String... rows) {
        return BoardFormat.parse(String.join("\n", rows));
    }

    @Test
    void vehicleSlidesAlongItsAxisOverFreeCells() {
        Board board = board("AA..", "....");
        assertTrue(board.isLegal(new Move('A', 1), Side.HUMAN));
        assertTrue(board.isLegal(new Move('A', 2), Side.HUMAN));
    }

    @Test
    void verticalVehicleMovesUpAndDown() {
        Board board = board("C...", "C...", "....");
        assertTrue(board.isLegal(new Move('C', 1), Side.HUMAN));
        assertFalse(board.isLegal(new Move('C', -1), Side.HUMAN));
    }

    @Test
    void vehicleCannotJumpOverAnotherVehicle() {
        Board board = board("AAC.", "..C.");
        assertFalse(board.isLegal(new Move('A', 1), Side.HUMAN));
        assertFalse(board.isLegal(new Move('A', 2), Side.HUMAN));
    }

    @Test
    void longSlidesAreAllowedWhenThePathIsClear() {
        Board board = board("AA....", "......");
        assertTrue(board.isLegal(new Move('A', 4), Side.HUMAN));
        Board moved = board.apply(new Move('A', 4), Side.HUMAN);
        assertEquals(new Position(0, 4), moved.vehicle('A').orElseThrow().start());
    }

    @Test
    void obstacleCannotLeaveTheBoard() {
        Board board = board("..CC", "....");
        assertFalse(board.isLegal(new Move('C', 1), Side.HUMAN));
        assertFalse(board.isLegal(new Move('C', 1), Side.COMPUTER));
    }

    @Test
    void humanHeroExitsOnTheRightAndWins() {
        Board board = board("AA....", "......");
        assertTrue(board.isLegal(new Move('A', 5), Side.HUMAN));
        assertFalse(board.isLegal(new Move('A', 6), Side.HUMAN));
        Board after = board.apply(new Move('A', 5), Side.HUMAN);
        assertEquals(Optional.of(Side.HUMAN), after.winner());
        assertTrue(after.vehicle('A').isEmpty());
    }

    @Test
    void computerHeroExitsOnTheLeftOnlyForTheComputer() {
        Board board = board("BB..", "....");
        assertTrue(board.isLegal(new Move('B', -1), Side.COMPUTER));
        assertFalse(board.isLegal(new Move('B', -1), Side.HUMAN));
        assertEquals(Optional.of(Side.COMPUTER), board.apply(new Move('B', -1), Side.COMPUTER).winner());
    }

    @Test
    void heroCannotExitThroughTheWrongEdge() {
        Board board = board("..AA", "BB..");
        assertFalse(board.isLegal(new Move('A', 1), Side.COMPUTER));
        assertFalse(board.isLegal(new Move('B', -1), Side.HUMAN));
        assertFalse(board("AA..", "....").isLegal(new Move('A', -1), Side.HUMAN));
    }

    @Test
    void verticalHeroesExitDownAndUp() {
        Board board = board("B.", "B.", ".A", ".A");
        assertTrue(board.isLegal(new Move('A', 1), Side.HUMAN));
        assertTrue(board.isLegal(new Move('B', -1), Side.COMPUTER));
    }

    @Test
    void unknownVehicleIsIllegal() {
        assertFalse(board("AA..", "....").isLegal(new Move('Z', 1), Side.HUMAN));
    }

    @Test
    void applyRejectsIllegalMovesAndKeepsTheBoardUnchanged() {
        Board board = board("AAC.", "..C.", "....");
        assertThrows(IllegalMoveException.class, () -> board.apply(new Move('A', 1), Side.HUMAN));
        Board moved = board.apply(new Move('C', 1), Side.HUMAN);
        assertNotEquals(board, moved);
        assertEquals(new Position(0, 2), board.vehicle('C').orElseThrow().start());
    }

    @Test
    void possibleMovesListsEveryLegalMove() {
        Board board = board("AA..", ".C..", ".C..");
        assertEquals(List.of(new Move('A', 1), new Move('A', 2), new Move('A', 3)),
                board.possibleMoves(Side.HUMAN));
    }

    @Test
    void possibleMovesIncludeTheOpponentsHeroButNotItsExit() {
        Board board = board("BB..", "....");
        assertEquals(List.of(new Move('B', 1), new Move('B', 2)), board.possibleMoves(Side.HUMAN));
        assertEquals(List.of(new Move('B', -1), new Move('B', 1), new Move('B', 2)),
                board.possibleMoves(Side.COMPUTER));
    }

    @Test
    void everyGeneratedMoveIsLegal() {
        Board board = board(
                "....CC......",
                "..D.....F...",
                "AAD.....F...",
                "...GGG..F.BB",
                "......H.....",
                "......H.....");
        for (Side side : Side.values()) {
            List<Move> moves = board.possibleMoves(side);
            assertFalse(moves.isEmpty());
            for (Move move : moves) {
                assertTrue(board.isLegal(move, side));
            }
        }
    }

    @Test
    void finishedBoardHasNoMoves() {
        Board won = board("AA..", "BB..").apply(new Move('A', 3), Side.HUMAN);
        assertTrue(won.possibleMoves(Side.COMPUTER).isEmpty());
        assertFalse(won.isLegal(new Move('B', 1), Side.COMPUTER));
    }

    @Test
    void editorAddsAndRemovesVehicles() {
        Board board = new Board(6, 12)
                .withVehicle(new Vehicle('A', Position.parse("a3"), 2, Orientation.HORIZONTAL))
                .withVehicle(new Vehicle('B', Position.parse("k4"), 2, Orientation.HORIZONTAL));
        assertTrue(board.hasBothHeroes());
        Board without = board.withoutVehicle('b');
        assertFalse(without.hasBothHeroes());
        assertEquals(2, board.vehicles().size());
    }

    @Test
    void editorRejectsOverlapsOutsideCellsAndDuplicates() {
        Board board = board("AA..", "....");
        assertThrows(IllegalArgumentException.class,
                () -> board.withVehicle(new Vehicle('C', new Position(0, 1), 2, Orientation.VERTICAL)));
        assertThrows(IllegalArgumentException.class,
                () -> board.withVehicle(new Vehicle('C', new Position(0, 3), 2, Orientation.HORIZONTAL)));
        assertThrows(IllegalArgumentException.class,
                () -> board.withVehicle(new Vehicle('A', new Position(1, 0), 2, Orientation.HORIZONTAL)));
        assertThrows(IllegalArgumentException.class, () -> board.withoutVehicle('Q'));
    }

    @Test
    void boardSizeIsValidated() {
        assertThrows(IllegalArgumentException.class, () -> new Board(1, 12));
        assertThrows(IllegalArgumentException.class, () -> new Board(6, 27));
    }

    @Test
    void cellQueriesKnowTheEdgesAndVehicles() {
        Board board = board("AA..", "....");
        assertTrue(board.isInside(new Position(1, 3)));
        assertFalse(board.isInside(new Position(2, 0)));
        assertFalse(board.isFree(new Position(0, 1)));
        assertEquals('A', board.vehicleAt(new Position(0, 1)).orElseThrow().id());
    }

    @Test
    void equalBoardsHaveEqualHashCodes() {
        Board first = board("AA..", "....");
        Board second = board("AA..", "....");
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals("Board 2x4 with 1 vehicles", first.toString());
    }
}
