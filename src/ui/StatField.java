package ui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class StatField extends JPanel {
    private final JTextField value = new JTextField();

    public StatField(String label, int width) {
        super(new FlowLayout(FlowLayout.LEFT, 6, 2));
        setOpaque(false);
        JLabel name = new JLabel(label);
        name.setFont(Style.font(Font.BOLD, 13));
        value.setEditable(false);
        value.setFocusable(false);
        value.setBackground(Style.YELLOW_LIGHT);
        value.setForeground(Style.TEXT);
        value.setFont(Style.font(Font.PLAIN, 13));
        value.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Style.LINE, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        value.setPreferredSize(new Dimension(width, 28));
        add(name);
        add(value);
    }

    public void setValue(String text) {
        value.setText(text);
        value.setCaretPosition(0);
    }

    public void clear() {
        value.setText("");
    }
}
