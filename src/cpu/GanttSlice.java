package cpu;

public class GanttSlice {
    public static final int IDLE = -1;

    private final int pid;
    private final int start;
    private final int end;

    public GanttSlice(int pid, int start, int end) {
        this.pid = pid;
        this.start = start;
        this.end = end;
    }

    public int getPid() { return pid; }
    public int getStart() { return start; }
    public int getEnd() { return end; }
    public boolean isIdle() { return pid == IDLE; }

    public String getLabel() {
        return isIdle() ? "Idle" : "P" + pid;
    }

    @Override
    public String toString() {
        return getLabel() + " [" + start + "-" + end + "]";
    }
}
