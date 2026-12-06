# CPU and Disk Scheduling Simulator

Repository: https://github.com/ellalinefinkcics-svg/ics26012-scheduling-simulator

ICS26012 – Operating Systems · 3ITD

Implements four scheduling algorithms in one Java Swing program:

| Category | Algorithm | Owner | Main class |
|---|---|---|---|
| CPU (non-preemptive) | Shortest Job First (SJF) | Aliman, Fathima Nicole P. | `cpu/SJFScheduler.java` |
| CPU (preemptive) | Shortest Remaining Time First (SRTF) | Fink, Ellaline A. | `cpu/SRTFScheduler.java` |
| Disk | Shortest Seek Time First (SSTF) | Alcantara, Nicole S. | `disk/SSTFScheduler.java` |
| Disk | SCAN | Dacanay, Rogelio Jr. E. | `disk/ScanScheduler.java` |

## Requirements

- Java 8 or newer (JDK or JRE). The JAR is compiled for Java 8, so it runs on any newer version too.
- No other libraries, no database, no internet connection.
- The Montserrat font is bundled inside the program (SIL Open Font License, see `src/app/fonts/OFL.txt`),
  so it does not need to be installed. In Eclipse, keep the `fonts` folder inside `src/app`.

## How to run

Double-click `SchedulingSimulator.jar`, or open a terminal in this folder and run:

```
java -jar SchedulingSimulator.jar
```

## How to build from source

From this folder:

```
mkdir out
javac --release 8 -d out src/app/*.java src/cpu/*.java src/disk/*.java src/ui/*.java
jar cfe SchedulingSimulator.jar app.Main -C out . -C src app/fonts
```

On older JDKs (8) without `--release`, use `-source 8 -target 8` instead.

## How to run the tests

```
mkdir test-out
javac -cp out -d test-out test/SchedulerTests.java
java -cp out:test-out SchedulerTests
```

On Windows, use `;` instead of `:` in the class path (`out;test-out`).
The tests check each algorithm against hand-computed answers, including edge cases
(idle CPU, ties, simultaneous arrivals, a single process, duplicates, head at a boundary).

## Project structure

```
src/
  app/    Main (entry point), MainMenu (menu, About, Exit, navigation), GroupInfo (names shown in About),
          GUITheme (colours and fonts), fonts/ (bundled Montserrat font + licence)
  ui/     Style (colours, font), Banner (header band), StatField (labelled result box), ArrowButton
  cpu/    CpuScheduler (shared interface), ProcessInfo, GanttSlice, ScheduleResult,
          GanttChartPanel, CpuSchedulingPanel (shared screen), SJFScheduler, SRTFScheduler
  disk/   DiskScheduler (shared interface), DiskResult, DiskInput (validation),
          HeadPathGraph, DiskSchedulingPanel (shared screen), SSTFScheduler, ScanScheduler
test/
  SchedulerTests.java   automated checks against hand-computed answers
```

The algorithm classes contain no interface code, so each one can be tested on its own.

## Conventions followed (project section 4.3)

- Time starts at 0 in whole units. Idle CPU time is shown in the Gantt chart. Context-switch time is 0.
- CPU ties: earlier arrival first, then lower PID.
- SRTF preempts only if the new process's remaining time is strictly less.
- Turnaround = Completion − Arrival; Waiting = Turnaround − Burst; Response = First CPU time − Arrival;
  Utilization = busy time ÷ total time × 100; Throughput = processes ÷ total time.
- Cylinders run from 0 to N−1 (default N = 200). Head movement is the sum of absolute
  differences between successive positions, starting from the initial head.
- SSTF ties go to the lower cylinder. Duplicate requests are served one after another.
- SCAN travels to the physical end of the disk before reversing.
