package hu.nye.prt.rushhour.command;

import hu.nye.prt.rushhour.io.BoardFactory;
import hu.nye.prt.rushhour.model.Board;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuTest {

    private final Deque<String> typed = new ArrayDeque<>();
    private final List<String> shown = new ArrayList<>();
    private final InMemoryBoardDao dao = new InMemoryBoardDao();
    private AppState state;
    private Menu menu;

    @BeforeEach
    void setUp() {
        typed.clear();
        shown.clear();
        state = new AppState(new Board(6, 12), "Tester", dao, typed::poll, shown::add, new Random(3));
        menu = Menu.standard();
    }

    private String lastShown() {
        return shown.get(shown.size() - 1);
    }

    @Test
    void addAndRemoveEditTheBoard() {
        menu.handle("add C b3 2 V", state);
        assertTrue(state.board().vehicle('C').isPresent());
        menu.handle("remove c", state);
        assertTrue(state.board().vehicle('C').isEmpty());
    }

    @Test
    void wrongInputShowsAnErrorInsteadOfCrashing() {
        menu.handle("add C", state);
        assertEquals("Error: Usage: add <id> <cell> <length> <H|V>", lastShown());
        menu.handle("add C b3 x H", state);
        assertEquals("Error: Length must be a number", lastShown());
        menu.handle("add CC b3 2 H", state);
        assertEquals("Error: The vehicle id must be one letter", lastShown());
        menu.handle("add C l1 2 H", state);
        assertTrue(lastShown().contains("does not fit"));
        menu.handle("remove Z", state);
        assertEquals("Error: There is no vehicle Z", lastShown());
        menu.handle("remove ZZ", state);
        assertEquals("Error: The vehicle id must be one letter", lastShown());
        menu.handle("fly", state);
        assertEquals("Unknown command 'fly'. Type 'help'.", lastShown());
        menu.handle("   ", state);
        assertEquals("Unknown command 'fly'. Type 'help'.", lastShown());
    }

    @Test
    void newCreatesDefaultOrEmptyBoards() {
        menu.handle("new", state);
        assertEquals(BoardFactory.defaultBoard(), state.board());
        menu.handle("new 4 5", state);
        assertEquals(4, state.board().rows());
        assertEquals(5, state.board().cols());
        menu.handle("new 4 x", state);
        assertEquals("Error: Usage: new [rows cols]", lastShown());
        menu.handle("new 4", state);
        assertEquals("Error: Usage: new [rows cols]", lastShown());
    }

    @Test
    void saveListAndOpenUseTheDatabase() {
        menu.handle("add C a1 3 H", state);
        menu.handle("save mine", state);
        menu.handle("list", state);
        assertEquals("Saved boards: mine", lastShown());
        menu.handle("new", state);
        menu.handle("open mine", state);
        assertTrue(state.board().vehicle('C').isPresent());
        menu.handle("open other", state);
        assertEquals("Error: No saved board named 'other'", lastShown());
    }

    @Test
    void listSaysWhenNothingIsSaved() {
        menu.handle("list", state);
        assertEquals("No saved boards yet.", lastShown());
    }

    @Test
    void loadReadsALevelFile() throws IOException {
        Path file = Files.createTempFile("level", ".txt");
        Files.writeString(file, "AA..\n.BB.");
        menu.handle("load " + file, state);
        assertTrue(state.board().hasBothHeroes());
        menu.handle("load no-such-file.txt", state);
        assertEquals("Error: Cannot read file no-such-file.txt", lastShown());
        Files.delete(file);
    }

    @Test
    void showAndHelpPrintText() {
        menu.handle("show", state);
        assertTrue(lastShown().startsWith("    a b c"));
        int before = shown.size();
        menu.handle("help", state);
        assertEquals(menu.commands().size(), shown.size() - before);
    }

    @Test
    void playRunsAGameAndReturnsToTheMenu() {
        menu.handle("play", state);
        assertTrue(lastShown().startsWith("Error: The board needs hero car A"));
        menu.handle("new", state);
        typed.add("quit");
        menu.handle("play", state);
        assertEquals("Back in the menu.", lastShown());
    }

    @Test
    void playReportsTheWinner() {
        menu.handle("new 2 4", state);
        menu.handle("add A c1 2 H", state);
        menu.handle("add B a2 2 H", state);
        typed.add("A +1");
        menu.handle("play", state);
        assertTrue(shown.contains("Congratulations, Tester!"));
    }

    @Test
    void runStopsOnExitOrEndOfInput() {
        typed.add("show");
        typed.add("exit");
        menu.run(state);
        assertFalse(state.isRunning());
        assertEquals("Bye, Tester!", lastShown());

        setUp();
        menu.run(state);
        assertFalse(state.isRunning());
    }
}
