package cpu;

public class ProcessInfo {
    private final int pid;
    private final int arrival;
    private final int burst;

    private int firstStart = -1;
    private int completion;
    private int turnaround;
    private int waiting;
    private int response;

    public ProcessInfo(int pid, int arrival, int burst) {
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
    }

    public ProcessInfo copyInputs() {
        return new ProcessInfo(pid, arrival, burst);
    }

    public void finish(int firstCpuTime, int completionTime) {
        this.firstStart = firstCpuTime;
        this.completion = completionTime;
        // TAT = CT - AT, WT = TAT - BT, RT = first CPU time - AT
        this.turnaround = completion - arrival;
        this.waiting = turnaround - burst;
        this.response = firstStart - arrival;
    }

    public int getPid() { return pid; }
    public int getArrival() { return arrival; }
    public int getBurst() { return burst; }
    public int getStart() { return firstStart; }
    public int getCompletion() { return completion; }
    public int getTurnaround() { return turnaround; }
    public int getWaiting() { return waiting; }
    public int getResponse() { return response; }
}
