package hu.nye.prt.rushhour;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Sets up game logging with java.util.logging: every message of the program goes to
 * logs/games.log, and nothing is printed over the game in the console.
 */
public final class LoggingConfig {

    /** Name of the logger that all classes of the program log under. */
    public static final String ROOT_LOGGER = "hu.nye.prt.rushhour";

    /**
     * Utility class, not instantiated.
     */
    private LoggingConfig() {
    }

    /**
     * Sends the program's log to a file in the given folder.
     *
     * @param folder the folder for games.log; created if missing
     */
    public static void configure(Path folder) {
        System.setProperty("java.util.logging.SimpleFormatter.format",
                "%1$tF %1$tT %4$-7s %3$s - %5$s%6$s%n");
        LogManager.getLogManager().reset();
        Logger logger = Logger.getLogger(ROOT_LOGGER);
        logger.setLevel(Level.INFO);
        logger.setUseParentHandlers(false);
        try {
            Files.createDirectories(folder);
            FileHandler file = new FileHandler(folder.resolve("games.log").toString(), true);
            file.setFormatter(new SimpleFormatter());
            logger.addHandler(file);
        } catch (IOException e) {
            System.err.println("Logging disabled: " + e.getMessage());
        }
    }
}
