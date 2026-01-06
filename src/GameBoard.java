import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Maintains the board state and handles movement validation.
 */
public class GameBoard {
    private final int size;
    private final int[][] board;
    private Position fugitivePos;
    private final List<Position> hunterPositions;

    /**
     * Creates a new board of the given size.
     *
     * @param size board must be 3, 5, 7
     */
    public GameBoard(int size) {
        this.size = size;
        this.board = new int[size][size];
        this.hunterPositions = new ArrayList<>(4);
        initializeBoard();
    }

    /**
     * Resets the board to the initial configuration.
     */
    public final void initializeBoard() {
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                board[r][c] = 0;
            }
        }
        hunterPositions.clear();
        int center = size / 2;
        fugitivePos = new Position(center, center);
        board[center][center] = 1;

        int maxIndex = size - 1;
        placeHunter(0, 0);
        placeHunter(0, maxIndex);
        placeHunter(maxIndex, 0);
        placeHunter(maxIndex, maxIndex);
    }

    /**
     * Places a hunter on the specified coordinate.
     *
     * @param row row index
     * @param col column index
     */
    private void placeHunter(int row, int col) {
        board[row][col] = 2;
        hunterPositions.add(new Position(row, col));
    }

    /**
     * Validates a move between two coordinates for the specified player.
     *
     * @param from       origin position
     * @param to         destination position
     * @param playerType type of player 1=fugitive, 2=hunter
     * @return true when the move is exactly one orthogonal step
     * @throws InvalidMoveException when the move lands on an occupied cell
     */
    public boolean isValidMove(Position from, Position to, int playerType) throws InvalidMoveException {
        ensureInBounds(from);
        ensureInBounds(to);

        if (board[from.getRow()][from.getCol()] != playerType) {
            throw new InvalidMoveException("Selected piece does not belong to player.");
        }
        if (board[to.getRow()][to.getCol()] != 0) {
            throw new InvalidMoveException("Cannot move onto an occupied cell.");
        }

        int rowDiff = Math.abs(from.getRow() - to.getRow());
        int colDiff = Math.abs(from.getCol() - to.getCol());
        return rowDiff + colDiff == 1;
    }

    /**
     * Ensures the provided position is on the board.
     */
    private void ensureInBounds(Position position) throws InvalidMoveException {
        if (position == null) {
            throw new InvalidMoveException("Position cannot be null.");
        }
        int row = position.getRow();
        int col = position.getCol();
    }

    /**
     * executes a move for the provided player and updates the internal state.
     *
     * @param from       origin position
     * @param to         destination position
     * @param playerType type of player taking the move
     */
    public void movePiece(Position from, Position to, int playerType) throws InvalidMoveException {
        boolean validDistance = isValidMove(from, to, playerType);
        if (!validDistance) {
            throw new InvalidMoveException("Pieces must move exactly one space up, down, left, or right.");
        }

        board[from.getRow()][from.getCol()] = 0;
        board[to.getRow()][to.getCol()] = playerType;

        if (playerType == 1) {
            fugitivePos = new Position(to.getRow(), to.getCol());
        } else {
            updateHunterPosition(from, to);
        }
    }

    /**
     * updates hunter track after a sucessful move.
     *
     * @param from original hunter position
     * @param to   destination hunter position
     */
    private void updateHunterPosition(Position from, Position to) {
        for (int i = 0; i < hunterPositions.size(); i++) {
            if (hunterPositions.get(i).equals(from)) {
                hunterPositions.set(i, new Position(to.getRow(), to.getCol()));
                return;
            }
        }
    }

    public Position getFugitivePosition() {
        return fugitivePos;
    }

    public List<Position> getHunterPositions() {
        return Collections.unmodifiableList(hunterPositions);
    }

    /**
     * Returns the cell content at the provided coordinate.
     *
     * @param position board coordinate
     * @return 0 empty, 1 fugitive,  2 hunter
     */
    public int getCell(Position position) {
        return board[position.getRow()][position.getCol()];
    }

    /**
     * Checks if the fugitive has any moves remaining.
     *
     * @return true if no orthogonal move from the fugitive
     */
    public boolean isSurrounded() {
        int[][] directions = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] dir : directions) {
            int nextRow = fugitivePos.getRow() + dir[0];
            int nextCol = fugitivePos.getCol() + dir[1];
            if (isWithinBounds(nextRow, nextCol) && board[nextRow][nextCol] == 0) {
                return false;
            }
        }
        return true;
    }

    public int getSize() {
        return size;
    }

    /**
     * Checks if the coordinate is within the board limits.
     *
     * @param row row index
     * @param col column index
     * @return true when the cell is on the board
     */
    private boolean isWithinBounds(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }
}
