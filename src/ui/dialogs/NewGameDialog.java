package ui.dialogs;

import ui.theme.ChessTheme;

import javax.swing.*;
import java.awt.*;

/**
 * Modern dialog for starting a new chess game.
 * Provides options for game mode, AI difficulty, player settings, and time control.
 */
public class NewGameDialog extends JDialog {
    
    public enum GameMode {
        VS_AI("Play vs Computer"),
        VS_HUMAN("Play vs Human");
        
        private final String displayName;
        
        GameMode(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    public enum AIDifficulty {
        EASY("Easy", 2),
        MEDIUM("Medium", 3),
        HARD("Hard", 4),
        EXPERT("Expert", 5);
        
        private final String displayName;
        private final int depth;
        
        AIDifficulty(String displayName, int depth) {
            this.displayName = displayName;
            this.depth = depth;
        }
        
        public int getDepth() {
            return depth;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private boolean confirmed = false;
    private GameMode selectedMode = GameMode.VS_AI;
    private AIDifficulty selectedDifficulty = AIDifficulty.MEDIUM;
    private String player1Name = "Player 1";
    private String player2Name = "Player 2";
    private String player1Color = "White";
    private int timerMinutes = 10;
    
    private JTextField player1NameField;
    private JTextField player2NameField;
    private JComboBox<GameMode> gameModeCombo;
    private JComboBox<AIDifficulty> difficultyCombo;
    private JComboBox<String> colorCombo;
    private JSpinner timerSpinner;
    private JPanel player2Panel;
    private JLabel difficultyLabel;
    
    public NewGameDialog(Frame parent) {
        super(parent, "New Game", true);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        
        // Main panel with padding
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(ChessTheme.BACKGROUND_PANEL);
        
        // Title
        JLabel titleLabel = new JLabel("Start New Game");
        titleLabel.setFont(ChessTheme.TITLE_FONT);
        titleLabel.setForeground(ChessTheme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Game Mode
        JPanel modePanel = createLabeledPanel("Game Mode:");
        gameModeCombo = new JComboBox<>(GameMode.values());
        gameModeCombo.setSelectedItem(GameMode.VS_AI);
        gameModeCombo.addActionListener(e -> updateVisibility());
        styleComboBox(gameModeCombo);
        modePanel.add(gameModeCombo);
        mainPanel.add(modePanel);
        mainPanel.add(Box.createVerticalStrut(10));
        
        // AI Difficulty
        JPanel diffPanel = createLabeledPanel("Difficulty:");
        difficultyLabel = (JLabel) diffPanel.getComponent(0);
        difficultyCombo = new JComboBox<>(AIDifficulty.values());
        difficultyCombo.setSelectedItem(AIDifficulty.MEDIUM);
        styleComboBox(difficultyCombo);
        diffPanel.add(difficultyCombo);
        mainPanel.add(diffPanel);
        mainPanel.add(Box.createVerticalStrut(10));
        
        // Player 1 Name
        JPanel p1Panel = createLabeledPanel("Your Name:");
        player1NameField = new JTextField("Player 1", 15);
        styleTextField(player1NameField);
        p1Panel.add(player1NameField);
        mainPanel.add(p1Panel);
        mainPanel.add(Box.createVerticalStrut(10));
        
        // Player 2 Name (only for human vs human)
        player2Panel = createLabeledPanel("Opponent Name:");
        player2NameField = new JTextField("Player 2", 15);
        styleTextField(player2NameField);
        player2Panel.add(player2NameField);
        mainPanel.add(player2Panel);
        mainPanel.add(Box.createVerticalStrut(10));
        
        // Color selection
        JPanel colorPanel = createLabeledPanel("Play as:");
        colorCombo = new JComboBox<>(new String[]{"White", "Black"});
        styleComboBox(colorCombo);
        colorPanel.add(colorCombo);
        mainPanel.add(colorPanel);
        mainPanel.add(Box.createVerticalStrut(10));
        
        // Time Control
        JPanel timePanel = createLabeledPanel("Time (minutes):");
        timerSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 60, 1));
        timerSpinner.setPreferredSize(new Dimension(80, 30));
        timePanel.add(timerSpinner);
        mainPanel.add(timePanel);
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        
        JButton startButton = new JButton("Start Game");
        styleButton(startButton, ChessTheme.BUTTON_PRIMARY);
        startButton.addActionListener(e -> {
            confirmed = true;
            saveSelections();
            dispose();
        });
        
        JButton cancelButton = new JButton("Cancel");
        styleButton(cancelButton, ChessTheme.BUTTON_SECONDARY);
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(startButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Apply dark theme
        getContentPane().setBackground(ChessTheme.BACKGROUND_DARK);
        
        updateVisibility();
    }
    
    private JPanel createLabeledPanel(String labelText) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(400, 40));
        
        JLabel label = new JLabel(labelText);
        label.setFont(ChessTheme.LABEL_FONT);
        label.setForeground(ChessTheme.TEXT_PRIMARY);
        label.setPreferredSize(new Dimension(120, 25));
        panel.add(label);
        
        return panel;
    }
    
    private void styleComboBox(JComboBox<?> combo) {
        combo.setPreferredSize(new Dimension(180, 30));
        combo.setFont(ChessTheme.LABEL_FONT);
    }
    
    private void styleTextField(JTextField field) {
        field.setFont(ChessTheme.LABEL_FONT);
        field.setPreferredSize(new Dimension(180, 30));
    }
    
    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(ChessTheme.TEXT_PRIMARY);
        button.setFont(ChessTheme.BUTTON_FONT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(120, 35));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
    
    private void updateVisibility() {
        boolean vsAI = gameModeCombo.getSelectedItem() == GameMode.VS_AI;
        difficultyCombo.setVisible(vsAI);
        difficultyLabel.setVisible(vsAI);
        player2Panel.setVisible(!vsAI);
    }
    
    private void saveSelections() {
        selectedMode = (GameMode) gameModeCombo.getSelectedItem();
        selectedDifficulty = (AIDifficulty) difficultyCombo.getSelectedItem();
        player1Name = player1NameField.getText().trim();
        if (player1Name.isEmpty()) player1Name = "Player 1";
        player2Name = player2NameField.getText().trim();
        if (player2Name.isEmpty()) player2Name = "Player 2";
        player1Color = (String) colorCombo.getSelectedItem();
        timerMinutes = (Integer) timerSpinner.getValue();
    }
    
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public GameMode getSelectedMode() {
        return selectedMode;
    }
    
    public AIDifficulty getSelectedDifficulty() {
        return selectedDifficulty;
    }
    
    public String getPlayer1Name() {
        return player1Name;
    }
    
    public String getPlayer2Name() {
        return player2Name;
    }
    
    public String getPlayer1Color() {
        return player1Color;
    }
    
    public int getTimerMinutes() {
        return timerMinutes;
    }
}
