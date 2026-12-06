# Integration Report – CPU and Disk Scheduling Simulator (3ITD)

## 1. Problems found in the original code

### 1.1 Where the four modules did not fit together

| # | Problem | Modules |
|---|---|---|
| 1 | Two different `CpuScheduler` interfaces: SRTF used `List<ProcessInfor>`, SJF used `List<ProcessInfo>`. | SJF, SRTF |
| 2 | Two different process classes: SRTF's `ProcessInfor` had a **String** PID and a remaining-time field; SJF's `ProcessInfo` had an **int** PID. | SJF, SRTF |
| 3 | Two different `GanttSlice` classes (String label vs int PID) and two `GanttChartPanel` classes with the same name. | SJF, SRTF |
| 4 | Two different `ScheduleResult` classes. SRTF's had no CPU utilization, throughput, or total time; SJF's had no context-switch count. | SJF, SRTF |
| 5 | Both CPU modules had a class named `Main`, so they could not be compiled together. | SJF, SRTF |
| 6 | SSTF was one `JFrame` class (`SSTFWindow1`) with the algorithm inside `computeSSTF()`. It had no `DiskScheduler` or `DiskResult`, so it could not plug into a menu. | SSTF |
| 7 | `ScanSimulator.java` repeated `ScanPanel`, `ScanScheduler`, `DiskScheduler`, and `DiskResult`, which also existed as separate files. Java does not allow two classes with the same name in one package, so the SCAN files did not compile together. The two `ScanPanel` versions also had different table columns. | SCAN |
| 8 | No main menu, About screen, Exit button, or executable JAR. | All |

### 1.2 Rules from the instructions that were not met

| Rule (section) | Problem | Module |
|---|---|---|
| CPU utilization and throughput are required outputs (4.2) | Not computed or shown. | SRTF |
| SSTF ties go to the lower cylinder number (4.3) | The loop used `distance < minimum`, so a tie went to whichever request came first in the input, not the lower cylinder. Example: head 50, requests 60, 40 → old code served 60 first; correct answer is 40. | SSTF |
| Keep the algorithm logic separate from the user interface (4.4) | Algorithm was inside the window class. | SSTF |
| Header comment with the owner's name (4.4) | Missing, or still `<YOUR NAME HERE>`. | All |
| Main menu grouped as CPU / Disk, with Exit and About (4.2) | Missing. | All |
| Executable JAR (4.2) | Missing. | All |
| Clear validation messages (4.2) | SSTF showed a generic "Please enter valid numbers." and its Clear button emptied the disk size field. | SSTF |

### 1.3 Documentation errors noticed while testing (for the owners to fix)

- **2.3.4 SSTF worked example:** the text says the queue has **125**, but the tables use **124**. Step II writes 14 as "53 - 41", which should be "41 - 14". Step VI writes "183 - 122 = 61", which should be "183 - 124 = 59". The final table total (208) is correct.
- **2.1.2 / 2.1.3 SRTF:** these describe `ProcessInfor`, `getPidNumber()`, and `SRTFPanel`, which were renamed or merged in the integrated code. See section 5.2.

## 2. Shared interfaces and shared classes

**CPU (`cpu` package)**

- `CpuScheduler`: `String getName()` and `ScheduleResult schedule(List<ProcessInfo>)`. Same as Aliman's version.
- `ProcessInfo`: int PID, arrival, burst, and the computed start, completion, turnaround, waiting, and response times. One `finish(firstCpuTime, completion)` method applies the project formulas, so every algorithm computes them the same way.
- `GanttSlice`: int PID, with `IDLE = -1` for idle time.
- `ScheduleResult`: averages, CPU utilization, throughput, total time, and context switches, all computed from the Gantt chart and the process list. Every CPU module uses this one class (rubric G2: metrics must be consistent across modules).
- `GanttChartPanel` and `CpuSchedulingPanel`: one shared screen used by both CPU algorithms.

**Disk (`disk` package)**

