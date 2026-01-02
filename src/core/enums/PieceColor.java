package core.enums;

/**
 * Represents the color of chess pieces.
 * Provides type-safe color handling instead of String comparisons.
 */
public enum PieceColor {
    WHITE("White"),
    BLACK("Black");

    private final String displayName;

    PieceColor(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Returns the opposite color.
     * @return BLACK if this is WHITE, WHITE if this is BLACK
     */
    public PieceColor opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    /**
     * Returns the display name for UI purposes.
     * @return "White" or "Black"
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Get the direction pawns move for this color.
     * @return -1 for WHITE (moving up the board), 1 for BLACK (moving down)
     */
    public int getPawnDirection() {
        return this == WHITE ? -1 : 1;
    }

    /**
     * Get the starting row for pawns of this color.
     * @return 6 for WHITE, 1 for BLACK
     */
    public int getPawnStartRow() {
        return this == WHITE ? 6 : 1;
    }

    /**
     * Get the promotion row for pawns of this color.
     * @return 0 for WHITE, 7 for BLACK
     */
    public int getPromotionRow() {
        return this == WHITE ? 0 : 7;
    }

    /**
     * Parse a color from a string (for backward compatibility).
     * @param colorStr "White" or "Black"
     * @return The corresponding PieceColor
     */
    public static PieceColor fromString(String colorStr) {
        if (colorStr == null) return WHITE;
        return colorStr.equalsIgnoreCase("Black") ? BLACK : WHITE;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
