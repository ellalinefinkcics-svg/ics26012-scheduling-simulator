package cpu;

import java.util.List;

public interface CpuScheduler {
    String getName();

    ScheduleResult schedule(List<ProcessInfo> processes);
}