- `DiskScheduler`: `getName()`, `usesDirection()`, and `schedule(int[] requests, int head, int diskSize, boolean movingUp)`. Same as Dacanay's version, plus `usesDirection()` so the screen shows the direction box only for SCAN.
- `DiskResult`: head positions, movement per step, and an end-of-disk flag, plus the total, the average seek, and the seek sequence as text.
- `DiskInput`: shared input checks (disk size, head range, empty queue, out-of-range requests).
- `HeadPathGraph` and `DiskSchedulingPanel`: one shared screen used by both disk algorithms.

**App and UI (`app`, `ui` packages):** `Main` (entry point), `MainMenu` (menu with About and Exit; every module has a header banner, a Main Menu button, and arrow buttons to move to the previous or next algorithm), `GroupInfo` (course, section, members shown in About), `GUITheme` (white background with pastel yellow accents and the bundled Montserrat font, SIL Open Font License), and the small `ui` helpers `Style`, `Banner`, `StatField`, and `ArrowButton`. The look only changes appearance; no algorithm depends on it.

Each algorithm stays in its own class with the owner's name in the header: `SJFScheduler`, `SRTFScheduler`, `SSTFScheduler`, `ScanScheduler`.

## 3. Test results (program output vs hand computation)

All 29 checks passed (`test/SchedulerTests.java`, full output in `test-results.txt`).

| Algorithm | Input | Program result | Hand result | Match |
|---|---|---|---|---|
| SJF | P1(0,8) P2(1,4) P3(2,9) P4(3,5) | P1 0–8, P2 8–12, P4 12–17, P3 17–26; avg TAT 14.25, WT 7.75, RT 7.75; util 100%; throughput 0.1538 | same | Yes |
| SRTF | P1(0,8) P2(1,4) P3(2,2) P4(3,1) P5(4,3) P6(5,2) | P1 0–1, P2 1–2, P3 2–4, P4 4–5, P6 5–7, P2 7–10, P5 10–13, P1 13–20; avg TAT 7.33, WT 4.00, RT 1.17; util 100%; throughput 0.3; 7 switches | same (doc 2.1.4) | Yes |
| SSTF | head 53; 98, 183, 41, 122, 14, 124 | 53 → 41 → 14 → 98 → 122 → 124 → 183; total 208; avg 34.67 | total 208 (doc 2.3.4) | Yes |
| SCAN | head 53, toward lower; 98, 183, 37, 122, 14, 124, 65, 67 | 53 → 37 → 14 → 0 → 65 → 67 → 98 → 122 → 124 → 183; total 236; avg 29.50 | 16+23+14+65+2+31+24+2+59 = 236 | Yes |

Edge cases also checked: idle CPU at the start and between processes, simultaneous arrivals with equal bursts (lower PID wins), a single process, SRTF not preempting on equal remaining time, SSTF tie (lower cylinder wins), duplicate requests, a request equal to the head position, SCAN with the head at cylinder 0, SCAN with no requests ahead, 12 processes, 22 requests, and rejected inputs (out of range, empty queue, disk size 0).

The SJF numbers used in doc 2.1.6 (Tests 1–3) were also confirmed with the integrated `SJFScheduler`.

**Still to do:** replace the Load Sample Data sets in `MainMenu.java` with the facilitator's practice problem sets when they are released, and rerun the tests on them for Appendix C.

## 4. Building the JAR

See `README.md`. Short version:

```
mkdir out
javac --release 8 -d out src/app/*.java src/cpu/*.java src/disk/*.java
jar cfe SchedulingSimulator.jar app.Main -C out .
java -jar SchedulingSimulator.jar
```

## 5. Changes made to each member's code

Comments were trimmed across all files: each algorithm class keeps a header with its owner's name and section (4.4), and short comments remain only on the non-trivial logic (tie-breaking, idle CPU, preemption, SCAN's sweep, metric formulas).

### 5.1 SJF – Aliman, Fathima Nicole P.

