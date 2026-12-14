package hu.nye.prt.rushhour.model;

import java.util.Optional;

/**
 * The two players. Each side owns one hero car and one exit direction.
 * The human hero 'A' leaves the board forwards (right if horizontal, down if vertical);
 * the computer hero 'B' leaves backwards (left if horizontal, up if vertical).
 */
public enum Side {
    /** The human player, who moves first and drives hero car A. */
    HUMAN('A', 1),
    /** The machine player, which drives hero car B. */
    COMPUTER('B', -1);

    private final char heroId;
    private final int exitDirection;

    /**
     * Creates a side.
     *
     * @param heroId        id of the side's hero car
     * @param exitDirection +1 to exit right/down, -1 to exit left/up
     */
    Side(char heroId, int exitDirection) {
        this.heroId = heroId;
        this.exitDirection = exitDirection;
    }

    /**
     * Returns the id of this side's hero car.
     *
     * @return 'A' for the human, 'B' for the computer
     */
    public char heroId() {
        return heroId;
    }

    /**
     * Returns the direction in which this side's hero car leaves the board.
     *
     * @return +1 (right or down) or -1 (left or up)
     */
    public int exitDirection() {
        return exitDirection;
    }

    /**
     * Returns the opponent.
     *
     * @return the other side
     */
    public Side other() {
        return this == HUMAN ? COMPUTER : HUMAN;
    }

    /**
     * Finds the side whose hero car has the given id.
     *
     * @param vehicleId a vehicle id
     * @return the owning side, or empty if the vehicle is a neutral obstacle
     */
    public static Optional<Side> ofHero(char vehicleId) {
        for (Side side : values()) {
            if (side.heroId == vehicleId) {
                return Optional.of(side);
            }
        }
        return Optional.empty();
    }
}
