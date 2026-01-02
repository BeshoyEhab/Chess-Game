package core.enums;

/**
 * Represents the type of chess pieces with their standard values.
 * Uses centipawn values for evaluation purposes.
 */
public enum PieceType {
    PAWN("Pawn", 100),
    KNIGHT("Knight", 320),
    BISHOP("Bishop", 330),
    ROOK("Rook", 500),
    QUEEN("Queen", 900),
    KING("King", 20000);

    private final String displayName;
    private final int value;

    PieceType(String displayName, int value) {
        this.displayName = displayName;
        this.value = value;
    }

    /**
     * Returns the piece value in centipawns.
     * @return The standard piece value
     */
    public int getValue() {
        return value;
    }

    /**
     * Returns the display name for UI purposes.
     * @return Human-readable piece name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if this is a sliding piece (bishop, rook, queen).
     * @return true if this piece can move multiple squares
     */
    public boolean isSliding() {
        return this == BISHOP || this == ROOK || this == QUEEN;
    }

    /**
     * Check if this piece can move diagonally.
     * @return true if this piece moves diagonally
     */
    public boolean movesDiagonally() {
        return this == BISHOP || this == QUEEN || this == KING || this == PAWN;
    }

    /**
     * Check if this piece can move orthogonally (horizontal/vertical).
     * @return true if this piece moves in straight lines
     */
    public boolean movesOrthogonally() {
        return this == ROOK || this == QUEEN || this == KING;
    }

    /**
     * Parse a piece type from a string (for backward compatibility).
     * @param typeStr The piece name string
     * @return The corresponding PieceType
     */
    public static PieceType fromString(String typeStr) {
        if (typeStr == null) return PAWN;
        for (PieceType type : values()) {
            if (type.displayName.equalsIgnoreCase(typeStr)) {
                return type;
            }
        }
        return PAWN;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
