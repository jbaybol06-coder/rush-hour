package hu.nye.prt.rushhour.command;

import hu.nye.prt.rushhour.io.BoardPrinter;

import java.util.List;

/**
 * Prints the board being edited.
 */
public class ShowCommand implements Command {

    private final BoardPrinter printer = new BoardPrinter();

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "show";
    }

    /** {@inheritDoc} */
    @Override
    public String usage() {
        return "show";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "print the current board";
    }

    /**
     * Prints the board.
     *
     * @param args  ignored
     * @param state the shared application state
     */
    @Override
    public void execute(List<String> args, AppState state) {
        state.print(printer.print(state.board()));
    }
}
