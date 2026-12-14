package hu.nye.prt.rushhour.command;

import hu.nye.prt.rushhour.model.Orientation;
import hu.nye.prt.rushhour.model.Position;
import hu.nye.prt.rushhour.model.Vehicle;

import java.util.List;

/**
 * Board editor: places a vehicle.
 */
public class AddCommand implements Command {

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "add";
    }

    /** {@inheritDoc} */
    @Override
    public String usage() {
        return "add <id> <cell> <length> <H|V>";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "place a vehicle, e.g. add C b3 2 H (A = your car, B = computer's)";
    }

    /**
     * Adds the vehicle to the current board.
     *
     * @param args  vehicle letter, top-left cell, length and orientation
     * @param state the shared application state
     * @throws IllegalArgumentException if an argument is wrong or the vehicle does not fit
     */
    @Override
    public void execute(List<String> args, AppState state) {
        requireArgs(args, 4);
        if (args.get(0).length() != 1) {
            throw new IllegalArgumentException("The vehicle id must be one letter");
        }
        int length;
        try {
            length = Integer.parseInt(args.get(2));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Length must be a number");
        }
        Vehicle vehicle = new Vehicle(Character.toUpperCase(args.get(0).charAt(0)),
                Position.parse(args.get(1)), length, Orientation.fromCode(args.get(3)));
        state.setBoard(state.board().withVehicle(vehicle));
        state.print("Added vehicle " + vehicle.id() + ".");
    }
}
