package disk;

public final class DiskInput {
    private DiskInput() { }

    public static void check(int[] requests, int head, int diskSize) {
        if (diskSize <= 0) {
            throw new IllegalArgumentException("Disk size must be greater than 0.");
        }
        if (head < 0 || head >= diskSize) {
            throw new IllegalArgumentException(
                    "Head position must be between 0 and " + (diskSize - 1) + ".");
        }
        if (requests == null || requests.length == 0) {
            throw new IllegalArgumentException("Enter at least one request.");
        }
        for (int cylinder : requests) {
            if (cylinder < 0 || cylinder >= diskSize) {
                throw new IllegalArgumentException(
                        "Request " + cylinder + " is out of range (0 to " + (diskSize - 1) + ").");
            }
        }
    }
}
