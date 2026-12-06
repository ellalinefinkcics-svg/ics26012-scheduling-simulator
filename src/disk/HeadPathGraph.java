package disk;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.TreeSet;
import javax.swing.JPanel;

public class HeadPathGraph extends JPanel {
    private static final Color REQUEST_DOT = new Color(0x6F8796);
    private static final Color PATH = new Color(0xC08A1E);
    private static final Color TEXT = new Color(0x3A3528);

    private DiskResult result;
    private int diskSize;

    public HeadPathGraph() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(450, 300));
    }

    public void setData(DiskResult result, int diskSize) {
        this.result = result;
        this.diskSize = diskSize;
        repaint();
    }

    public void clear() {
        result = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(TEXT);
        g.drawString("Disk Head Movement", 10, 18);
        if (result == null) {
            return;
        }
        g.setStroke(new BasicStroke(2f));

        int left = 40;
        int right = 50;
        int axisY = 60;
        int bottom = 25;
        int axisWidth = getWidth() - left - right;
        int stepHeight = Math.max(1, (getHeight() - axisY - bottom) / Math.max(1, result.getStepCount()));

        g.setColor(TEXT);
        g.drawLine(left, axisY, left + axisWidth, axisY);
        g.drawString("0", left - 14, axisY + 4);
        g.drawString(String.valueOf(diskSize - 1), left + axisWidth + 8, axisY + 4);

        drawRequestDots(g, left, axisWidth, axisY);

        int prevX = toX(result.getStartHead(), left, axisWidth);
        int prevY = axisY;
        g.setColor(PATH);
        g.fillOval(prevX - 4, prevY - 4, 8, 8);

        for (int i = 0; i < result.getStepCount(); i++) {
            int x = toX(result.getPosition(i), left, axisWidth);
            int y = axisY + (i + 1) * stepHeight;

            g.setColor(PATH);
            g.drawLine(prevX, prevY, x, y);
            if (result.isRequest(i)) {
                g.fillOval(x - 4, y - 4, 8, 8);
            } else {
                g.setColor(getBackground());
                g.fillOval(x - 5, y - 5, 10, 10);
                g.setColor(PATH);
                g.drawOval(x - 5, y - 5, 10, 10);
            }
            g.setColor(TEXT);
            g.drawString(String.valueOf(result.getMovement(i)),
                    (prevX + x) / 2 + 8, (prevY + y) / 2 + 4);

            prevX = x;
            prevY = y;
        }
    }

    private void drawRequestDots(Graphics2D g, int left, int axisWidth, int axisY) {
        TreeSet<Integer> cylinders = new TreeSet<>();
        cylinders.add(result.getStartHead());
        for (int i = 0; i < result.getStepCount(); i++) {
            if (result.isRequest(i)) {
                cylinders.add(result.getPosition(i));
            }
        }

        int lastLabelX = -1000;
        boolean lastWasHigh = true;
        FontMetrics fm = g.getFontMetrics();
        for (int cylinder : cylinders) {
            int x = toX(cylinder, left, axisWidth);
            g.setColor(REQUEST_DOT);
            g.fillOval(x - 5, axisY - 5, 10, 10);

            boolean tooClose = x - lastLabelX < 26;
            boolean high = tooClose && !lastWasHigh;
            int labelY = high ? axisY - 28 : axisY - 14;
            String text = String.valueOf(cylinder);
            g.drawString(text, x - fm.stringWidth(text) / 2, labelY);

            lastLabelX = x;
            lastWasHigh = high;
        }
    }

    private int toX(int cylinder, int left, int axisWidth) {
        if (diskSize <= 1) {
            return left;
        }
        return left + (int) ((long) cylinder * axisWidth / (diskSize - 1));
    }
}
