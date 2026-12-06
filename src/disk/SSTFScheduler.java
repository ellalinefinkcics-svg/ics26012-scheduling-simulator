package disk;

// Shortest Seek Time First (SSTF)
// Owner: Alcantara, Nicole S.
// Section: 3ITD
public class SSTFScheduler implements DiskScheduler {
    @Override
    public String getName() {
        return "Shortest Seek Time First (SSTF)";
    }

    @Override
    public boolean usesDirection() {
        return false;
    }

    @Override
    public DiskResult schedule(int[] requests, int head, int diskSize, boolean movingUp) {
        DiskInput.check(requests, head, diskSize);

        boolean[] accessed = new boolean[requests.length];
        DiskResult result = new DiskResult(head, requests.length);
        int currentHead = head;

        for (int step = 0; step < requests.length; step++) {
            int minimum = Integer.MAX_VALUE;
            int index = -1;

            for (int j = 0; j < requests.length; j++) {
                if (accessed[j]) continue;
                int distance = Math.abs(requests[j] - currentHead);

                // closest request wins; on a tie, the lower cylinder wins
                if (distance < minimum
                        || (distance == minimum && requests[j] < requests[index])) {
                    minimum = distance;
                    index = j;
                }
            }

            accessed[index] = true;
            currentHead = requests[index];
            result.addStep(currentHead, true);
        }
        return result;
    }
}
