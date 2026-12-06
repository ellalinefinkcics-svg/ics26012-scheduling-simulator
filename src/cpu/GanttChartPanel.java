package cpu;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;

public class GanttChartPanel extends JPanel {
    private static final int MAX_UNIT = 40;
    private static final int MIN_UNIT = 6;
    private static final int BAR_HEIGHT = 40;
    private static final int TOP = 8;
    private static final Color[] PALETTE = {
        new Color(0xF2D98B), new Color(0xBFD8B8), new Color(0xBCD4E6), new Color(0xEDC7C0),
        new Color(0xD6CFE8), new Color(0xF5CFA8), new Color(0xC7E3D4), new Color(0xE2D3B5),
        new Color(0xD9E2AE), new Color(0xE6BFCB)
    };
    private static final Color IDLE = new Color(0xEEEAE0);
    private static final Color OUTLINE = new Color(0x9C9172);
    private static final Color TEXT = new Color(0x3A3528);

    private List<GanttSlice> slices;

    public GanttChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(600, TOP + BAR_HEIGHT + 30));
    }

    public void setSlices(List<GanttSlice> slices) {
        this.slices = slices;
        repaint();
    }

    public void clear() {
        setSlices(null);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (slices == null || slices.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        FontMetrics fm = g2.getFontMetrics();

        int total = slices.get(slices.size() - 1).getEnd();
        double unit = Math.max(MIN_UNIT, Math.min(MAX_UNIT, (getWidth() - 60.0) / Math.max(total, 1)));
        int chartWidth = (int) Math.round(total * unit);
        int left = Math.max(20, (getWidth() - chartWidth) / 2);
        int labelY = TOP + BAR_HEIGHT + 18;
        int lastLabelRight = Integer.MIN_VALUE;

        for (GanttSlice s : slices) {
            int x = left + (int) Math.round(s.getStart() * unit);
            int w = (int) Math.round(s.getEnd() * unit) - (int) Math.round(s.getStart() * unit);

            g2.setColor(s.isIdle() ? IDLE : PALETTE[Math.floorMod(s.getPid() - 1, PALETTE.length)]);
            g2.fillRect(x, TOP, w, BAR_HEIGHT);
            g2.setColor(OUTLINE);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRect(x, TOP, w, BAR_HEIGHT);

            g2.setColor(TEXT);
            String label = s.getLabel();
            if (fm.stringWidth(label) + 4 <= w) {
                g2.drawString(label, x + (w - fm.stringWidth(label)) / 2,
                        TOP + (BAR_HEIGHT + fm.getAscent()) / 2 - 2);
            }

            String t = String.valueOf(s.getStart());
            int tx = x - fm.stringWidth(t) / 2;
            if (tx > lastLabelRight + 3) {
                g2.drawString(t, tx, labelY);
                lastLabelRight = tx + fm.stringWidth(t);
            }
        }

        String end = String.valueOf(total);
        int endX = left + chartWidth - fm.stringWidth(end) / 2;
        g2.drawString(end, Math.max(endX, lastLabelRight + 3), labelY);
    }
}
