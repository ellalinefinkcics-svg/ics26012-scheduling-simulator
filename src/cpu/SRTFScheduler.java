package cpu;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Shortest Remaining Time First (Preemptive)
// Owner: Fink, Ellaline A.
// Section: 3ITD
public class SRTFScheduler implements CpuScheduler {
    private static class RunState {
        final ProcessInfo process;
        int remaining;
        int firstStart = -1;

        RunState(ProcessInfo process) {
            this.process = process;
            this.remaining = process.getBurst();
        }
    }

    // order of the ready list: remaining time, then arrival time, then PID
    private static final Comparator<RunState> PRIORITY =
            Comparator.comparingInt((RunState r) -> r.remaining)
                      .thenComparingInt(r -> r.process.getArrival())
                      .thenComparingInt(r -> r.process.getPid());

    @Override
    public String getName() {
        return "Shortest Remaining Time First (SRTF)";
    }

    @Override
    public ScheduleResult schedule(List<ProcessInfo> input) {
        if (input == null || input.isEmpty()) {
            throw new IllegalArgumentException("At least one process is required.");
        }

        List<ProcessInfo> all = new ArrayList<>();
        List<RunState> states = new ArrayList<>();
        for (ProcessInfo p : input) {
            ProcessInfo copy = p.copyInputs();
            all.add(copy);
            states.add(new RunState(copy));
        }

        List<GanttSlice> gantt = new ArrayList<>();
        int time = 0;
        int completed = 0;

        // the scheduler moves one time unit at a time
        while (completed < states.size()) {
            List<RunState> ready = new ArrayList<>();
            for (RunState r : states) {
                if (r.process.getArrival() <= time && r.remaining > 0) {
                    ready.add(r);
                }
            }

            if (ready.isEmpty()) {
                addToGantt(gantt, GanttSlice.IDLE, time);
                time++;
                continue;
            }

            // a running process is only replaced by one with strictly less time left,
            // because on a tie it wins the earlier-arrival rule
            ready.sort(PRIORITY);
            RunState current = ready.get(0);

            if (current.firstStart == -1) {
                current.firstStart = time;
            }

            addToGantt(gantt, current.process.getPid(), time);
            current.remaining--;
            time++;

            if (current.remaining == 0) {
                current.process.finish(current.firstStart, time);
                completed++;
            }
        }

        all.sort((a, b) -> Integer.compare(a.getPid(), b.getPid()));
        return new ScheduleResult(gantt, all);
    }

    // extends the last block if the same process keeps running
    private void addToGantt(List<GanttSlice> gantt, int pid, int time) {
        if (!gantt.isEmpty()) {
            GanttSlice last = gantt.get(gantt.size() - 1);
            if (last.getPid() == pid && last.getEnd() == time) {
                gantt.set(gantt.size() - 1, new GanttSlice(pid, last.getStart(), time + 1));
                return;
            }
        }
        gantt.add(new GanttSlice(pid, time, time + 1));
    }
}
