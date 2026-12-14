package hu.nye.prt.rushhour.command;

import hu.nye.prt.rushhour.io.BoardFactory;

import java.util.List;

/**
 * Starts a new board: the default level, or an empty board of a chosen size.
 */
public class NewCommand implements Command {

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "new";
    }

    /** {@inheritDoc} */
    @Override
    public String usage() {
        return "new [rows cols]";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "default level, or an empty board, e.g. new 6 12";
    }

    /**
     * Replaces the current board.
     *
     * @param args  none for the default level, or the number of rows and columns
     * @param state the shared application state
     * @throws IllegalArgumentException if the arguments are not two valid sizes
     */
    @Override
    public void execute(List<String> args, AppState state) {
        if (args.isEmpty()) {
            state.setBoard(BoardFactory.defaultBoard());
        } else {
            requireArgs(args, 2);
            try {
                state.setBoard(BoardFactory.emptyBoard(Integer.parseInt(args.get(0)), Integer.parseInt(args.get(1))));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Usage: " + usage());
            }
        }
        state.print("New board ready. Type 'show' to see it.");
    }
}
