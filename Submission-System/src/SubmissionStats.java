import java.util.concurrent.atomic.AtomicInteger;

public class SubmissionStats {

    // Thread-safe atomic counters
    private final AtomicInteger successful;
    private final AtomicInteger failed;

    public SubmissionStats() {
        this.successful = new AtomicInteger(0);
        this.failed = new AtomicInteger(0);
    }

    public void recordSuccess() {
        successful.incrementAndGet();
    }

    public void recordFailure() {
        failed.incrementAndGet();
    }

    public synchronized void printResults(String method, long totalTimeMs) {
        int totalSuccessful = successful.get();
        int totalFailed = failed.get();
        int totalProcessed = totalSuccessful + totalFailed;

        // Calculate success rate
        double successRate = 0.0;
        if (totalProcessed > 0) {
            successRate = (totalSuccessful * 100.0) / totalProcessed;
        }

        // Format output
        System.out.println("\n" + "=".repeat(70));
        System.out.println("SUBMISSION STATISTICS - " + method);
        System.out.println("=".repeat(70));
        System.out.printf("%-30s: %,d%n", "Total Students Processed", totalProcessed);
        System.out.printf("%-30s: %,d%n", "Successful Submissions", totalSuccessful);
        System.out.printf("%-30s: %,d%n", "Failed Submissions", totalFailed);
        System.out.printf("%-30s: %.2f%%%n", "Success Rate", successRate);
        System.out.printf("%-30s: %,d ms (%.2f seconds)%n",
                "Total Time Taken",
                totalTimeMs,
                totalTimeMs / 1000.0);

        if (totalProcessed > 0) {
            System.out.printf("%-30s: %.2f ms%n",
                    "Average Time Per Submission",
                    (double) totalTimeMs / totalProcessed);
        }
        System.out.println("=".repeat(70) + "\n");
    }
}