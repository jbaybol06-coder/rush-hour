package hu.nye.prt.rushhour.command;

import java.util.List;

/**
 * Ends the program.
 */
public class ExitCommand implements Command {

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "exit";
    }

    /** {@inheritDoc} */
    @Override
    public String usage() {
        return "exit";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "quit the program";
    }

    /**
     * Stops the menu loop.
     *
     * @param args  ignored
     * @param state the shared application state
     */
    @Override
    public void execute(List<String> args, AppState state) {
        state.print("Bye, " + state.playerName() + "!");
        state.stop();
    }
}
