package ui.components;

import Utilities.Move;
import ui.theme.ChessTheme;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

/**
 * Panel for displaying move history in algebraic notation.
 * Shows moves in a scrollable list with alternating background colors.
 */
public class MoveHistoryPanel extends JPanel {
    
    private final JPanel movesContainer;
    private final JScrollPane scrollPane;
    private int moveCount = 0;
    
    public MoveHistoryPanel() {
        setLayout(new BorderLayout());
        setBackground(ChessTheme.BACKGROUND_PANEL);
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        // Title
        JLabel titleLabel = new JLabel("Moves", SwingConstants.CENTER);
        titleLabel.setFont(ChessTheme.PLAYER_NAME_FONT);
        titleLabel.setForeground(ChessTheme.TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);
        
        // Moves container
        movesContainer = new JPanel();
        movesContainer.setLayout(new BoxLayout(movesContainer, BoxLayout.Y_AXIS));
        movesContainer.setBackground(ChessTheme.BACKGROUND_DARK);
        
        scrollPane = new JScrollPane(movesContainer);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createLineBorder(ChessTheme.BACKGROUND_LIGHT));
        scrollPane.getViewport().setBackground(ChessTheme.BACKGROUND_DARK);
        
        add(scrollPane, BorderLayout.CENTER);
        
        setPreferredSize(new Dimension(200, 300));
    }
    
    /**
     * Add a move to the history.
     * @param move The move to add
     */
    public void addMove(Move move) {
        moveCount++;
        
        JPanel movePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        movePanel.setBackground(moveCount % 2 == 0 ? ChessTheme.BACKGROUND_LIGHT : ChessTheme.BACKGROUND_DARK);
        movePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        
        // Move number (only for white's move)
        if (moveCount % 2 == 1) {
            JLabel numLabel = new JLabel(((moveCount + 1) / 2) + ".");
            numLabel.setFont(ChessTheme.MOVE_HISTORY_FONT);
            numLabel.setForeground(ChessTheme.TEXT_MUTED);
            numLabel.setPreferredSize(new Dimension(25, 20));
            movePanel.add(numLabel);
        } else {
            // Spacer for black's move
            movePanel.add(Box.createHorizontalStrut(25));
        }
        
        // Move notation
        JLabel moveLabel = new JLabel(getMoveNotation(move));
        moveLabel.setFont(ChessTheme.MOVE_HISTORY_FONT);
        moveLabel.setForeground(ChessTheme.TEXT_PRIMARY);
        movePanel.add(moveLabel);
        
        // Add check/capture indicators
        if (move.capturedPiece != null) {
            JLabel captureLabel = new JLabel("×");
            captureLabel.setForeground(ChessTheme.ACCENT_RED);
            captureLabel.setFont(ChessTheme.MOVE_HISTORY_FONT);
            movePanel.add(captureLabel);
        }
        
        movesContainer.add(movePanel);
        movesContainer.revalidate();
        
        // Auto-scroll to bottom
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }
    
    /**
     * Convert a move to algebraic notation.
     */
    private String getMoveNotation(Move move) {
        if (move.piece == null) {
            return "???";
        }
        
        StringBuilder sb = new StringBuilder();
        
        // Piece symbol (not for pawns)
        String pieceName = move.piece.name;
        if (!pieceName.equals("Pawn")) {
            sb.append(getPieceSymbol(pieceName));
        }
        
        // From square
        sb.append((char) ('a' + move.fromCol));
        sb.append(8 - move.fromRow);
        
        // Capture indicator
        if (move.capturedPiece != null) {
            sb.append("x");
        } else {
            sb.append("-");
        }
        
        // To square
        sb.append((char) ('a' + move.toCol));
        sb.append(8 - move.toRow);
        
        // Promotion
        if (move.promoteTo != null) {
            sb.append("=").append(getPieceSymbol(move.promoteTo));
        }
        
        return sb.toString();
    }
    
    /**
     * Get the symbol for a piece.
     */
    private String getPieceSymbol(String pieceName) {
        return switch (pieceName) {
            case "King" -> "K";
            case "Queen" -> "Q";
            case "Rook" -> "R";
            case "Bishop" -> "B";
            case "Knight" -> "N";
            default -> "";
        };
    }
    
    /**
     * Clear all moves from history.
     */
    public void clear() {
        movesContainer.removeAll();
        moveCount = 0;
        movesContainer.revalidate();
        movesContainer.repaint();
    }
    
    /**
     * Remove the last move from history.
     */
    public void undoLastMove() {
        if (moveCount > 0) {
            movesContainer.remove(movesContainer.getComponentCount() - 1);
            moveCount--;
            movesContainer.revalidate();
            movesContainer.repaint();
        }
    }
    
    /**
     * Load moves from a list.
     */
    public void loadMoves(ArrayList<Move> moves) {
        clear();
        for (Move move : moves) {
            addMove(move);
        }
    }
}
