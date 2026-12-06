package cpu;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import ui.StatField;
import ui.Style;

public class CpuSchedulingPanel extends JPanel {
    private static final int MAX_TIME = 100000;
    private static final int MAX_PROCESSES = 20;
    private static final String[] COLUMNS = {"Process ID", "Arrival Time", "Burst Time", "Starting Time",
            "Completion Time", "Turnaround Time", "Waiting Time", "Response Time"};

    private final CpuScheduler scheduler;
    private final int[][] sampleData;

    private final JSpinner countSpinner = new JSpinner(new SpinnerNumberModel(3, 1, MAX_PROCESSES, 1));
    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override public boolean isCellEditable(int r, int c) { return c == 1 || c == 2; }
    };
    private final JTable table = new JTable(model);
    private final GanttChartPanel ganttPanel = new GanttChartPanel();

    private final StatField avgWaiting = new StatField("Average Waiting Time:", 90);
    private final StatField avgTurnaround = new StatField("Average Turnaround Time:", 90);
    private final StatField avgResponse = new StatField("Average Response Time:", 90);
    private final StatField utilization = new StatField("CPU Utilization:", 90);
    private final StatField throughput = new StatField("Throughput:", 90);
    private final StatField switches = new StatField("Context Switches:", 90);

    private boolean filling;

    public CpuSchedulingPanel(CpuScheduler scheduler, String shortName, int[][] sampleData) {
        this.scheduler = scheduler;
        this.sampleData = sampleData;
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 24, 8, 24));

        add(buildTop(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildBottom(shortName), BorderLayout.SOUTH);

        setRowCount(3);
    }

    private JPanel buildTop() {
        JLabel heading = new JLabel(scheduler.getName(), SwingConstants.CENTER);
        heading.setFont(Style.font(Font.BOLD, 20));
        heading.setAlignmentX(0.5f);

        JLabel countLabel = new JLabel("Number of Processes:");
        countLabel.setFont(Style.font(Font.BOLD, 13));
        ((JSpinner.DefaultEditor) countSpinner.getEditor()).getTextField().setColumns(3);
        countSpinner.addChangeListener(e -> setRowCount((Integer) countSpinner.getValue()));

        JPanel countRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        countRow.add(countLabel);
        countRow.add(countSpinner);
        JLabel hint = new JLabel("Type the arrival and burst times in the table, then click Compute.");
        hint.setForeground(Style.MUTED);
        countRow.add(hint);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(heading);
        top.add(javax.swing.Box.createVerticalStrut(10));
        top.add(countRow);
        return top;
    }

    private JScrollPane buildTable() {
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 44));
        table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        table.setSurrendersFocusOnKeystroke(true);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < COLUMNS.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }
        DefaultTableCellRenderer header = (DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer();
        header.setHorizontalAlignment(SwingConstants.CENTER);

        model.addTableModelListener(e -> {
            if (!filling && (e.getColumn() == 1 || e.getColumn() == 2)) clearResults();
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(900, 220));
        return scroll;
    }

    private JPanel buildBottom(String shortName) {
        JPanel stats = new JPanel(new GridLayout(2, 3, 10, 4));
        stats.add(avgWaiting);
        stats.add(avgTurnaround);
        stats.add(avgResponse);
        stats.add(utilization);
        stats.add(throughput);
        stats.add(switches);

        JLabel ganttLabel = new JLabel("Gantt Chart:", SwingConstants.CENTER);
        ganttLabel.setFont(Style.font(Font.BOLD, 14));

        JPanel gantt = new JPanel(new BorderLayout(0, 4));
        gantt.add(ganttLabel, BorderLayout.NORTH);
        gantt.add(ganttPanel, BorderLayout.CENTER);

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

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.add(stats, BorderLayout.NORTH);
        bottom.add(gantt, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        return bottom;
    }

    private void setRowCount(int count) {
        stopEditing();
        filling = true;
        while (model.getRowCount() < count) {
            model.addRow(new Object[] {"P" + (model.getRowCount() + 1), "", "", "", "", "", "", ""});
        }
        while (model.getRowCount() > count) {
            model.removeRow(model.getRowCount() - 1);
        }
        filling = false;
        clearResults();
    }

    private void loadSample() {
        stopEditing();
        countSpinner.setValue(sampleData.length);
        filling = true;
        for (int r = 0; r < sampleData.length; r++) {
            model.setValueAt(String.valueOf(sampleData[r][0]), r, 1);
            model.setValueAt(String.valueOf(sampleData[r][1]), r, 2);
        }
        filling = false;
        clearResults();
    }

    private void reset() {
        stopEditing();
        countSpinner.setValue(3);
        filling = true;
        for (int r = 0; r < model.getRowCount(); r++) {
            model.setValueAt("", r, 1);
            model.setValueAt("", r, 2);
        }
        filling = false;
        clearResults();
    }

    private void compute() {
        stopEditing();
        List<ProcessInfo> processes = new ArrayList<>();
        for (int r = 0; r < model.getRowCount(); r++) {
            String pid = "P" + (r + 1);
            Integer arrival = readCell(r, 1, "Arrival Time", pid);
            if (arrival == null) return;
            Integer burst = readCell(r, 2, "Burst Time", pid);
            if (burst == null) return;
            if (burst == 0) {
                error("Burst Time of " + pid + " must be greater than 0.");
                return;
            }
            processes.add(new ProcessInfo(r + 1, arrival, burst));
        }

        ScheduleResult result = scheduler.schedule(processes);

        filling = true;
        for (ProcessInfo p : result.getProcesses()) {
            int r = p.getPid() - 1;
            model.setValueAt(String.valueOf(p.getStart()), r, 3);
            model.setValueAt(String.valueOf(p.getCompletion()), r, 4);
            model.setValueAt(String.valueOf(p.getTurnaround()), r, 5);
            model.setValueAt(String.valueOf(p.getWaiting()), r, 6);
            model.setValueAt(String.valueOf(p.getResponse()), r, 7);
        }
        filling = false;

        avgWaiting.setValue(String.format("%.2f", result.getAvgWaiting()));
        avgTurnaround.setValue(String.format("%.2f", result.getAvgTurnaround()));
        avgResponse.setValue(String.format("%.2f", result.getAvgResponse()));
        utilization.setValue(String.format("%.2f%%", result.getCpuUtilization()));
        throughput.setValue(String.format("%.4f", result.getThroughput()));
        switches.setValue(String.valueOf(result.getContextSwitches()));
        ganttPanel.setSlices(result.getGantt());
    }

    private Integer readCell(int row, int col, String field, String pid) {
        Object value = model.getValueAt(row, col);
        String text = value == null ? "" : value.toString().trim();
        if (text.isEmpty()) {
            error("Please enter the " + field + " of " + pid + ".");
            return null;
        }
        int number;
        try {
            number = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            error(field + " of " + pid + " must be a whole number (no letters, symbols, or decimals).");
            return null;
        }
        if (number < 0) {
            error(field + " of " + pid + " cannot be negative.");
            return null;
        }
        if (number > MAX_TIME) {
            error(field + " of " + pid + " must not exceed " + MAX_TIME + ".");
            return null;
        }
        return number;
    }

    private void clearResults() {
        filling = true;
        for (int r = 0; r < model.getRowCount(); r++) {
            for (int c = 3; c < COLUMNS.length; c++) {
                model.setValueAt("", r, c);
            }
        }
        filling = false;
        for (StatField f : new StatField[] {avgWaiting, avgTurnaround, avgResponse, utilization, throughput, switches}) {
            f.clear();
        }
        ganttPanel.clear();
    }

    private void stopEditing() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.WARNING_MESSAGE);
    }
}