- **Algorithm (`SJFScheduler`):** logic unchanged. Added the package line and the owner's name.
- `ProcessInfo`: removed the unused `priority` field (no priority algorithm in this group). Added `getStart()` so the results table can show the start time.
- `ScheduleResult`: unchanged formulas. Added the context-switch count (from SRTF).
- `SJFPanel` became the shared `CpuSchedulingPanel`. The user picks the number of processes (1 to 20) and types the arrival and burst times directly into the table. Compute fills in the start, completion, turnaround, waiting, and response times, and the averages, CPU utilization, throughput, and context switches appear in labelled boxes under the table. Validation messages name the exact process and field (for example, "Burst Time of P3 must be greater than 0.").
- `GanttChartPanel`: unchanged except the colour index uses `Math.floorMod`.
- `Main` was replaced by `app.Main` and `MainMenu`.

### 5.2 SRTF – Fink, Ellaline A.

- **Algorithm (`SRTFScheduler`):** the same one-time-unit loop, ready-list rebuild, tie-break order, idle handling, and Gantt merging. Changed to fit the shared classes:
  - PIDs are now whole numbers (`int`), so `getPidNumber()` is no longer needed. The tie-break compares the PID directly.
  - Remaining time and first start time moved from `ProcessInfor` into a small private class `RunState` inside `SRTFScheduler`. The comparator `PRIORITY` now sorts `RunState` objects (remaining time, then arrival, then PID).
  - When a process finishes, it calls `ProcessInfo.finish(firstStart, time)`, so the formulas live in one place.
  - The context-switch count moved to `ScheduleResult`. It is counted the same way (each change to a different process, ignoring idle), and it still gives 7 for the worked example.
- `ProcessInfor`, `GanttSlice`, `ScheduleResult`, `GanttChartPanel`, `CpuScheduler`, `SRTFPanel`, and `Main` were replaced by the shared versions.
- Now shows CPU utilization and throughput (required by 4.2).
- **Doc updates needed:** in 2.1.2, `SCHEDULE` now returns `ScheduleResult(gantt, processes)` and counts context switches there. In 2.1.3, describe `ProcessInfo` (int PID), `RunState`, and `CpuSchedulingPanel` instead of `ProcessInfor`, `getPidNumber()`, and `SRTFPanel`. Retake Figure 2 (the program screenshot) from the integrated program.

### 5.3 SSTF – Alcantara, Nicole S.

- **Algorithm (`SSTFScheduler`):** moved out of `SSTFWindow1.computeSSTF()` into its own class. It keeps the same `accessed[]` array approach, so duplicates are still tracked by index.
- **Bug fix:** a tie now goes to the lower cylinder number (`distance == minimum && requests[j] < requests[index]`), as section 4.3 requires.
- Uses the shared `DiskResult` and `DiskInput` instead of building a text report.
- The screen is now the shared `DiskSchedulingPanel` (step table with the columns Step, Current Head, Next Request, Distance Moved, Note, as in Alcantara's original output; plus the seek sequence and totals). The graph keeps the red path with a distance on each step, from Alcantara's `GraphPanel`.
- Reset now restores the disk size to 200 instead of clearing it.
- **Doc update needed:** add the tie-break rule under 2.3.3 "Tie-Break Handling", which is currently empty.

### 5.4 SCAN – Dacanay, Rogelio Jr. E.

- **Algorithm (`ScanScheduler`):** logic unchanged. The step comments are shortened to one line each. Input checks moved to the shared `DiskInput` with the same messages. Added the owner's name.
- Removed the duplicate classes in `ScanSimulator.java`. One version of each class is kept.
- `ScanPanel` became the shared `DiskSchedulingPanel`. `PathGraph` became `HeadPathGraph`: same hollow end-of-disk marker and label spacing, and it now also marks the start head.
- `DiskResult`: added `getSeekSequence()`, which returns the sequence as text.
- `ScanMain` and `ScanSimulator` were replaced by `app.Main` and `MainMenu`.
