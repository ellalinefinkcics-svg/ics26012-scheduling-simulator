package ui;

import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class Banner extends JPanel {

    public Banner(String title, String subtitle) {
        super(new GridLayout(2, 1, 0, 2));
        setBackground(Style.YELLOW);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, Style.YELLOW_DARK),
                BorderFactory.createEmptyBorder(14, 10, 12, 10)));
        JLabel t = new JLabel(title.toUpperCase(), SwingConstants.CENTER);
        t.setFont(Style.font(Font.BOLD, 26));
        t.setForeground(Style.TEXT);
        JLabel s = new JLabel(subtitle.toUpperCase(), SwingConstants.CENTER);
        s.setFont(Style.font(Font.BOLD, 13));
        s.setForeground(Style.MUTED);
        add(t);
        add(s);
    }
}
