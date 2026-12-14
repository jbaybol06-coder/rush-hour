package hu.nye.prt.rushhour.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VehicleAndMoveTest {

    private final Vehicle horizontal = new Vehicle('C', new Position(1, 2), 3, Orientation.HORIZONTAL);
    private final Vehicle vertical = new Vehicle('D', new Position(0, 0), 2, Orientation.VERTICAL);

    @Test
    void cellsRunAlongTheOrientation() {
        assertEquals(List.of(new Position(1, 2), new Position(1, 3), new Position(1, 4)), horizontal.cells());
        assertEquals(List.of(new Position(0, 0), new Position(1, 0)), vertical.cells());
    }

    @Test
    void frontIsTheEndFacingTheDirection() {
        assertEquals(new Position(1, 4), horizontal.front(1));
        assertEquals(new Position(1, 2), horizontal.front(-1));
        assertEquals(new Position(1, 0), vertical.front(1));
    }

    @Test
    void shiftedReturnsAMovedCopyAndKeepsTheOriginal() {
        Vehicle moved = horizontal.shifted(-2);
        assertEquals(new Position(1, 0), moved.start());
        assertEquals(new Position(1, 2), horizontal.start());
        assertTrue(moved.occupies(new Position(1, 1)));
        assertFalse(moved.occupies(new Position(1, 3)));
    }

    @Test
    void vehicleRejectsBadLengthAndId() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('C', new Position(0, 0), 1, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('C', new Position(0, 0), 4, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('1', new Position(0, 0), 2, Orientation.HORIZONTAL));
    }

    @Test
    void onlyAandBAreHeroes() {
        assertTrue(new Vehicle('A', new Position(0, 0), 2, Orientation.HORIZONTAL).isHero());
        assertTrue(new Vehicle('B', new Position(0, 0), 2, Orientation.HORIZONTAL).isHero());
        assertFalse(horizontal.isHero());
    }

    @Test
    void sidesKnowTheirHeroExitAndOpponent() {
        assertEquals('A', Side.HUMAN.heroId());
        assertEquals(1, Side.HUMAN.exitDirection());
        assertEquals(-1, Side.COMPUTER.exitDirection());
        assertEquals(Side.COMPUTER, Side.HUMAN.other());
        assertEquals(Optional.of(Side.COMPUTER), Side.ofHero('B'));
        assertEquals(Optional.empty(), Side.ofHero('C'));
    }

    @Test
    void moveParsesTypedText() {
        assertEquals(new Move('A', 2), Move.parse("A +2"));
        assertEquals(new Move('C', -1), Move.parse("c -1"));
        assertEquals(new Move('D', 3), Move.parse("D3"));
    }

    @Test
    void moveRejectsZeroAndBadText() {
        assertThrows(IllegalArgumentException.class, () -> new Move('A', 0));
        assertThrows(IllegalArgumentException.class, () -> Move.parse("go left"));
        assertThrows(IllegalArgumentException.class, () -> Move.parse(null));
    }

    @Test
    void moveToStringMatchesTheInputFormat() {
        assertEquals("A+2", new Move('A', 2).toString());
        assertEquals("C-1", new Move('c', -1).toString());
    }
}
