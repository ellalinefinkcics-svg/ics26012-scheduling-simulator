package cpu;

import java.util.ArrayList;
import java.util.List;

// Shortest Job First (Non-Preemptive)
// Owner: Aliman, Fathima Nicole P.
// Section: 3ITD
public class SJFScheduler implements CpuScheduler {
    @Override
    public String getName() {
        return "Shortest Job First (Non-Preemptive)";
    }

    @Override
    public ScheduleResult schedule(List<ProcessInfo> input) {
        if (input == null || input.isEmpty()) {
            throw new IllegalArgumentException("At least one process is required.");
        }

        List<ProcessInfo> all = new ArrayList<>();
        List<ProcessInfo> remaining = new ArrayList<>();
        for (ProcessInfo p : input) {
            ProcessInfo copy = p.copyInputs();
            all.add(copy);
            remaining.add(copy);
        }

        List<GanttSlice> gantt = new ArrayList<>();
        int time = 0;

        while (!remaining.isEmpty()) {
            ProcessInfo next = pickShortestReady(remaining, time);

            // nothing has arrived yet, so the CPU stays idle until the next arrival
            if (next == null) {
                int nextArrival = earliestArrival(remaining);
                gantt.add(new GanttSlice(GanttSlice.IDLE, time, nextArrival));
                time = nextArrival;
                continue;
            }

            int start = time;
            int end = start + next.getBurst();
            next.finish(start, end);
            gantt.add(new GanttSlice(next.getPid(), start, end));
            time = end;
            remaining.remove(next);
        }

        all.sort((a, b) -> Integer.compare(a.getPid(), b.getPid()));
        return new ScheduleResult(gantt, all);
    }

    private ProcessInfo pickShortestReady(List<ProcessInfo> remaining, int time) {
        ProcessInfo best = null;
        for (ProcessInfo p : remaining) {
            if (p.getArrival() > time) continue;
            if (best == null || isBetter(p, best)) best = p;
        }
        return best;
    }

    // shorter burst first; on a tie, earlier arrival, then lower PID
    private boolean isBetter(ProcessInfo candidate, ProcessInfo current) {
        if (candidate.getBurst() != current.getBurst())
            return candidate.getBurst() < current.getBurst();
        if (candidate.getArrival() != current.getArrival())
            return candidate.getArrival() < current.getArrival();
        return candidate.getPid() < current.getPid();
    }

    private int earliestArrival(List<ProcessInfo> remaining) {
        int min = Integer.MAX_VALUE;
        for (ProcessInfo p : remaining) min = Math.min(min, p.getArrival());
        return min;
    }
}
