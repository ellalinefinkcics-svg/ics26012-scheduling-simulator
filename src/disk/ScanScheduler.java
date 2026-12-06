package disk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// SCAN (Elevator) Disk Scheduling
// Owner: Dacanay, Rogelio Jr. E.
// Section: 3ITD
public class ScanScheduler implements DiskScheduler {
    @Override
    public String getName() {
        return "SCAN";
    }

    @Override
    public boolean usesDirection() {
        return true;
    }

    @Override
    public DiskResult schedule(int[] requests, int head, int diskSize, boolean movingUp) {
        DiskInput.check(requests, head, diskSize);

        // split the requests into the ones ahead of the head and the ones behind it
        List<Integer> ahead = new ArrayList<>();
        List<Integer> behind = new ArrayList<>();
        for (int cylinder : requests) {
            if (movingUp) {
                if (cylinder >= head) {
                    ahead.add(cylinder);
                } else {
                    behind.add(cylinder);
                }
            } else {
                if (cylinder <= head) {
                    ahead.add(cylinder);
                } else {
                    behind.add(cylinder);
                }
            }
        }

        // sort each group in the order the head will reach them
        if (movingUp) {
            Collections.sort(ahead);
            Collections.sort(behind, Collections.reverseOrder());
        } else {
            Collections.sort(ahead, Collections.reverseOrder());
            Collections.sort(behind);
        }

        DiskResult result = new DiskResult(head, requests.length);

        for (int cylinder : ahead) {
            result.addStep(cylinder, true);
        }

        // SCAN goes all the way to the end of the disk before turning back
        int endOfDisk = movingUp ? diskSize - 1 : 0;
        if (result.getCurrentPosition() != endOfDisk) {
            result.addStep(endOfDisk, false);
        }

        for (int cylinder : behind) {
            result.addStep(cylinder, true);
        }

        return result;
    }
}
