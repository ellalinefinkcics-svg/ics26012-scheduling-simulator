package cpu;

import java.util.List;

public class ScheduleResult {
    private final List<GanttSlice> gantt;
    private final List<ProcessInfo> processes;
    private final double avgWaiting;
    private final double avgTurnaround;
    private final double avgResponse;
    private final double cpuUtilization;
    private final double throughput;
    private final int totalTime;
    private final int contextSwitches;

    public ScheduleResult(List<GanttSlice> gantt, List<ProcessInfo> processes) {
        this.gantt = gantt;
        this.processes = processes;

        int n = processes.size();
        int sumW = 0, sumT = 0, sumR = 0, lastCompletion = 0;
        for (ProcessInfo p : processes) {
            sumW += p.getWaiting();
            sumT += p.getTurnaround();
            sumR += p.getResponse();
            lastCompletion = Math.max(lastCompletion, p.getCompletion());
        }

        int busy = 0;
        int switches = 0;
        int lastPid = GanttSlice.IDLE;
        for (GanttSlice s : gantt) {
            if (s.isIdle()) continue;
            busy += s.getEnd() - s.getStart();

            // a context switch is counted whenever the CPU changes to another process
            if (lastPid != GanttSlice.IDLE && lastPid != s.getPid()) switches++;
            lastPid = s.getPid();
        }

        this.totalTime = lastCompletion;
        this.avgWaiting = n == 0 ? 0 : (double) sumW / n;
        this.avgTurnaround = n == 0 ? 0 : (double) sumT / n;
        this.avgResponse = n == 0 ? 0 : (double) sumR / n;

        // utilization = busy time / total time x 100, throughput = processes / total time
        this.cpuUtilization = totalTime == 0 ? 0 : (double) busy / totalTime * 100.0;
        this.throughput = totalTime == 0 ? 0 : (double) n / totalTime;
        this.contextSwitches = switches;
    }

    public List<GanttSlice> getGantt() { return gantt; }
    public List<ProcessInfo> getProcesses() { return processes; }
    public double getAvgWaiting() { return avgWaiting; }
    public double getAvgTurnaround() { return avgTurnaround; }
    public double getAvgResponse() { return avgResponse; }
    public double getCpuUtilization() { return cpuUtilization; }
    public double getThroughput() { return throughput; }
    public int getTotalTime() { return totalTime; }
    public int getContextSwitches() { return contextSwitches; }
}
