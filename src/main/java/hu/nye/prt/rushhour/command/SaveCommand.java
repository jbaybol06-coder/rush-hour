package hu.nye.prt.rushhour.command;

import java.util.List;

/**
 * Saves the current board to the database.
 */
public class SaveCommand implements Command {

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "save";
    }

    /** {@inheritDoc} */
    @Override
    public String usage() {
        return "save <name>";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "save the board to the database";
    }

    /**
     * Stores the board under the given name.
     *
     * @param args  the board name
     * @param state the shared application state
     */
    @Override
    public void execute(List<String> args, AppState state) {
        requireArgs(args, 1);
        state.boardDao().save(args.get(0), state.board());
        state.print("Board saved as '" + args.get(0) + "'.");
    }
}
