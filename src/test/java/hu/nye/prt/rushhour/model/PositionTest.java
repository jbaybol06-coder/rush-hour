package hu.nye.prt.rushhour.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PositionTest {

    @Test
    void parseReadsColumnLetterAndOneBasedRow() {
        assertEquals(new Position(2, 1), Position.parse("b3"));
        assertEquals(new Position(9, 2), Position.parse(" C10 "));
    }

    @Test
    void labelIsTheInverseOfParse() {
        assertEquals("b3", new Position(2, 1).label());
        assertEquals("l6", Position.parse("l6").label());
    }

    @Test
    void shiftMovesAlongTheGivenAxis() {
        Position start = new Position(2, 2);
        assertEquals(new Position(2, 5), start.shift(Orientation.HORIZONTAL, 3));
        assertEquals(new Position(1, 2), start.shift(Orientation.VERTICAL, -1));
    }

    @Test
    void parseRejectsMalformedLabels() {
        assertThrows(IllegalArgumentException.class, () -> Position.parse("3b"));
        assertThrows(IllegalArgumentException.class, () -> Position.parse("a0"));
        assertThrows(IllegalArgumentException.class, () -> Position.parse(null));
    }

    @Test
    void orientationIsReadFromItsCode() {
        assertEquals(Orientation.HORIZONTAL, Orientation.fromCode("h"));
        assertEquals(Orientation.VERTICAL, Orientation.fromCode("V"));
        assertThrows(IllegalArgumentException.class, () -> Orientation.fromCode("X"));
    }
}
