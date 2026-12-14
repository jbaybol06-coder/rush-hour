package hu.nye.prt.rushhour.persistence;

import hu.nye.prt.rushhour.io.BoardFactory;
import hu.nye.prt.rushhour.io.BoardFormat;
import hu.nye.prt.rushhour.model.Board;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JdbcBoardDaoTest {

    @TempDir
    Path folder;

    private JdbcBoardDao dao;

    @BeforeEach
    void setUp() {
        dao = new JdbcBoardDao("jdbc:sqlite:" + folder.resolve("test.db"));
    }

    @Test
    void savedBoardCanBeLoadedBack() {
        Board board = BoardFactory.defaultBoard();
        dao.save("default", board);
        assertEquals(Optional.of(board), dao.findByName("default"));
    }

    @Test
    void savingUnderTheSameNameReplacesTheBoard() {
        dao.save("level", BoardFactory.defaultBoard());
        Board other = BoardFormat.parse("AA..\n.BB.");
        dao.save("level", other);
        assertEquals(Optional.of(other), dao.findByName("level"));
        assertEquals(List.of("level"), dao.names());
    }

    @Test
    void namesAreSortedAndMissingBoardsAreEmpty() {
        dao.save("zeta", BoardFactory.defaultBoard());
        dao.save("alpha", BoardFactory.defaultBoard());
        assertEquals(List.of("alpha", "zeta"), dao.names());
        assertEquals(Optional.empty(), dao.findByName("missing"));
    }

    @Test
    void nameWithSqlIsStoredAsPlainText() {
        String evil = "x'; DROP TABLE boards; --";
        dao.save(evil, BoardFactory.defaultBoard());
        assertEquals(List.of(evil), dao.names());
    }

    @Test
    void badUrlIsReportedAsPersistenceException() {
        assertThrows(PersistenceException.class, () -> new JdbcBoardDao("jdbc:nosuchdb:x"));
    }
}
