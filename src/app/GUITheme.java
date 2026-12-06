package app;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import ui.Style;

public final class GUITheme {

    private GUITheme() { }

    private static class Palette extends DefaultMetalTheme {
        @Override public String getName() { return "Pastel"; }
        @Override protected ColorUIResource getPrimary1() { return new ColorUIResource(0xA8975A); }
        @Override protected ColorUIResource getPrimary2() { return new ColorUIResource(0xE3D08A); }
        @Override protected ColorUIResource getPrimary3() { return new ColorUIResource(Style.HEADER); }
        @Override protected ColorUIResource getSecondary1() { return new ColorUIResource(0xB5AA88); }
        @Override protected ColorUIResource getSecondary2() { return new ColorUIResource(Style.LINE); }
        @Override protected ColorUIResource getSecondary3() { return new ColorUIResource(Color.WHITE); }
        @Override public ColorUIResource getControlTextColor() { return new ColorUIResource(Style.TEXT); }
        @Override public ColorUIResource getSystemTextColor() { return new ColorUIResource(Style.TEXT); }
        @Override public ColorUIResource getUserTextColor() { return new ColorUIResource(Style.TEXT); }
        @Override public FontUIResource getControlTextFont() { return new FontUIResource(Style.font(Font.PLAIN, 13)); }
        @Override public FontUIResource getSystemTextFont() { return new FontUIResource(Style.font(Font.PLAIN, 13)); }
        @Override public FontUIResource getUserTextFont() { return new FontUIResource(Style.font(Font.PLAIN, 13)); }
        @Override public FontUIResource getMenuTextFont() { return new FontUIResource(Style.font(Font.PLAIN, 13)); }
        @Override public FontUIResource getWindowTitleFont() { return new FontUIResource(Style.font(Font.BOLD, 13)); }
        @Override public FontUIResource getSubTextFont() { return new FontUIResource(Style.font(Font.PLAIN, 12)); }
    }

    public static void apply() {
        try {
            MetalLookAndFeel.setCurrentTheme(new Palette());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ignored) {
            return;
        }

        put("Panel.background", Style.WHITE);
        put("OptionPane.background", Style.WHITE);
        put("Label.foreground", Style.TEXT);
        put("Viewport.background", Style.WHITE);
        put("ScrollPane.background", Style.WHITE);
        put("SplitPane.background", Style.WHITE);

        UIManager.put("Button.gradient", null);
        put("Button.background", Style.WHITE);
        put("Button.foreground", Style.TEXT);
        put("Button.select", Style.YELLOW_DARK);
        put("Button.focus", Style.YELLOW_DARK);
        put("Button.primaryBackground", Style.YELLOW);
        UIManager.put("Button.font", new FontUIResource(Style.font(Font.PLAIN, 13)));
        UIManager.put("Button.border", new BorderUIResource(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.BUTTON_LINE, 1),
                BorderFactory.createEmptyBorder(6, 14, 6, 14))));

        put("TextField.background", Style.WHITE);
        put("TextField.selectionBackground", Style.SELECTION);
        put("TextField.caretForeground", Style.TEXT);
        UIManager.put("TextField.border", new BorderUIResource(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.LINE, 1),
                BorderFactory.createEmptyBorder(3, 5, 3, 5))));
        put("FormattedTextField.background", Style.WHITE);
        put("ComboBox.background", Style.WHITE);
        put("ComboBox.buttonBackground", Style.WHITE);
        put("ComboBox.selectionBackground", Style.SELECTION);
        put("ComboBox.selectionForeground", Style.TEXT);
        put("Spinner.background", Style.WHITE);

        put("Table.background", Style.WHITE);
        put("Table.foreground", Style.TEXT);
        put("Table.gridColor", new Color(0xEFE6C8));
        put("Table.selectionBackground", Style.SELECTION);
        put("Table.selectionForeground", Style.TEXT);
        put("TableHeader.background", Style.HEADER);
        put("TableHeader.foreground", Style.TEXT);
        UIManager.put("TableHeader.font", new FontUIResource(Style.font(Font.BOLD, 13)));
        UIManager.put("TableHeader.cellBorder", new BorderUIResource(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 1, Style.LINE),
                BorderFactory.createEmptyBorder(6, 6, 6, 6))));

        UIManager.put("TitledBorder.border", new BorderUIResource(BorderFactory.createEmptyBorder(8, 0, 0, 0)));
        put("TitledBorder.titleColor", Style.TEXT);
        UIManager.put("TitledBorder.font", new FontUIResource(Style.font(Font.BOLD, 14)));
        UIManager.put("ScrollPane.border", new BorderUIResource(BorderFactory.createLineBorder(Style.LINE, 1)));
        UIManager.put("SplitPane.border", new BorderUIResource(BorderFactory.createEmptyBorder()));
    }

    private static void put(String key, Color c) {
        UIManager.put(key, new ColorUIResource(c));
    }
}
