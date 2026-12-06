package ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import javax.swing.JButton;

public class ArrowButton extends JButton {
    private final boolean pointsLeft;

    public ArrowButton(boolean pointsLeft, String tooltip) {
        this.pointsLeft = pointsLeft;
        setToolTipText(tooltip);
        setPreferredSize(new Dimension(44, 40));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        int size = 13;
        int cx = w / 2, cy = h / 2;
        Polygon p = new Polygon();
        if (pointsLeft) {
            p.addPoint(cx - size, cy);
            p.addPoint(cx + size - 2, cy - size);
            p.addPoint(cx + size - 2, cy + size);
        } else {
            p.addPoint(cx + size, cy);
            p.addPoint(cx - size + 2, cy - size);
            p.addPoint(cx - size + 2, cy + size);
        }
        g.setColor(getModel().isRollover() ? Style.MUTED : Style.TEXT);
        g.fill(p);
        g.dispose();
    }
}
