package ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.InputStream;

public final class Style {

    private Style() { }

    public static final Color WHITE = Color.WHITE;
    public static final Color YELLOW = new Color(0xF6E7A1);
    public static final Color YELLOW_DARK = new Color(0xEAD57E);
    public static final Color YELLOW_LIGHT = new Color(0xFDF6D8);
    public static final Color HEADER = new Color(0xF3E6B3);
    public static final Color LINE = new Color(0xE3D6A8);
    public static final Color BUTTON_LINE = new Color(0xD8C278);
    public static final Color TEXT = new Color(0x3A3528);
    public static final Color MUTED = new Color(0x7A715A);
    public static final Color SELECTION = new Color(0xF9EDB8);

    private static final Font REGULAR = loadFont("/app/fonts/Montserrat-Regular.ttf");
    private static final Font SEMIBOLD = loadFont("/app/fonts/Montserrat-SemiBold.ttf");

    private static Font loadFont(String path) {
        try (InputStream in = Style.class.getResourceAsStream(path)) {
            if (in == null) return null;
            Font f = Font.createFont(Font.TRUETYPE_FONT, in);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
            return f;
        } catch (Exception e) {
            return null;
        }
    }

    public static Font font(int style, float size) {
        boolean bold = (style & Font.BOLD) != 0;
        Font base = bold ? SEMIBOLD : REGULAR;
        if (base == null) {
            return new Font("SansSerif", style, Math.round(size));
        }
        return base.deriveFont(style & Font.ITALIC, size);
    }
}
