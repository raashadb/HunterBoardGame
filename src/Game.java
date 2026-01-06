/**
 * Coordinates the overall game flow and turn tracking.
 */
public class Game {
    private GameBoard board;
    private final int maxTurns;
    private final int boardSize;
    private int currentTurn;
    private int turnCount;
    private boolean gameActive;
    private int selectedHunterIndex;

    /**
     * Creates a new game with the chosen board size.
     *
     * @param size dimension of the board (must be 3, 5, or 7)
     */
    public Game(int size) {

        this.board = new GameBoard(size);
        this.boardSize = size;
        this.maxTurns = 4 * size;
        this.currentTurn = 1;
        this.turnCount = 0;
        this.gameActive = true;
        this.selectedHunterIndex = -1;
    }

    /**
     * Executes a move for the current player.
     */
    public void makeMove(Position from, Position to) throws InvalidMoveException {
        board.movePiece(from, to, currentTurn);
        turnCount++;
    }

    /**
     * Switches the active player.
     */
    public void switchTurn() {
        if (!gameActive) {
            return;
        }
        currentTurn = currentTurn == 1 ? 2 : 1;
        selectedHunterIndex = -1;
    }

    /**
     * Evaluates the current board for a win condition.
     *
     * @return 0 if no winner, 1 if the fugitive wins, or 2 if the hunters win
     */
    public int checkWinCondition() {
        if (board.isSurrounded()) {
            gameActive = false;
            return 2;
        }
        if (turnCount >= maxTurns) {
            gameActive = false;
            return 1;
        }
        return 0;
    }

    public boolean isGameActive() {
        return gameActive;
    }

    public int getCurrentPlayer() {
        return currentTurn;
    }

    public int getCurrentTurnCount() {
        return turnCount;
    }

    public int getMaxTurns() {
        return maxTurns;
    }

    public GameBoard getBoard() {
        return board;
    }

    public int getSelectedHunterIndex() {
        return selectedHunterIndex;
    }

    /**
     * Stores the currently selected hunter index.
     *
     * @param selectedHunterIndex zero-based index or -1 when none
     */
    public void setSelectedHunterIndex(int selectedHunterIndex) {
        this.selectedHunterIndex = selectedHunterIndex;
    }

    /**
     * Resets the game after it has completed.
     */
    public void resetGame() {
        if (gameActive) {
            return;
        }
        this.board = new GameBoard(boardSize);
        this.currentTurn = 1;
        this.turnCount = 0;
        this.gameActive = true;
        this.selectedHunterIndex = -1;
    }
}
