import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.BevelBorder;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

/**
 * Interface for the Hunting board game.
 */
public class HuntingGUI {
    private static final Color FRAME_COLOR = new Color(240, 240, 240);
    private static final Color BOARD_BACKGROUND = new Color(240, 240, 240);
    private static final Color FUGITIVE_COLOR = new Color(220, 20, 60);
    private static final Color HUNTER_COLOR = new Color(30, 144, 255);
    private static final Color EMPTY_COLOR = Color.WHITE;
    private static final Color SELECTION_COLOR = new Color(255, 215, 0);
    private static final Border DEFAULT_BORDER = BorderFactory.createLineBorder(Color.DARK_GRAY);
    private static final Border SELECTED_BORDER = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SELECTION_COLOR, 3),
            BorderFactory.createBevelBorder(BevelBorder.RAISED, SELECTION_COLOR, SELECTION_COLOR.darker()));

    private JFrame frame;
    private JPanel boardPanel;
    private JButton[][] cells;
    private Game game;
    private JPanel sizePanel;
    private JPanel gamePanel;
    private JLabel statusLabel;
    private Position selectedCell;
    private JButton selectedCellButton;

    /**
     * the window and show the size selection screen.
     */
    public HuntingGUI() {
        frame = new JFrame("Hunting Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(FRAME_COLOR);
        frame.setLocationRelativeTo(null);
        showSizeSelection();
        frame.setVisible(true);
    }

    /**
     * the size selection buttons.
     */
    private void showSizeSelection() {
        frame.getContentPane().removeAll();
        sizePanel = new JPanel(new GridLayout(3, 1, 15, 15));
        sizePanel.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));
        sizePanel.setBackground(FRAME_COLOR);

        sizePanel.add(createSizeButton("Play 3 x 3", 3));
        sizePanel.add(createSizeButton("Play 5 x 5", 5));
        sizePanel.add(createSizeButton("Play 7 x 7", 7));

        frame.add(sizePanel, BorderLayout.CENTER);
        frame.setSize(new Dimension(400, 400));
        frame.revalidate();
        frame.repaint();
    }

    /**
     * Create a button for selecting the board size.
     *
     * @param label button text
     * @param size  board dimension represented by the button
     * @return configured JButton instance
     */
    private JButton createSizeButton(String label, final int size) {
        JButton button = new JButton(label);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.addActionListener(e -> startNewGame(size));
        return button;
    }

    /**
     * Start a new game for the provided board size.
     *
     * @param size the chosen board size
     */
    private void startNewGame(int size) {
        try {
            game = new Game(size);
            boardPanel = createGamePanel(size);
            statusLabel = new JLabel("", SwingConstants.CENTER);
            statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
            statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            gamePanel = new JPanel(new BorderLayout());
            gamePanel.setBackground(BOARD_BACKGROUND);
            gamePanel.add(boardPanel, BorderLayout.CENTER);

            frame.getContentPane().removeAll();
            frame.add(statusLabel, BorderLayout.NORTH);
            frame.add(gamePanel, BorderLayout.CENTER);
            frame.setTitle("Hunting Game - " + size + "x" + size + " Board");
            setPreferredWindowSize(size);
            selectedCell = null;
            selectedCellButton = null;
            updateBoard();
            updateStatusLabel();
            frame.revalidate();
            frame.repaint();
        } catch (IllegalArgumentException ex) {
            showErrorDialog(ex.getMessage());
            showSizeSelection();
        }
    }

    /**
     *  the grid of buttons that represent the board.
     *
     * @param size active board size
     * @return fully initialized panel
     */
    private JPanel createGamePanel(int size) {
        JPanel panel = new JPanel(new GridLayout(size, size, 4, 4));
        panel.setBackground(BOARD_BACKGROUND);
        cells = new JButton[size][size];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                cells[row][col] = createCell(row, col, size);
                panel.add(cells[row][col]);
            }
        }
        return panel;
    }

    /**
     * Creates a single cell button with its click handler.
     *
     * @param row  row index
     * @param col  column index
     * @param size board size to help size the button
     * @return configured JButton
     */
    private JButton createCell(int row, int col, int size) {
        JButton button = new JButton();
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        int cellSize = Math.max(60, (int) Math.round(520.0 / size));
        button.setPreferredSize(new Dimension(cellSize, cellSize));
        button.setOpaque(true);
        button.setBackground(EMPTY_COLOR);
        button.setBorder(DEFAULT_BORDER);
        button.addActionListener(e -> cellClicked(row, col));
        return button;
    }

    /**
     * Handles cell selection and move attempts.
     *
     * @param row clicked row
     * @param col clicked column
     */
    private void cellClicked(int row, int col) {
        if (game == null || !game.isGameActive()) {
            return;
        }
        Position clickedPosition = new Position(row, col);
        int cellValue = game.getBoard().getCell(clickedPosition);

        if (selectedCell == null) {
            if (isCurrentPlayerPiece(cellValue)) {
                selectCell(row, col);
            }
            return;
        }

        if (cellValue == game.getCurrentPlayer()) {
            selectCell(row, col);
            return;
        }

        try {
            Position from = selectedCell;
            game.makeMove(from, clickedPosition);
            clearSelection();
            updateBoard();
            processMoveOutcome();
        } catch (InvalidMoveException ex) {
            showErrorDialog(ex.getMessage());
        }
    }

    /**
     * Checks if a cell matches the active player's piece type.
     *
     * @param cellValue cell content to test
     * @return true when the content matches the current player
     */
    private boolean isCurrentPlayerPiece(int cellValue) {
        return (game.getCurrentPlayer() == 1 && cellValue == 1)
                || (game.getCurrentPlayer() == 2 && cellValue == 2);
    }

    /**
     * Records the selected cell and highlight it.
     *
     * @param row selected row
     * @param col selected column
     */
    private void selectCell(int row, int col) {
        selectedCell = new Position(row, col);
        selectedCellButton = cells[row][col];
        if (game.getCurrentPlayer() == 2) {
            updateSelectedHunterIndex(row, col);
        }
        updateBoard();
    }

    /**
     * Stores the index of the currently selected hunter.
     *
     * @param row hunter row
     * @param col hunter column
     */
    private void updateSelectedHunterIndex(int row, int col) {
        List<Position> hunters = game.getBoard().getHunterPositions();
        for (int i = 0; i < hunters.size(); i++) {
            Position hunter = hunters.get(i);
            if (hunter.getRow() == row && hunter.getCol() == col) {
                game.setSelectedHunterIndex(i);
                break;
            }
        }
    }

    /**
     * Clears the selected cell state.
     */
    private void clearSelection() {
        if (selectedCellButton != null) {
            selectedCellButton.setBorder(DEFAULT_BORDER);
        }
        selectedCell = null;
        selectedCellButton = null;
        updateBoard();
    }

    /**
     * Processes the turn after a move completes.
     */
    private void processMoveOutcome() {
        int winner = game.checkWinCondition();
        if (winner == 0) {
            game.switchTurn();
            updateStatusLabel();
        } else {
            updateStatusLabel();
            showWinnerDialog(winner);
        }
    }

    /**
     * Updates current board state.
     */
    private void updateBoard() {
        if (game == null || cells == null) {
            return;
        }
        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                JButton button = cells[row][col];
                boolean isSelected = selectedCell != null
                        && selectedCell.getRow() == row
                        && selectedCell.getCol() == col;
                int cellType = game.getBoard().getCell(new Position(row, col));
                colorCell(button, cellType, isSelected);
                if (isSelected) {
                    selectedCellButton = button;
                }
            }
        }
    }

    /**
     * Applies the correct colors and selection border to a cell.
     *
     * @param button     cell button
     * @param cellType   0 empty, 1 fugitive, 2 hunter
     * @param isSelected true when the cell is part of the current selection
     */
    private void colorCell(JButton button, int cellType, boolean isSelected) {
        button.setText("");
        button.setBorder(DEFAULT_BORDER);
        if (cellType == 1) {
            button.setBackground(FUGITIVE_COLOR);
            button.setForeground(Color.WHITE);
            button.setText("F");
        } else if (cellType == 2) {
            button.setBackground(HUNTER_COLOR);
            button.setForeground(Color.WHITE);
            button.setText("H");
        } else {
            button.setBackground(EMPTY_COLOR);
            button.setForeground(Color.BLACK);
        }
        if (isSelected) {
            button.setBorder(SELECTED_BORDER);
        }
    }

    /**
     * Refreshes the turn status indicator.
     */
    private void updateStatusLabel() {
        if (game == null || statusLabel == null) {
            return;
        }
        String colorName = game.getCurrentPlayer() == 1 ? "Red Fugitive" : "Blue Hunter";
        statusLabel.setText(String.format("Player %d's turn (%s) - Turn: %d/%d",
                game.getCurrentPlayer(),
                colorName,
                game.getCurrentTurnCount(),
                game.getMaxTurns()));
    }

    /**
     * Adjusts the window size based on the board dimension.
     *
     * @param size board size
     */
    private void setPreferredWindowSize(int size) {
        Dimension dimension;
        switch (size) {
            case 3:
                dimension = new Dimension(600, 650);
                break;
            case 5:
                dimension = new Dimension(750, 800);
                break;
            case 7:
            default:
                dimension = new Dimension(900, 950);
                break;
        }
        frame.setSize(dimension);
        frame.setMinimumSize(new Dimension(600, 600));
    }

    /**
     * Displays a winner message and returns to the size screen.
     *
     * @param winner winning player (1 or 2)
     */
    private void showWinnerDialog(int winner) {
        String message = winner == 1 ? "Player 1 (Red) Win!" : "Player 2 (Blue) Win!";
        JOptionPane.showMessageDialog(frame, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
        showSizeSelection();
    }

    /**
     * Shows an error dialog for invalid moves or state actions.
     *
     * @param message to display
     */
    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(frame, message, "Invalid Move", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Application entry point.
     **/
    public static void main(String[] args) {
        SwingUtilities.invokeLater(HuntingGUI::new);
    }
}
