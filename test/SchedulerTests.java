import cpu.CpuScheduler;
import cpu.GanttSlice;
import cpu.ProcessInfo;
import cpu.SJFScheduler;
import cpu.SRTFScheduler;
import cpu.ScheduleResult;
import disk.DiskResult;
import disk.DiskScheduler;
import disk.SSTFScheduler;
import disk.ScanScheduler;
import java.util.ArrayList;
import java.util.List;

/**
 * Checks every algorithm against hand-computed answers (sample data and edge cases).
 * Run: java -cp out:test-out SchedulerTests
 * Not part of the JAR. Use the printed results for Appendix C (Test Log).
 */
public class SchedulerTests {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) {
        CpuScheduler sjf = new SJFScheduler();
        CpuScheduler srtf = new SRTFScheduler();
        DiskScheduler sstf = new SSTFScheduler();
        DiskScheduler scan = new ScanScheduler();

        System.out.println("=== CPU: sample data ===");
        cpu("SJF sample", sjf, new int[][] {{1,0,8},{2,1,4},{3,2,9},{4,3,5}},
            "P1 [0-8], P2 [8-12], P4 [12-17], P3 [17-26]", 14.25, 7.75, 7.75, 100.0, 4.0/26, 3);
        cpu("SRTF sample (doc 2.1.4)", srtf, new int[][] {{1,0,8},{2,1,4},{3,2,2},{4,3,1},{5,4,3},{6,5,2}},
            "P1 [0-1], P2 [1-2], P3 [2-4], P4 [4-5], P6 [5-7], P2 [7-10], P5 [10-13], P1 [13-20]",
            44.0/6, 4.0, 7.0/6, 100.0, 0.3, 7);

        System.out.println("=== CPU: edge cases ===");
        cpu("SRTF idle CPU", srtf, new int[][] {{1,3,2},{2,8,1}},
            "Idle [0-3], P1 [3-5], Idle [5-8], P2 [8-9]", 1.5, 0.0, 0.0, 300.0/9, 2.0/9, 1);
        cpu("SJF idle CPU", sjf, new int[][] {{1,3,2},{2,8,1}},
            "Idle [0-3], P1 [3-5], Idle [5-8], P2 [8-9]", 1.5, 0.0, 0.0, 300.0/9, 2.0/9, 1);
        cpu("SJF simultaneous arrival tie -> lower PID", sjf, new int[][] {{2,0,3},{1,0,3}},
            "P1 [0-3], P2 [3-6]", 4.5, 1.5, 1.5, 100.0, 2.0/6, 1);
        cpu("SRTF simultaneous arrival tie -> lower PID", srtf, new int[][] {{2,0,3},{1,0,3}},
            "P1 [0-3], P2 [3-6]", 4.5, 1.5, 1.5, 100.0, 2.0/6, 1);
        cpu("SRTF single process", srtf, new int[][] {{1,0,5}},
            "P1 [0-5]", 5.0, 0.0, 0.0, 100.0, 0.2, 0);
        cpu("SRTF no preempt on equal remaining", srtf, new int[][] {{1,0,3},{2,1,2}},
            "P1 [0-3], P2 [3-5]", 3.5, 1.0, 1.0, 100.0, 0.4, 1);

        System.out.println("=== CPU: performance tests used in doc 2.1.6 ===");
        int[][] t2 = {{1,0,6},{2,0,8},{3,0,7},{4,0,3}};
        int[][] t3 = {{1,0,10},{2,1,2},{3,2,2},{4,3,1},{5,4,1}};
        int[][] t1 = {{1,0,8},{2,1,4},{3,2,2},{4,3,1},{5,4,3},{6,5,2}};
        cpuAvg("Test 1 SJF", sjf, t1, 62.0/6, 7.0, 7.0, 5);
        cpuAvg("Test 2 SRTF", srtf, t2, 13.0, 7.0, 7.0, 3);
        cpuAvg("Test 2 SJF", sjf, t2, 13.0, 7.0, 7.0, 3);
        cpuAvg("Test 3 SRTF", srtf, t3, 5.0, 1.8, 0.6, 5);
        cpuAvg("Test 3 SJF", sjf, t3, 10.6, 7.4, 7.4, 4);

        System.out.println("=== CPU: 10+ processes ===");
        int[][] ten = new int[12][];
        for (int i = 0; i < 12; i++) ten[i] = new int[] {i + 1, i, (i * 7) % 5 + 1};
        check("SJF runs 12 processes", sjf.schedule(list(ten)).getProcesses().size() == 12);
        check("SRTF runs 12 processes", srtf.schedule(list(ten)).getProcesses().size() == 12);

        System.out.println("=== Disk: sample data ===");
        disk("SSTF sample (doc 2.3.4)", sstf, new int[] {98,183,41,122,14,124}, 53, 200, false,
             "53 -> 41 -> 14 -> 98 -> 122 -> 124 -> 183", 208, 208.0/6);
        disk("SCAN sample (toward lower)", scan, new int[] {98,183,37,122,14,124,65,67}, 53, 200, false,
             "53 -> 37 -> 14 -> 0 -> 65 -> 67 -> 98 -> 122 -> 124 -> 183", 236, 29.5);

