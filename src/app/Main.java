package app;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GUITheme.apply();
            new MainMenu().setVisible(true);
        });
    }
}
