package ui.dialogs;

import Pieces.*;
import ui.theme.ChessTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern dialog for pawn promotion with visual piece selection.
 */
public class PromotionDialog extends JDialog {
    
    private String selectedPiece = "Queen";  // Default to Queen
    private final String pieceColor;
    
    public PromotionDialog(Frame parent, String color) {
        super(parent, "Pawn Promotion", true);
        this.pieceColor = color;
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(ChessTheme.BACKGROUND_PANEL);
        
        // Title
        JLabel titleLabel = new JLabel("Choose promotion piece", SwingConstants.CENTER);
        titleLabel.setFont(ChessTheme.PLAYER_NAME_FONT);
        titleLabel.setForeground(ChessTheme.TEXT_PRIMARY);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        add(titleLabel, BorderLayout.NORTH);
        
        // Pieces panel
        JPanel piecesPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        piecesPanel.setBackground(ChessTheme.BACKGROUND_PANEL);
        piecesPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        String[] pieces = {"Queen", "Rook", "Bishop", "Knight"};
        for (String pieceName : pieces) {
            JPanel pieceButton = createPieceButton(pieceName);
            piecesPanel.add(pieceButton);
        }
        
        add(piecesPanel, BorderLayout.CENTER);
        
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
    }
    
    private JPanel createPieceButton(String pieceName) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ChessTheme.BACKGROUND_LIGHT);
        panel.setBorder(BorderFactory.createLineBorder(ChessTheme.BACKGROUND_DARK, 2));
        panel.setPreferredSize(new Dimension(80, 90));
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // Get piece icon
        Piece piece = createPiece(pieceName, pieceColor);
        if (piece != null) {
            ImageIcon icon = piece.getIcon();
            // Scale icon
            Image scaledImage = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            JLabel iconLabel = new JLabel(new ImageIcon(scaledImage), SwingConstants.CENTER);
            panel.add(iconLabel, BorderLayout.CENTER);
        }
        
        // Piece name
        JLabel nameLabel = new JLabel(pieceName, SwingConstants.CENTER);
        nameLabel.setFont(ChessTheme.LABEL_FONT);
        nameLabel.setForeground(ChessTheme.TEXT_SECONDARY);
        panel.add(nameLabel, BorderLayout.SOUTH);
        
        // Hover and click effects
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                panel.setBackground(ChessTheme.BUTTON_PRIMARY);
                panel.setBorder(BorderFactory.createLineBorder(ChessTheme.ACCENT_GREEN, 2));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                panel.setBackground(ChessTheme.BACKGROUND_LIGHT);
                panel.setBorder(BorderFactory.createLineBorder(ChessTheme.BACKGROUND_DARK, 2));
            }
            
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedPiece = pieceName;
                dispose();
            }
        });
        
        return panel;
    }
    
    private Piece createPiece(String name, String color) {
        return switch (name) {
            case "Queen" -> new Queen(color);
            case "Rook" -> new Rook(color);
            case "Bishop" -> new Bishop(color);
            case "Knight" -> new Knight(color);
            default -> null;
        };
    }
    
    public String getSelectedPiece() {
        return selectedPiece;
    }
    
    /**
     * Show the dialog and return the selected piece.
     */
    public static String showDialog(Frame parent, String color) {
        PromotionDialog dialog = new PromotionDialog(parent, color);
        dialog.setVisible(true);
        return dialog.getSelectedPiece();
    }
}
