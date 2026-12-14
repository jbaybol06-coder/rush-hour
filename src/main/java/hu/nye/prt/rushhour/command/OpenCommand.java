package hu.nye.prt.rushhour.command;

import java.util.List;

/**
 * Loads a saved board from the database.
 */
public class OpenCommand implements Command {

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "open";
    }

    /** {@inheritDoc} */
    @Override
    public String usage() {
        return "open <name>";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "load a board saved in the database";
    }

    /**
     * Replaces the current board with the saved one.
     *
     * @param args  the board name
     * @param state the shared application state
     * @throws IllegalArgumentException if no board has that name
     */
    @Override
    public void execute(List<String> args, AppState state) {
        requireArgs(args, 1);
        state.setBoard(state.boardDao().findByName(args.get(0))
                .orElseThrow(() -> new IllegalArgumentException("No saved board named '" + args.get(0) + "'")));
        state.print("Board '" + args.get(0) + "' loaded. Type 'show' to see it.");
    }
}
