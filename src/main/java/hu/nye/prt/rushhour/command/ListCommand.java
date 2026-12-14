package hu.nye.prt.rushhour.command;

import java.util.List;

/**
 * Lists the boards saved in the database.
 */
public class ListCommand implements Command {

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "list";
    }

    /** {@inheritDoc} */
    @Override
    public String usage() {
        return "list";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "list saved boards";
    }

    /**
     * Prints the saved board names.
     *
     * @param args  ignored
     * @param state the shared application state
     */
    @Override
    public void execute(List<String> args, AppState state) {
        List<String> names = state.boardDao().names();
        state.print(names.isEmpty() ? "No saved boards yet." : "Saved boards: " + String.join(", ", names));
    }
}