        System.out.println("=== Disk: edge cases ===");
        disk("SSTF tie -> lower cylinder", sstf, new int[] {60,40}, 50, 200, false,
             "50 -> 40 -> 60", 30, 15.0);
        disk("SSTF duplicates served together", sstf, new int[] {60,10,60}, 50, 200, false,
             "50 -> 60 -> 60 -> 10", 60, 20.0);
        disk("SSTF head equals a request", sstf, new int[] {50,80}, 50, 200, false,
             "50 -> 50 -> 80", 30, 15.0);
        disk("SCAN head at boundary 0 moving down", scan, new int[] {10,20}, 0, 200, false,
             "0 -> 10 -> 20", 20, 10.0);
        disk("SCAN no requests ahead (moving up)", scan, new int[] {10,20}, 150, 200, true,
             "150 -> 199 -> 20 -> 10", 238, 119.0);
        disk("SCAN duplicates and head-equal request", scan, new int[] {50,70,50}, 50, 200, true,
             "50 -> 50 -> 50 -> 70 -> 199", 149, 149.0/3);

        System.out.println("=== Disk: 20+ requests and validation ===");
        int[] twenty = new int[22];
        for (int i = 0; i < 22; i++) twenty[i] = (i * 37) % 200;
        check("SSTF runs 22 requests", sstf.schedule(twenty, 100, 200, true).getStepCount() == 22);
        check("SCAN runs 22 requests", scan.schedule(twenty, 100, 200, true).getStepCount() >= 22);
        rejects("Request out of range", sstf, new int[] {250}, 50, 200);
        rejects("Head out of range", scan, new int[] {10}, 200, 200);
        rejects("Empty request queue", sstf, new int[] {}, 50, 200);
        rejects("Disk size 0", scan, new int[] {0}, 0, 0);

        System.out.println();
        System.out.println("PASSED: " + passed + "   FAILED: " + failed);
        if (failed > 0) System.exit(1);
    }

    // ---------- helpers ----------

    private static List<ProcessInfo> list(int[][] rows) {
        List<ProcessInfo> l = new ArrayList<>();
        for (int[] r : rows) l.add(new ProcessInfo(r[0], r[1], r[2]));
        return l;
    }

    private static String gantt(ScheduleResult r) {
        StringBuilder sb = new StringBuilder();
        for (GanttSlice s : r.getGantt()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(s);
        }
        return sb.toString();
    }

    private static void cpu(String name, CpuScheduler s, int[][] rows, String expGantt,
                            double tat, double wt, double rt, double util, double thr, int cs) {
        ScheduleResult r = s.schedule(list(rows));
        String g = gantt(r);
        boolean ok = g.equals(expGantt) && near(r.getAvgTurnaround(), tat) && near(r.getAvgWaiting(), wt)
                && near(r.getAvgResponse(), rt) && near(r.getCpuUtilization(), util)
                && near(r.getThroughput(), thr) && r.getContextSwitches() == cs;
        report(name, ok, String.format("%s | TAT %.2f WT %.2f RT %.2f | Util %.2f%% Thr %.4f | CS %d",
                g, r.getAvgTurnaround(), r.getAvgWaiting(), r.getAvgResponse(),
                r.getCpuUtilization(), r.getThroughput(), r.getContextSwitches()));
    }

    private static void cpuAvg(String name, CpuScheduler s, int[][] rows,
                               double tat, double wt, double rt, int cs) {
        ScheduleResult r = s.schedule(list(rows));
        boolean ok = near(r.getAvgTurnaround(), tat) && near(r.getAvgWaiting(), wt)
                && near(r.getAvgResponse(), rt) && r.getContextSwitches() == cs;
        report(name, ok, String.format("TAT %.2f WT %.2f RT %.2f CS %d", r.getAvgTurnaround(),
                r.getAvgWaiting(), r.getAvgResponse(), r.getContextSwitches()));
    }

    private static void disk(String name, DiskScheduler s, int[] req, int head, int size, boolean up,
                             String expSeq, int expTotal, double expAvg) {
        DiskResult r = s.schedule(req, head, size, up);
        boolean ok = r.getSeekSequence().equals(expSeq) && r.getTotalMovement() == expTotal
                && near(r.getAverageSeek(), expAvg);
        report(name, ok, String.format("%s | total %d | avg %.2f", r.getSeekSequence(),
                r.getTotalMovement(), r.getAverageSeek()));
    }

    private static void rejects(String name, DiskScheduler s, int[] req, int head, int size) {
        try {
            s.schedule(req, head, size, true);
            report(name + " is rejected", false, "no error");
        } catch (IllegalArgumentException ex) {
            report(name + " is rejected", true, "\"" + ex.getMessage() + "\"");
        }
    }

    private static void check(String name, boolean ok) {
        report(name, ok, "");
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 0.005;
    }

    private static void report(String name, boolean ok, String detail) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "[PASS] " : "[FAIL] ") + name + (detail.isEmpty() ? "" : "  ->  " + detail));
    }
}
