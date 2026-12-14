package hu.nye.prt.rushhour.command;

import hu.nye.prt.rushhour.io.BoardFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Loads a level from a .txt file.
 */
public class LoadCommand implements Command {

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "load";
    }

    /** {@inheritDoc} */
    @Override
    public String usage() {
        return "load <file>";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "load a level file, e.g. load levels/level1.txt";
    }

    /**
     * Reads the file into the current board.
     *
     * @param args  the file path
     * @param state the shared application state
     * @throws IllegalArgumentException if the file cannot be read or is not a valid board
     */
    @Override
    public void execute(List<String> args, AppState state) {
        requireArgs(args, 1);
        try {
            state.setBoard(BoardFactory.fromFile(Path.of(args.get(0))));
            state.print("Level loaded. Type 'show' to see it.");
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot read file " + args.get(0));
        }
    }
}
