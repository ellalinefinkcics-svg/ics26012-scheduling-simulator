package disk;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import ui.StatField;
import ui.Style;

public class DiskSchedulingPanel extends JPanel {
    private static final int DEFAULT_DISK_SIZE = 200;
    private static final String[] COLUMNS = {"Step", "Current Head", "Next Request", "Distance Moved", "Note"};

    private final DiskScheduler scheduler;
    private final String sampleRequests;
    private final int sampleHead;
    private final int sampleDiskSize;
    private final boolean sampleMovingUp;

    private final JTextField requestsField = new JTextField(38);
    private final JTextField headField = new JTextField(5);
    private final JTextField diskSizeField = new JTextField(String.valueOf(DEFAULT_DISK_SIZE), 5);
    private final JComboBox<String> directionBox =
            new JComboBox<>(new String[] {"Toward higher cylinders", "Toward lower cylinders"});

    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final HeadPathGraph graph = new HeadPathGraph();

    private final StatField sequence = new StatField("Seek Sequence:", 560);
    private final StatField totalMovement = new StatField("Total Head Movement:", 130);
    private final StatField averageSeek = new StatField("Average Seek Distance:", 90);

    public DiskSchedulingPanel(DiskScheduler scheduler, String shortName, String sampleRequests,
                               int sampleHead, int sampleDiskSize, boolean sampleMovingUp) {
        this.scheduler = scheduler;
        this.sampleRequests = sampleRequests;
        this.sampleHead = sampleHead;
        this.sampleDiskSize = sampleDiskSize;
        this.sampleMovingUp = sampleMovingUp;

        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 24, 8, 24));
        add(buildTop(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildBottom(shortName), BorderLayout.SOUTH);
    }

    private JPanel buildTop() {
        JLabel heading = new JLabel(scheduler.getName(), SwingConstants.CENTER);
        heading.setFont(Style.font(Font.BOLD, 20));
        heading.setAlignmentX(0.5f);

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        row1.add(boldLabel("Request Queue:"));
        row1.add(requestsField);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        row2.add(boldLabel("Head Position:"));
        row2.add(headField);
        row2.add(Box.createHorizontalStrut(10));
        row2.add(boldLabel("Disk Size:"));
        row2.add(diskSizeField);
        if (scheduler.usesDirection()) {
            row2.add(Box.createHorizontalStrut(10));
            row2.add(boldLabel("Direction:"));
            row2.add(directionBox);
        }

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(heading);
        top.add(Box.createVerticalStrut(10));
        top.add(row1);
        top.add(Box.createVerticalStrut(6));
        top.add(row2);
        return top;
    }

    private JSplitPane buildCenter() {
        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        int[] widths = {45, 110, 115, 125, 190};
        for (int i = 0; i < COLUMNS.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        ((DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.CENTER);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(590, 260));
        JScrollPane graphScroll = new JScrollPane(graph);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, graphScroll);
        split.setResizeWeight(0.55);
        split.setDividerLocation(600);
        split.setDividerSize(8);
        return split;
    }

    private JPanel buildBottom(String shortName) {
        JPanel seqRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        seqRow.add(sequence);
        JPanel totalsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
        totalsRow.add(totalMovement);
        totalsRow.add(averageSeek);

        JButton sampleBtn = new JButton("Load Sample Data");
        JButton resetBtn = new JButton("Reset");
        JButton computeBtn = new JButton("Compute " + shortName);
        computeBtn.setBackground(UIManager.getColor("Button.primaryBackground"));
        computeBtn.setFont(Style.font(Font.BOLD, 13));
        sampleBtn.addActionListener(e -> loadSample());
        resetBtn.addActionListener(e -> reset());
        computeBtn.addActionListener(e -> compute());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(sampleBtn);
        buttons.add(resetBtn);
        buttons.add(computeBtn);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(seqRow);
        bottom.add(totalsRow);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(buttons);
        return bottom;
    }

    private JLabel boldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Style.font(Font.BOLD, 13));
        return label;
    }

    private void compute() {
        try {
            int[] requests = readRequests();
            int head = readNumber(headField.getText(), "Head position");
            int diskSize = readNumber(diskSizeField.getText(), "Disk size");
            boolean movingUp = directionBox.getSelectedIndex() == 0;
            showResult(scheduler.schedule(requests, head, diskSize, movingUp), diskSize);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showResult(DiskResult result, int diskSize) {
        model.setRowCount(0);
        int from = result.getStartHead();
        for (int i = 0; i < result.getStepCount(); i++) {
            String note = result.isRequest(i) ? "Request served" : "End of disk (not a request)";
            model.addRow(new Object[] {i + 1, from, result.getPosition(i), result.getMovement(i), note});
            from = result.getPosition(i);
        }
        sequence.setValue(result.getSeekSequence());
        totalMovement.setValue(result.getTotalMovement() + " cylinders");
        averageSeek.setValue(String.format("%.2f", result.getAverageSeek()));
        graph.setData(result, diskSize);
    }

    private void loadSample() {
        reset();
        requestsField.setText(sampleRequests);
        headField.setText(String.valueOf(sampleHead));
        diskSizeField.setText(String.valueOf(sampleDiskSize));
        directionBox.setSelectedIndex(sampleMovingUp ? 0 : 1);
    }

    private void reset() {
        requestsField.setText("");
        headField.setText("");
        diskSizeField.setText(String.valueOf(DEFAULT_DISK_SIZE));
        directionBox.setSelectedIndex(0);
        model.setRowCount(0);
        sequence.clear();
        totalMovement.clear();
        averageSeek.clear();
        graph.clear();
    }

    private int[] readRequests() {
        String text = requestsField.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Please enter the request queue.");
        }
        String[] parts = text.split("[,\\s]+");
        int[] requests = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            requests[i] = readNumber(parts[i], "Request \"" + parts[i] + "\"");
        }
        return requests;
    }

    private int readNumber(String text, String fieldName) {
        text = text.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be empty.");
        }
        int value;
        try {
            value = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " must not be negative.");
        }
        return value;
    }
}
