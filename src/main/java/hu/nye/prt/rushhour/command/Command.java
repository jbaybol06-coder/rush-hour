package hu.nye.prt.rushhour.command;

import java.util.List;

/**
 * One menu command (Command pattern). Each command is its own class, so a new command
 * is added by writing a new class and registering it in {@link Menu}, without touching the others.
 */
public interface Command {

    /**
     * Returns the word the user types.
     *
     * @return the command name, lower case
     */
    String name();

    /**
     * Returns how to call the command.
     *
     * @return the usage line, for example "save &lt;name&gt;"
     */
    String usage();

    /**
     * Returns what the command does.
     *
     * @return a one-line description
     */
    String description();

    /**
     * Runs the command.
     *
     * @param args  the words typed after the command name
     * @param state the shared application state
     * @throws IllegalArgumentException if the arguments are wrong
     */
    void execute(List<String> args, AppState state);

    /**
     * Checks the number of arguments.
     *
     * @param args     the arguments given
     * @param expected the number required
     * @throws IllegalArgumentException with the usage line if the count differs
     */
    default void requireArgs(List<String> args, int expected) {
        if (args.size() != expected) {
            throw new IllegalArgumentException("Usage: " + usage());
        }
    }
}
