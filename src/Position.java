import java.util.Objects;

/**
 * Represents a single coordinate on the board grid.
 */
public class Position {
    private final int row;
    private final int col;

    /**
     * Creates a new position.
     *
     * @param row row index
     * @param col column index
     */
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Position)) {
            return false;
        }
        Position other = (Position) obj;
        return row == other.row && col == other.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }
}
