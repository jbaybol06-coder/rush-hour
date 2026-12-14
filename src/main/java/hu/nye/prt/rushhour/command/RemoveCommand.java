package hu.nye.prt.rushhour.command;

import java.util.List;

/**
 * Board editor: removes a vehicle.
 */
public class RemoveCommand implements Command {

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "remove";
    }

    /** {@inheritDoc} */
    @Override
    public String usage() {
        return "remove <id>";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "remove a vehicle, e.g. remove C";
    }

    /**
     * Removes the vehicle from the current board.
     *
     * @param args  the vehicle letter
     * @param state the shared application state
     * @throws IllegalArgumentException if there is no such vehicle
     */
    @Override
    public void execute(List<String> args, AppState state) {
        requireArgs(args, 1);
        if (args.get(0).length() != 1) {
            throw new IllegalArgumentException("The vehicle id must be one letter");
        }
        state.setBoard(state.board().withoutVehicle(args.get(0).charAt(0)));
        state.print("Removed vehicle " + args.get(0).toUpperCase() + ".");
    }
}
