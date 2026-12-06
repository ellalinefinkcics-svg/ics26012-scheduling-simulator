package disk;

public interface DiskScheduler {
    String getName();

    boolean usesDirection();

    DiskResult schedule(int[] requests, int head, int diskSize, boolean movingUp);
}
