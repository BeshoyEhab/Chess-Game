package ui.theme;

import java.awt.*;

/**
 * Modern dark theme for the chess application.
 * Provides consistent colors, fonts, and styling across the UI.
 */
public final class ChessTheme {
    
    // Prevent instantiation
    private ChessTheme() {}

    // ==================== COLORS ====================
    
    // Background colors
    public static final Color BACKGROUND_DARK = new Color(22, 21, 18);
    public static final Color BACKGROUND_PANEL = new Color(38, 36, 33);
    public static final Color BACKGROUND_LIGHT = new Color(48, 46, 43);
    
    // Board colors - Classic wood theme
    public static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    public static final Color DARK_SQUARE = new Color(181, 136, 99);
    
    // Alternative board themes
    public static final Color LIGHT_SQUARE_GREEN = new Color(238, 238, 210);
    public static final Color DARK_SQUARE_GREEN = new Color(118, 150, 86);
    
    public static final Color LIGHT_SQUARE_BLUE = new Color(222, 227, 230);
    public static final Color DARK_SQUARE_BLUE = new Color(140, 162, 173);
    
    // Highlight colors
    public static final Color HIGHLIGHT_SELECTED = new Color(247, 247, 105, 180);
    public static final Color HIGHLIGHT_LAST_MOVE_FROM = new Color(155, 199, 0, 100);
    public static final Color HIGHLIGHT_LAST_MOVE_TO = new Color(155, 199, 0, 140);
    public static final Color HIGHLIGHT_CHECK = new Color(235, 97, 80, 200);
    public static final Color HIGHLIGHT_VALID_MOVE = new Color(0, 0, 0, 40);
    public static final Color HIGHLIGHT_CAPTURE = new Color(235, 97, 80, 100);
    public static final Color HIGHLIGHT_PREMOVE = new Color(170, 100, 255, 120);
    
    // Text colors
    public static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    public static final Color TEXT_SECONDARY = new Color(186, 186, 186);
    public static final Color TEXT_MUTED = new Color(128, 128, 128);
    
    // Accent colors
    public static final Color ACCENT_GREEN = new Color(129, 182, 76);
    public static final Color ACCENT_RED = new Color(250, 64, 64);
    public static final Color ACCENT_BLUE = new Color(100, 149, 237);
    public static final Color ACCENT_GOLD = new Color(255, 215, 0);
    
    // Timer colors
    public static final Color TIMER_ACTIVE = new Color(255, 255, 255);
    public static final Color TIMER_INACTIVE = new Color(128, 128, 128);
    public static final Color TIMER_LOW = new Color(250, 64, 64);
    public static final Color TIMER_CRITICAL = new Color(255, 0, 0);
    
    // Button colors
    public static final Color BUTTON_PRIMARY = new Color(129, 182, 76);
    public static final Color BUTTON_PRIMARY_HOVER = new Color(145, 200, 90);
    public static final Color BUTTON_SECONDARY = new Color(60, 58, 55);
    public static final Color BUTTON_SECONDARY_HOVER = new Color(75, 73, 70);
    public static final Color BUTTON_DANGER = new Color(200, 50, 50);
    public static final Color BUTTON_DANGER_HOVER = new Color(220, 70, 70);

    // ==================== FONTS ====================
    
    public static final Font TIMER_FONT_LARGE = new Font("Segoe UI", Font.BOLD, 32);
    public static final Font TIMER_FONT_SMALL = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font PLAYER_NAME_FONT = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font MOVE_HISTORY_FONT = new Font("Consolas", Font.PLAIN, 14);
    public static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font COORDINATE_FONT = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    
    // ==================== DIMENSIONS ====================
    
    public static final int BOARD_SIZE = 640;
    public static final int SQUARE_SIZE = BOARD_SIZE / 8;
    public static final int SIDE_PANEL_WIDTH = 280;
    public static final int TIMER_HEIGHT = 60;
    public static final int BUTTON_HEIGHT = 40;
    public static final int BUTTON_WIDTH = 120;
    public static final int CORNER_RADIUS = 8;
    public static final int DOT_SIZE_RATIO = 30; // percent of square size
    
    // ==================== ANIMATION ====================
    
    public static final int ANIMATION_DURATION_MS = 150;
    public static final int ANIMATION_FPS = 60;
    
    // ==================== UTILITY METHODS ====================
    
    /**
     * Get the color for a board square.
     * @param row Row index
     * @param col Column index
     * @return The appropriate square color
     */
    public static Color getSquareColor(int row, int col) {
        return (row + col) % 2 == 0 ? LIGHT_SQUARE : DARK_SQUARE;
    }
    
    /**
     * Blend two colors together.
     * @param c1 First color
     * @param c2 Second color
     * @param ratio Blend ratio (0.0 = all c1, 1.0 = all c2)
     * @return The blended color
     */
    public static Color blendColors(Color c1, Color c2, float ratio) {
        float iRatio = 1.0f - ratio;
        int r = (int) (c1.getRed() * iRatio + c2.getRed() * ratio);
        int g = (int) (c1.getGreen() * iRatio + c2.getGreen() * ratio);
        int b = (int) (c1.getBlue() * iRatio + c2.getBlue() * ratio);
        int a = (int) (c1.getAlpha() * iRatio + c2.getAlpha() * ratio);
        return new Color(r, g, b, a);
    }
    
    /**
     * Create a darker version of a color.
     * @param color The original color
     * @param factor Darkening factor (0.0-1.0)
     * @return The darkened color
     */
    public static Color darken(Color color, float factor) {
        return new Color(
            Math.max(0, (int) (color.getRed() * (1 - factor))),
            Math.max(0, (int) (color.getGreen() * (1 - factor))),
            Math.max(0, (int) (color.getBlue() * (1 - factor))),
            color.getAlpha()
        );
    }
    
    /**
     * Create a lighter version of a color.
     * @param color The original color
     * @param factor Lightening factor (0.0-1.0)
     * @return The lightened color
     */
    public static Color lighten(Color color, float factor) {
        return new Color(
            Math.min(255, (int) (color.getRed() + (255 - color.getRed()) * factor)),
            Math.min(255, (int) (color.getGreen() + (255 - color.getGreen()) * factor)),
            Math.min(255, (int) (color.getBlue() + (255 - color.getBlue()) * factor)),
            color.getAlpha()
        );
    }
    
    /**
     * Apply the dark theme to a component.
     * @param component The component to style
     */
    public static void applyDarkTheme(Component component) {
        component.setBackground(BACKGROUND_PANEL);
        component.setForeground(TEXT_PRIMARY);
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                applyDarkTheme(child);
            }
        }
    }
}
