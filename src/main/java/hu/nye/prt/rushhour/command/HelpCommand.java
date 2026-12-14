package hu.nye.prt.rushhour.command;

import java.util.Collection;
import java.util.List;

/**
 * Lists all commands with their usage.
 */
public class HelpCommand implements Command {

    private final Collection<Command> commands;

    /**
     * Creates the help command.
     *
     * @param commands a live view of the registered commands
     */
    public HelpCommand(Collection<Command> commands) {
        this.commands = commands;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "help";
    }

    /** {@inheritDoc} */
    @Override
    public String usage() {
        return "help";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "list the commands";
    }

    /**
     * Prints one line per command.
     *
     * @param args  ignored
     * @param state the shared application state
     */
    @Override
    public void execute(List<String> args, AppState state) {
        for (Command command : commands) {
            state.print(String.format("  %-32s %s", command.usage(), command.description()));
        }
    }
}
