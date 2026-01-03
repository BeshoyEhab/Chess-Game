package Utilities;

import Pieces.Piece;
import ui.theme.ChessTheme;
import ui.components.MoveHistoryPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/// A graphical chess board implementation using Java Swing that manages the
/// visual board, player timers, and game state.
///
/// This class provides a comprehensive chess board interface with features
/// including:
///
/// - 8x8 grid representation of the chess board
///
/// - Player time tracking with countdown timers
///
/// - Captured pieces display
///
/// - Visual board manipulation methods
///
/// @author Team 57
/// @version 1.0
/// @since 2024-12-15
public class ChessBoard extends JFrame {
    public interface MoveListener {
        void onMove(int fromRow, int fromCol, int toRow, int toCol);

        void onDragStart(int row, int col);

        void onDragEnd();
    }

    /**
     * Panel for displaying right-side game components like timers and captured
     * pieces.
     * Uses a GridBagLayout to organize components vertically with proper spacing.
     */
    public JPanel rightPanel = new JPanel(new GridBagLayout());
    public JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0)); // Add gap between buttons
    public JButton undoButton = new JButton("Undo");
    public JButton restartButton = new JButton("Restart");
    public JLabel player1Label = new JLabel("Player 1", SwingConstants.CENTER);
    public JLabel player2Label = new JLabel("Player 2", SwingConstants.CENTER);
    public MoveHistoryPanel moveHistoryPanel = new MoveHistoryPanel();
    private Point lastMoveStart;
    private Point lastMoveEnd;
    private static final Color LAST_MOVE_START_COLOR = ChessTheme.HIGHLIGHT_LAST_MOVE_FROM;
    private static final Color LAST_MOVE_END_COLOR = ChessTheme.HIGHLIGHT_LAST_MOVE_TO;
    private static final Color LIGHT_SQUARE_COLOR = ChessTheme.LIGHT_SQUARE;

    /**
     * Tracks the remaining time for the White player in deciseconds.
     * One decisecond represents 0.1 seconds, allowing precise time tracking.
     */
    public int whiteTimeRemaining;

    /**
     * Tracks the remaining time for the Black player in deciseconds.
     * One decisecond represents 0.1 seconds, allowing precise time tracking.
     */
    public int blackTimeRemaining;

    /**
     * Swing Timer for tracking and updating the White player's remaining time.
     * Updates every decisecond and handles time-out scenarios.
     */
    public Timer whiteTimer;

    /**
     * Swing Timer for tracking and updating the Black player's remaining time.
     * Updates every decisecond and handles time-out scenarios.
     */
    public Timer blackTimer;

    /**
     * Panel for displaying pieces captured by the White player.
     * Uses a 2x8 GridLayout to represent captured pieces.
     */
    public JPanel whiteCapturedPanel = new JPanel(new GridLayout(2, 8));

    /**
     * Panel for displaying pieces captured by the Black player.
     * Uses a 2x8 GridLayout to represent captured pieces.
     */
    public JPanel blackCapturedPanel = new JPanel(new GridLayout(2, 8));

    /** Label displaying White player's remaining time. */
    private final JLabel whiteTimerLabel = new JLabel("30:00.0", SwingConstants.CENTER);

    /** Label displaying Black player's remaining time. */
    private final JLabel blackTimerLabel = new JLabel("30:00.0", SwingConstants.CENTER);

    /** Standard chess board size (8x8). */
    private static final int BOARD_SIZE = 8;

    /** 2D array representing the chess board squares. */
    private final JPanel[][] squares = new JPanel[BOARD_SIZE][BOARD_SIZE];

    /** Background color of the board squares. */
    private final Color color;

    /** Dimensions of the board. */
    private final int[] dims;

    /** Whether the board is currently rotated (Black's perspective). */
    private boolean isBoardRotated = false;

    /** Whether the game is Human vs Human mode (enables rotation). */
    private boolean vsHumanMode = false;

    /** Row labels panel for coordinate display. */
    private JPanel rowLabels;

    /** Column labels panel for coordinate display. */
    private JPanel colLabels;

    /** The main board panel containing squares. */
    private JPanel boardPanel;

    /**
     * Constructs a new ChessBoard with custom configuration.
     *
     * @param dims    Array containing board width and height in pixels
     * @param color   Background color for alternating board squares
     * @param minutes Total game time allocated for each player in minutes
     */
    public ChessBoard(int[] dims, Color color, int minutes) {
        this.color = color;
        this.dims = dims;
        this.whiteTimeRemaining = minutes * 600;
        this.blackTimeRemaining = minutes * 600;
        updateTimerLabel(whiteTimerLabel, whiteTimeRemaining);
        updateTimerLabel(blackTimerLabel, blackTimeRemaining);

        setTitle("Chess Board");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        boardPanel = new JPanel(new GridLayout(BOARD_SIZE, BOARD_SIZE));
        boardPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        // Add row labels on the west
        rowLabels = new JPanel(new GridLayout(BOARD_SIZE, 1));
        for (int i = BOARD_SIZE - 1; i >= 0; i--) {
            JLabel label = new JLabel(String.valueOf(i + 1), SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 16));
            rowLabels.add(label);
        }

        // Add column labels on the bottom
        colLabels = new JPanel(new GridLayout(1, BOARD_SIZE));
        for (int i = 0; i < BOARD_SIZE; i++) {
            JLabel label = new JLabel(String.valueOf((char) ('A' + i)), SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 16));
            colLabels.add(label);
        }

        // Initialize the grid with pieces
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                JPanel square = setSquare(i, j);

                squares[i][j] = square;
                boardPanel.add(square);
            }
        }

        JPanel board = new JPanel();
        JPanel space = new JPanel();
        JPanel downIndexes = new JPanel();
        board.setLayout(new BorderLayout());
        downIndexes.setLayout(new BoxLayout(downIndexes, BoxLayout.X_AXIS));

        // Force board panel to be square
        boardPanel.setPreferredSize(new Dimension(dims[0], dims[0]));

        board.setPreferredSize(new Dimension(dims[0] + dims[0] / 40, dims[0] + dims[0] / 40));
        rowLabels.setPreferredSize(new Dimension(dims[0] / 40, dims[0]));
        colLabels.setPreferredSize(new Dimension(dims[0], dims[0] / 40));
        space.setPreferredSize(new Dimension(dims[0] / 40, dims[0] / 40));

        downIndexes.add(space);
        downIndexes.add(colLabels);

        // Use consistent font size for timers to prevent layout shifts
        blackTimerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        whiteTimerLabel.setFont(new Font("Arial", Font.BOLD, 18));
        blackTimerLabel.setPreferredSize(new Dimension(230, 30));
        whiteTimerLabel.setPreferredSize(new Dimension(230, 30));

        // Configure right panel layout
        rightPanel.setPreferredSize(new Dimension(250, dims[0])); // Match board height, wider panel
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL; // Only fill horizontally
        gbc.weightx = 1.0;
        gbc.weighty = 0.0; // Do not stretch vertically by default
        gbc.insets = new Insets(10, 10, 5, 10); // Add padding

        // Player 2 Name (Top)
        player2Label.setFont(new Font("Arial", Font.BOLD, 20));
        rightPanel.add(player2Label, gbc);

        // Black Captured Pieces
        gbc.gridy++;
        rightPanel.add(blackCapturedPanel, gbc);

        // Black Timer
        gbc.gridy++;
        gbc.insets = new Insets(5, 10, 10, 10);
        rightPanel.add(blackTimerLabel, gbc);

        // Move History Panel (replaces spacer)
        gbc.gridy++;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        rightPanel.add(moveHistoryPanel, gbc);

        // Buttons
        gbc.gridy++;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        rightPanel.add(buttonPanel, gbc);

        // Spacer
        gbc.gridy++;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        rightPanel.add(Box.createVerticalGlue(), gbc);

        // White Timer
        gbc.gridy++;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 5, 10);
        rightPanel.add(whiteTimerLabel, gbc);

        // White Captured Pieces
        gbc.gridy++;
        gbc.insets = new Insets(5, 10, 10, 10);
        rightPanel.add(whiteCapturedPanel, gbc);

        // Player 1 Name (Bottom)
        gbc.gridy++;
        gbc.insets = new Insets(5, 10, 10, 10);
        player1Label.setFont(new Font("Arial", Font.BOLD, 20));
        rightPanel.add(player1Label, gbc);

        buttonPanel.add(undoButton);
        buttonPanel.add(restartButton);

        // Make buttons smaller
        undoButton.setPreferredSize(new Dimension(80, 40));
        restartButton.setPreferredSize(new Dimension(80, 40));

        // Initialize timers
        initTimers();
        board.add(boardPanel, BorderLayout.CENTER);
        board.add(rowLabels, BorderLayout.WEST);
        board.add(downIndexes, BorderLayout.SOUTH);
        add(board, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        pack();
        setLocationRelativeTo(null);
    }

    /// Initializes game timers for both players with countdown and time-out logic.
    /// The White player's timer starts first by default. Timer behavior: - Countdown
    /// occurs every decisecond - Displays a message when a player runs out of time -
    /// Stops the corresponding player's timer upon time exhaustion
    private void initTimers() {
        whiteTimer = new Timer(100, e -> {
            if (whiteTimeRemaining > 0) {
                whiteTimeRemaining--;
                updateTimerLabel(whiteTimerLabel, whiteTimeRemaining);
            } else {
                ((Timer) e.getSource()).stop(); // Stop the timer when time runs out
            }
        });

        blackTimer = new Timer(100, e -> {
            if (blackTimeRemaining > 0) {
                blackTimeRemaining--;
                updateTimerLabel(blackTimerLabel, blackTimeRemaining);
            } else {
                ((Timer) e.getSource()).stop(); // Stop the timer when time runs out
            }
        });

        whiteTimer.start(); // White player starts first
    }

    /**
     * Updates a timer label with a formatted time display.
     * Converts deciseconds into a minutes:seconds.tenths format.
     *
     * @param label         JLabel to be updated with the current time
     * @param timeInSeconds Remaining time in deciseconds
     */
    private void updateTimerLabel(JLabel label, int timeInSeconds) {
        int minutes = timeInSeconds / 600;
        int seconds = (timeInSeconds % 600) / 10;
        int hundredths = timeInSeconds % 10;

        label.setText(String.format("%02d:%02d.%d", minutes, seconds, hundredths));
    }

    public void updateWhiteTimer(int timeRemaining) {
        whiteTimeRemaining = timeRemaining;
        updateTimerLabel(whiteTimerLabel, whiteTimeRemaining);
    }

    public void updateBlackTimer(int timeRemaining) {
        blackTimeRemaining = timeRemaining;
        updateTimerLabel(blackTimerLabel, blackTimeRemaining);
    }

    /**
     * Creates a chess board square with alternating colors.
     * Squares are colored white or the specified custom color based on their
     * position.
     *
     * @param i Row index of the square
     * @param j Column index of the square
     * @return A JPanel representing a chess board square with appropriate
     *         background
     */
    private JPanel setSquare(int i, int j) {
        JPanel square = new JPanel(new BorderLayout());
        square.setBackground((i + j) % 2 == 0 ? LIGHT_SQUARE_COLOR : this.color);

        return square;
    }

    /**
     * Retrieves a specific square from the chess board grid.
     *
     * @param i Row index of the desired square
     * @param j Column index of the desired square
     * @return JPanel representing the requested board square
     * @throws IndexOutOfBoundsException if indices are outside the board's range
     */
    public JPanel getSquare(int i, int j) {
        return squares[i][j];
    }

    /**
     * Adds a dot marker to a specified board square.
     * Useful for highlighting possible moves or indicating special squares.
     *
     * @param row   Row index of the target square
     * @param col   Column index of the target square
     * @param color Color of the dot to be displayed
     */
    public void addDot(int row, int col, Color color) {
        squares[row][col].setLayout(new BorderLayout());
        Dot dot = new Dot((dims[0] - 20) / 8 - 20, (dims[1] - 20) / 8 - 20, color);

        // Add the dot to the center of the square
        squares[row][col].add(dot);
    }

    /**
     * Removes a dot from a square and optionally replaces it with a piece.
     *
     * @param row   Row index of the square
     * @param col   Column index of the square
     * @param piece Piece to be placed after dot removal (can be null)
     */
    public void removeDot(int row, int col, Piece piece) {
        removeSquare(row, col);
        if (piece != null) {
            addSquare(row, col, piece.getIcon());
        }
    }

    /**
     * Removes all components from a specific square.
     *
     * @param row Row index of the square
     * @param col Column index of the square
     */
    public void removeSquare(int row, int col) {
        squares[row][col].removeAll();
    }

    /**
     * Moves a piece from one square to another on the board with optional
     * animation.
     * Removes the piece from the source square and places it in the destination
     * square.
     *
     * @param fromRow Source square's row index
     * @param fromCol Source square's column index
     * @param toRow   Destination square's row index
     * @param toCol   Destination square's column index
     * @param icon    ImageIcon representing the piece being moved
     */
    public void moveSquare(int fromRow, int fromCol, int toRow, int toCol, ImageIcon icon) {
        // For now, do instant move (animation can be enabled later)
        removeSquare(toRow, toCol);
        addSquare(toRow, toCol, icon);
        removeSquare(fromRow, fromCol);
    }

    /**
     * Moves a piece with smooth animation.
     * Uses easing for natural-looking movement.
     */
    public void moveSquareAnimated(int fromRow, int fromCol, int toRow, int toCol, ImageIcon icon,
            Runnable onComplete) {
        // Remove piece from source immediately
        removeSquare(fromRow, fromCol);

        // Create animated label
        JLabel animatedPiece = new JLabel(icon);
        animatedPiece.setSize(squares[0][0].getWidth(), squares[0][0].getHeight());

        // Calculate positions
        Point startPosRaw = squares[fromRow][fromCol].getLocation();
        Point endPosRaw = squares[toRow][toCol].getLocation();

        // Convert to layered pane coordinates - use final variables for lambda
        final Point startPos = SwingUtilities.convertPoint(squares[fromRow][fromCol].getParent(), startPosRaw,
                getLayeredPane());
        final Point endPos = SwingUtilities.convertPoint(squares[toRow][toCol].getParent(), endPosRaw,
                getLayeredPane());

        animatedPiece.setLocation(startPos);
        getLayeredPane().add(animatedPiece, JLayeredPane.DRAG_LAYER);

        // Animation timer
        final int duration = ChessTheme.ANIMATION_DURATION_MS;
        final long startTime = System.currentTimeMillis();

        Timer animTimer = new Timer(1000 / ChessTheme.ANIMATION_FPS, null);
        animTimer.addActionListener(e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            float progress = Math.min(1.0f, elapsed / (float) duration);

            // Ease-out cubic interpolation
            float eased = 1.0f - (float) Math.pow(1 - progress, 3);

            int x = (int) (startPos.x + (endPos.x - startPos.x) * eased);
            int y = (int) (startPos.y + (endPos.y - startPos.y) * eased);
            animatedPiece.setLocation(x, y);

            if (progress >= 1.0f) {
                animTimer.stop();
                getLayeredPane().remove(animatedPiece);
                removeSquare(toRow, toCol);
                addSquare(toRow, toCol, icon);
                repaint();
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });
        animTimer.start();
    }

    /**
     * Adds a piece to a specific square on the board.
     *
     * @param row  Row index of the square
     * @param col  Column index of the square
     * @param icon Piece's icon to be displayed
     */
    public void addSquare(int row, int col, ImageIcon icon) {
        JLabel pieceLabel = new JLabel(icon);
        pieceLabel.setHorizontalAlignment(SwingConstants.CENTER);
        squares[row][col].add(pieceLabel);
        squares[row][col].setBackground((row + col) % 2 == 0 ? LIGHT_SQUARE_COLOR : this.color);
    }

    /**
     * Highlights a specific square with a given color.
     *
     * @param row   Row index of the square
     * @param col   Column index of the square
     * @param color Highlight color
     */
    public void highlightSquare(int row, int col, Color color) {
        squares[row][col].setBackground(color);
    }

    /**
     * Removes all square highlights, resetting to the original board color pattern.
     */
    public void clearHighlights() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                squares[i][j].setBackground((i + j) % 2 == 0 ? LIGHT_SQUARE_COLOR : this.color);
            }
        }
        if (lastMoveStart != null && lastMoveEnd != null) {
            highlightSquare(lastMoveStart.x, lastMoveStart.y, LAST_MOVE_START_COLOR);
            highlightSquare(lastMoveEnd.x, lastMoveEnd.y, LAST_MOVE_END_COLOR);
        }
    }

    public void setLastMove(int r1, int c1, int r2, int c2) {
        lastMoveStart = new Point(r1, c1);
        lastMoveEnd = new Point(r2, c2);
    }

    public void addUndoListener(java.awt.event.ActionListener l) {
        undoButton.addActionListener(l);
    }

    public void addRestartListener(java.awt.event.ActionListener l) {
        restartButton.addActionListener(l);
    }

    public void enableDragAndDrop(MoveListener listener) {
        MouseAdapter dragAdapter = new MouseAdapter() {
            private JLabel dragLabel;
            private JLabel sourceLabel;
            private int dragStartRow = -1;
            private int dragStartCol = -1;

            @Override
            public void mousePressed(MouseEvent e) {
                JPanel square = (JPanel) e.getSource();
                for (int i = 0; i < BOARD_SIZE; i++) {
                    for (int j = 0; j < BOARD_SIZE; j++) {
                        if (squares[i][j] == square) {
                            dragStartRow = i;
                            dragStartCol = j;
                            break;
                        }
                    }
                }
                if (square.getComponentCount() > 0 && square.getComponent(0) instanceof JLabel) {
                    sourceLabel = (JLabel) square.getComponent(0);
                    sourceLabel.setVisible(false); // Hide original

                    dragLabel = new JLabel(sourceLabel.getIcon());
                    dragLabel.setSize(square.getSize());
                    Point p = SwingUtilities.convertPoint(square, e.getPoint(), getLayeredPane());
                    dragLabel.setLocation(p.x - dragLabel.getWidth() / 2, p.y - dragLabel.getHeight() / 2);
                    getLayeredPane().add(dragLabel, JLayeredPane.DRAG_LAYER);

                    // Notify listener that drag has started
                    listener.onDragStart(dragStartRow, dragStartCol);
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragLabel != null) {
                    Point p = SwingUtilities.convertPoint((Component) e.getSource(), e.getPoint(), getLayeredPane());
                    dragLabel.setLocation(p.x - dragLabel.getWidth() / 2, p.y - dragLabel.getHeight() / 2);
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (sourceLabel != null) {
                    sourceLabel.setVisible(true); // Show original (will be removed if move valid)
                    sourceLabel = null;
                }

                if (dragLabel != null) {
                    getLayeredPane().remove(dragLabel);
                    dragLabel = null;

                    // Notify listener that drag has ended
                    listener.onDragEnd();

                    repaint();

                    Point p = SwingUtilities.convertPoint((Component) e.getSource(), e.getPoint(), getContentPane());
                    Component c = getContentPane().findComponentAt(p);

                    // findComponentAt might return the labels inside the square, so we need to find
                    // the square panel
                    if (c instanceof JLabel) {
                        c = c.getParent();
                    }

                    if (c instanceof JPanel) {
                        for (int i = 0; i < BOARD_SIZE; i++) {
                            for (int j = 0; j < BOARD_SIZE; j++) {
                                if (squares[i][j] == c) {
                                    if (i != dragStartRow || j != dragStartCol) {
                                        listener.onMove(dragStartRow, dragStartCol, i, j);
                                    }
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        };

        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                squares[i][j].addMouseListener(dragAdapter);
                squares[i][j].addMouseMotionListener(dragAdapter);
            }
        }
    }

    /**
     * Switches active timers between White and Black players.
     * Also updates the visual representation to indicate the current player's turn.
     *
     * @param color Color of the player whose turn is ending
     */
    public void switchTimers(String color) {
        if (color.equals("White")) {
            whiteTimer.stop();
            blackTimer.start();
            rightPanel.setBackground(Color.BLACK);
            // Use consistent font size to prevent layout shifts
            blackTimerLabel.setForeground(ChessTheme.TIMER_ACTIVE);
            whiteTimerLabel.setForeground(ChessTheme.TIMER_INACTIVE);
            for (int i = 0; i < rightPanel.getComponentCount(); i++) {
                Component comp = rightPanel.getComponent(i);
                if (comp != blackTimerLabel && comp != whiteTimerLabel) {
                    comp.setForeground(Color.WHITE);
                }
            }
        } else {
            blackTimer.stop();
            whiteTimer.start();
            rightPanel.setBackground(Color.WHITE);
            // Use consistent font size to prevent layout shifts
            blackTimerLabel.setForeground(ChessTheme.TIMER_INACTIVE);
            whiteTimerLabel.setForeground(ChessTheme.TIMER_ACTIVE);
            for (int i = 0; i < rightPanel.getComponentCount(); i++) {
                Component comp = rightPanel.getComponent(i);
                if (comp != blackTimerLabel && comp != whiteTimerLabel) {
                    comp.setForeground(Color.BLACK);
                }
            }
        }
    }

    public void setPlayerNames(String p1, String p2) {
        player1Label.setText(p1);
        player2Label.setText(p2);
    }

    /**
     * Sets whether the game is in Human vs Human mode.
     * When enabled, the board will rotate after each move.
     *
     * @param vsHuman true if Human vs Human mode
     */
    public void setVsHumanMode(boolean vsHuman) {
        this.vsHumanMode = vsHuman;
    }

    /**
     * Returns whether the board is currently rotated (Black's perspective).
     */
    public boolean isBoardRotated() {
        return isBoardRotated;
    }

    /**
     * Rotates the board 180 degrees, switching between White and Black perspective.
     * Only works in Human vs Human mode.
     */
    public void rotateBoard() {
        if (!vsHumanMode) {
            return;
        }

        isBoardRotated = !isBoardRotated;

        // Remove all squares from board panel and re-add in reversed order
        boardPanel.removeAll();

        if (isBoardRotated) {
            // Black's perspective: rows 0-7 displayed bottom to top, cols H-A
            for (int i = BOARD_SIZE - 1; i >= 0; i--) {
                for (int j = BOARD_SIZE - 1; j >= 0; j--) {
                    boardPanel.add(squares[i][j]);
                }
            }
        } else {
            // White's perspective: rows 7-0 displayed top to bottom, cols A-H
            for (int i = 0; i < BOARD_SIZE; i++) {
                for (int j = 0; j < BOARD_SIZE; j++) {
                    boardPanel.add(squares[i][j]);
                }
            }
        }

        // Update row and column labels
        updateLabels();

        // Swap player labels and timers visually
        swapPanelLayout();

        boardPanel.revalidate();
        boardPanel.repaint();
    }

    /**
     * Updates row and column labels based on current rotation state.
     */
    private void updateLabels() {
        rowLabels.removeAll();
        colLabels.removeAll();

        if (isBoardRotated) {
            // Black's perspective: rows 1-8 from top, cols H-A
            for (int i = 0; i < BOARD_SIZE; i++) {
                JLabel label = new JLabel(String.valueOf(i + 1), SwingConstants.CENTER);
                label.setFont(new Font("Arial", Font.BOLD, 16));
                rowLabels.add(label);
            }
            for (int i = BOARD_SIZE - 1; i >= 0; i--) {
                JLabel label = new JLabel(String.valueOf((char) ('A' + i)), SwingConstants.CENTER);
                label.setFont(new Font("Arial", Font.BOLD, 16));
                colLabels.add(label);
            }
        } else {
            // White's perspective: rows 8-1 from top, cols A-H
            for (int i = BOARD_SIZE - 1; i >= 0; i--) {
                JLabel label = new JLabel(String.valueOf(i + 1), SwingConstants.CENTER);
                label.setFont(new Font("Arial", Font.BOLD, 16));
                rowLabels.add(label);
            }
            for (int i = 0; i < BOARD_SIZE; i++) {
                JLabel label = new JLabel(String.valueOf((char) ('A' + i)), SwingConstants.CENTER);
                label.setFont(new Font("Arial", Font.BOLD, 16));
                colLabels.add(label);
            }
        }

        rowLabels.revalidate();
        rowLabels.repaint();
        colLabels.revalidate();
        colLabels.repaint();
    }

    /**
     * Swaps the visual layout of player labels and timers for rotated view.
     */
    private void swapPanelLayout() {
        // Swap player labels
        String tempName = player1Label.getText();
        player1Label.setText(player2Label.getText());
        player2Label.setText(tempName);
    }
}
