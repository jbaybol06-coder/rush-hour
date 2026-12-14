package hu.nye.prt.rushhour.command;

import hu.nye.prt.rushhour.model.IllegalMoveException;
import hu.nye.prt.rushhour.persistence.PersistenceException;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * The main menu: reads a line, finds the command by its first word and runs it.
 */
public class Menu {

    private static final Logger LOG = Logger.getLogger(Menu.class.getName());

    private final Map<String, Command> commands = new LinkedHashMap<>();

    /**
     * Creates a menu with the given commands plus "help".
     *
     * @param commandList the commands to offer
     */
    public Menu(List<Command> commandList) {
        register(new HelpCommand(commands.values()));
        commandList.forEach(this::register);
    }

    /**
     * Creates the menu with all commands of the game.
     *
     * @return the standard menu
     */
    public static Menu standard() {
        return new Menu(List.of(
                new ShowCommand(),
                new NewCommand(),
                new LoadCommand(),
                new AddCommand(),
                new RemoveCommand(),
                new SaveCommand(),
                new OpenCommand(),
                new ListCommand(),
                new PlayCommand(),
                new ExitCommand()));
    }

    /**
     * Adds a command under its name.
     *
     * @param command the command
     */
    private void register(Command command) {
        commands.put(command.name(), command);
    }

    /**
     * Returns the registered commands.
     *
     * @return the commands in menu order
     */
    public Collection<Command> commands() {
        return commands.values();
    }

    /**
     * Reads and runs commands until "exit" or the end of input.
     *
     * @param state the shared application state
     */
    public void run(AppState state) {
        while (state.isRunning()) {
            state.print("> Command (type 'help'):");
            String line = state.input().get();
            if (line == null) {
                state.stop();
                return;
            }
            handle(line, state);
        }
    }

    /**
     * Runs one typed line. Errors are shown to the user, not thrown.
     *
     * @param line  the typed line
     * @param state the shared application state
     */
    public void handle(String line, AppState state) {
        List<String> words = Arrays.stream(line.trim().split("\\s+")).filter(w -> !w.isEmpty()).toList();
        if (words.isEmpty()) {
            return;
        }
        Command command = commands.get(words.get(0).toLowerCase());
        if (command == null) {
            state.print("Unknown command '" + words.get(0) + "'. Type 'help'.");
            return;
        }
        try {
            command.execute(words.subList(1, words.size()), state);
        } catch (IllegalArgumentException | IllegalMoveException | PersistenceException e) {
            state.print("Error: " + e.getMessage());
            LOG.warning(() -> "Command '" + line + "' failed: " + e.getMessage());
        }
    }
}
