package app;

import cpu.CpuSchedulingPanel;
import cpu.SJFScheduler;
import cpu.SRTFScheduler;
import disk.DiskSchedulingPanel;
import disk.SSTFScheduler;
import disk.ScanScheduler;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import ui.ArrowButton;
import ui.Banner;
import ui.Style;

public class MainMenu extends JFrame {
    private static final String MENU = "menu";

    private static final int[][] SJF_SAMPLE = {{0, 8}, {1, 4}, {2, 9}, {3, 5}};
    private static final int[][] SRTF_SAMPLE = {{0, 8}, {1, 4}, {2, 2}, {3, 1}, {4, 3}, {5, 2}};
    private static final String SSTF_SAMPLE = "98, 183, 41, 122, 14, 124";
    private static final String SCAN_SAMPLE = "98, 183, 37, 122, 14, 124, 65, 67";

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final List<String> order = new ArrayList<>();
    private final List<String> titles = new ArrayList<>();

    public MainMenu() {
        super("CPU and Disk Scheduling Simulator - " + GroupInfo.SECTION);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        content.add(buildMenu(), MENU);
        register("sjf", "Shortest Job First (SJF)");
        register("srtf", "Shortest Remaining Time First (SRTF)");
        register("sstf", "Shortest Seek Time First (SSTF)");
        register("scan", "SCAN");

        addModule("sjf", "CPU Scheduling Simulator", "Non-Preemptive Scheduling",
                new CpuSchedulingPanel(new SJFScheduler(), "SJF", SJF_SAMPLE));
        addModule("srtf", "CPU Scheduling Simulator", "Preemptive Scheduling",
                new CpuSchedulingPanel(new SRTFScheduler(), "SRTF", SRTF_SAMPLE));
        addModule("sstf", "Disk Scheduling Simulator", "Seek Time Scheduling",
                new DiskSchedulingPanel(new SSTFScheduler(), "SSTF", SSTF_SAMPLE, 53, 200, false));
        addModule("scan", "Disk Scheduling Simulator", "Elevator Scheduling",
                new DiskSchedulingPanel(new ScanScheduler(), "SCAN", SCAN_SAMPLE, 53, 200, false));

        setContentPane(content);
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 680));
        setLocationRelativeTo(null);
    }

    private void register(String card, String title) {
        order.add(card);
        titles.add(title);
    }

    private JPanel buildMenu() {
        JPanel cpu = new JPanel(new GridLayout(0, 1, 8, 8));
        cpu.setBorder(centeredTitle("CPU Scheduling"));
        cpu.add(menuButton("Shortest Job First (SJF)", "sjf"));
        cpu.add(menuButton("Shortest Remaining Time First (SRTF)", "srtf"));

        JPanel disk = new JPanel(new GridLayout(0, 1, 8, 8));
        disk.setBorder(centeredTitle("Disk Scheduling"));
        disk.add(menuButton("Shortest Seek Time First (SSTF)", "sstf"));
        disk.add(menuButton("SCAN", "scan"));

        JButton about = new JButton("About");
        about.addActionListener(e -> showAbout());
        JButton exit = new JButton("Exit");
        exit.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this, "Exit the simulator?", "Exit", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) System.exit(0);
        });
        JPanel other = new JPanel(new GridLayout(1, 2, 8, 8));
        other.add(about);
        other.add(exit);

        JPanel groups = new JPanel(new GridLayout(0, 1, 12, 12));
        groups.add(cpu);
        groups.add(disk);

        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        groups.setMaximumSize(new Dimension(460, 300));
        groups.setPreferredSize(new Dimension(460, 300));
        other.setMaximumSize(new Dimension(460, 40));
        other.setPreferredSize(new Dimension(460, 40));
        groups.setAlignmentX(0.5f);
        other.setAlignmentX(0.5f);
        column.add(groups);
        column.add(javax.swing.Box.createVerticalStrut(14));
        column.add(other);

        JPanel body = new JPanel(new GridBagLayout());
        body.add(column);

        JPanel menu = new JPanel(new BorderLayout());
        menu.add(new Banner("CPU and Disk Scheduling Simulator",
                GroupInfo.COURSE + "  ·  " + GroupInfo.SECTION), BorderLayout.NORTH);
        menu.add(body, BorderLayout.CENTER);
        return menu;
    }

    private static TitledBorder centeredTitle(String title) {
        return BorderFactory.createTitledBorder(UIManager.getBorder("TitledBorder.border"), title,
                TitledBorder.CENTER, TitledBorder.DEFAULT_POSITION);
    }

    private JButton menuButton(String text, String card) {
        JButton button = new JButton(text);
        button.setFont(Style.font(Font.PLAIN, 15));
        button.setBackground(Style.YELLOW);
        button.setFocusPainted(false);
        button.addActionListener(e -> cards.show(content, card));
        return button;
    }

    private void addModule(String card, String title, String subtitle, JPanel module) {
        int index = order.indexOf(card);

        ArrowButton previous = new ArrowButton(true, index > 0 ? "Previous: " + titles.get(index - 1) : "");
        ArrowButton next = new ArrowButton(false,
                index < order.size() - 1 ? "Next: " + titles.get(index + 1) : "");
        previous.setVisible(index > 0);
        next.setVisible(index < order.size() - 1);
        if (index > 0) previous.addActionListener(e -> cards.show(content, order.get(index - 1)));
        if (index < order.size() - 1) next.addActionListener(e -> cards.show(content, order.get(index + 1)));

        JButton menuButton = new JButton("Main Menu");
        menuButton.addActionListener(e -> cards.show(content, MENU));
        JPanel middle = new JPanel(new FlowLayout(FlowLayout.CENTER));
        middle.add(menuButton);

        JPanel nav = new JPanel(new BorderLayout());
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Style.LINE),
                BorderFactory.createEmptyBorder(4, 14, 6, 14)));
        nav.add(previous, BorderLayout.WEST);
        nav.add(middle, BorderLayout.CENTER);
        nav.add(next, BorderLayout.EAST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(new Banner(title, subtitle), BorderLayout.NORTH);
        wrapper.add(module, BorderLayout.CENTER);
        wrapper.add(nav, BorderLayout.SOUTH);
        content.add(wrapper, card);
    }

    private void showAbout() {
        StringBuilder html = new StringBuilder("<html><h2>CPU and Disk Scheduling Simulator</h2>");
        html.append(GroupInfo.COURSE).append("<br>Section: ").append(GroupInfo.SECTION)
            .append("<br>Facilitator: ").append(GroupInfo.FACILITATOR)
            .append("<br><br><table border='1' cellpadding='4'>")
            .append("<tr><th>Member</th><th>Algorithm</th></tr>");
        for (String[] m : GroupInfo.MEMBERS) {
            html.append("<tr><td>").append(m[0]).append("</td><td>").append(m[1]).append("</td></tr>");
        }
        html.append("</table></html>");
        JOptionPane.showMessageDialog(this, html.toString(), "About", JOptionPane.INFORMATION_MESSAGE);
    }
}
