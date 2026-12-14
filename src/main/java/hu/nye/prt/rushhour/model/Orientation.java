package hu.nye.prt.rushhour.model;

/**
 * The fixed axis along which a vehicle can slide.
 */
public enum Orientation {
    /** The vehicle lies in one row and moves left or right. */
    HORIZONTAL,
    /** The vehicle lies in one column and moves up or down. */
    VERTICAL;

    /**
     * Reads an orientation from a one-letter code.
     *
     * @param code "H" for horizontal or "V" for vertical, case-insensitive
     * @return the matching orientation
     * @throws IllegalArgumentException if the code is neither H nor V
     */
    public static Orientation fromCode(String code) {
        if ("H".equalsIgnoreCase(code)) {
            return HORIZONTAL;
        }
        if ("V".equalsIgnoreCase(code)) {
            return VERTICAL;
        }
        throw new IllegalArgumentException("Orientation must be H or V, got: " + code);
    }
}
