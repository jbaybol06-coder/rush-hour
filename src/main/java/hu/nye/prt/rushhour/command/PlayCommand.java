package hu.nye.prt.rushhour.command;

import hu.nye.prt.rushhour.game.Game;
import hu.nye.prt.rushhour.game.HumanPlayer;
import hu.nye.prt.rushhour.game.RandomComputerPlayer;
import hu.nye.prt.rushhour.model.Side;

import java.util.List;
import java.util.Optional;

/**
 * Plays a game on the current board: the user against the random computer.
 * The edited board itself is not changed by the game.
 */
public class PlayCommand implements Command {

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "play";
    }

    /** {@inheritDoc} */
    @Override
    public String usage() {
        return "play";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "play the current board against the computer";
    }

    /**
     * Runs one game and reports the result.
     *
     * @param args  ignored
     * @param state the shared application state
     * @throws IllegalArgumentException if the board lacks a hero car
     */
    @Override
    public void execute(List<String> args, AppState state) {
        Game game = new Game(state.board(),
                new HumanPlayer(state.input(), state.output()),
                new RandomComputerPlayer(state.random()),
                state.output());
        state.print(state.playerName() + ", you drive A and move first. Get A out through its exit!");
        Optional<Side> winner = game.play();
        if (winner.isPresent()) {
            state.print(winner.get() == Side.HUMAN
                    ? "Congratulations, " + state.playerName() + "!"
                    : "The computer won this time, " + state.playerName() + ".");
        }
        state.print("Back in the menu.");
    }
}
