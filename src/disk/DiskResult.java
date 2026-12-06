package disk;

import java.util.ArrayList;
import java.util.List;

public class DiskResult {
    private final int startHead;
    private final int requestCount;

    private final List<Integer> positions = new ArrayList<>();
    private final List<Integer> movements = new ArrayList<>();
    private final List<Boolean> servedFlags = new ArrayList<>();
    private int totalMovement = 0;

    public DiskResult(int startHead, int requestCount) {
        this.startHead = startHead;
        this.requestCount = requestCount;
    }

    public void addStep(int cylinder, boolean isRequest) {
        int move = Math.abs(cylinder - getCurrentPosition());
        positions.add(cylinder);
        movements.add(move);
        servedFlags.add(isRequest);
        totalMovement += move;
    }

    public int getCurrentPosition() {
        if (positions.isEmpty()) {
            return startHead;
        }
        return positions.get(positions.size() - 1);
    }

    public int getStartHead() { return startHead; }
    public int getStepCount() { return positions.size(); }
    public int getPosition(int step) { return positions.get(step); }
    public int getMovement(int step) { return movements.get(step); }
    public boolean isRequest(int step) { return servedFlags.get(step); }
    public int getTotalMovement() { return totalMovement; }

    public double getAverageSeek() {
        if (requestCount == 0) {
            return 0;
        }
        return (double) totalMovement / requestCount;
    }

    public String getSeekSequence() {
        StringBuilder sb = new StringBuilder().append(startHead);
        for (int p : positions) {
            sb.append(" -> ").append(p);
        }
        return sb.toString();
    }
}
