import java.util.concurrent.*;
import java.util.ArrayList;
import java.util.List;

public class NewSubmissionSystem {

    private final int numberOfStudents;
    private final int poolSize;
    private final SubmissionStats stats;

    private final Semaphore submissionSemaphore;

    private final ExecutorService executorService;

    public NewSubmissionSystem(int numberOfStudents, int poolSize) {
        this.numberOfStudents = numberOfStudents;
        this.poolSize = poolSize;
        this.stats = new SubmissionStats();

        // Create semaphore
        this.submissionSemaphore = new Semaphore(poolSize, true);

        // Create cached thread pool
        this.executorService = Executors.newCachedThreadPool();
    }

    public void processSubmissions() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("STARTING NEW CONCURRENT SUBMISSION SYSTEM");
        System.out.println("=".repeat(70));
        System.out.printf("Total Students: %,d%n", numberOfStudents);
        System.out.printf("Pool Size (Max Concurrent): %,d%n", poolSize);
        System.out.println("Fair Queuing: ENABLED (FIFO)");
        System.out.println("=".repeat(70) + "\n");

        long startTime = System.currentTimeMillis();

        // Waiting for all submissions
        CountDownLatch latch = new CountDownLatch(numberOfStudents);

        List<Future<?>> futures = new ArrayList<>();

        try {
            for (int i = 1; i <= numberOfStudents; i++) {
                final Student student = new Student(i, stats);

                Future<?> future = executorService.submit(() -> {
                    try {
                        submissionSemaphore.acquire();

                        try {
                            student.run();
                        } finally {
                            submissionSemaphore.release();
                            latch.countDown();
                        }

                    } catch (InterruptedException e) {
                        stats.recordFailure();
                        System.err.println("[ERROR] Student " + student.getStudentId() +
                                " interrupted: " + e.getMessage());
                        Thread.currentThread().interrupt();
                        latch.countDown();
                    }
                });

                futures.add(future);
            }

            System.out.println("\n[SYSTEM] Waiting for all submissions to complete...\n");
            latch.await();

            long endTime = System.currentTimeMillis();
            long totalTime = endTime - startTime;

            stats.printResults("NEW CONCURRENT SYSTEM", totalTime);

            printPerformanceMetrics(totalTime);

        } catch (InterruptedException e) {
            System.err.println("[CRITICAL ERROR] System interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            shutdownExecutor();
        }
    }

    private void printPerformanceMetrics(long totalTimeMs) {
        System.out.println("PERFORMANCE METRICS");
        System.out.println("=".repeat(70));

        double avgTimePerSubmission = (double) totalTimeMs / numberOfStudents;
        System.out.printf("Average Latency: %.2f ms per submission%n", avgTimePerSubmission);

        double oldSystemTime = numberOfStudents * 50.0;
        double speedup = oldSystemTime / totalTimeMs;
        System.out.printf("Speedup vs Sequential: %.2fx faster%n", speedup);

        double efficiency = (speedup / poolSize) * 100;
        System.out.printf("Thread Pool Efficiency: %.2f%%%n", efficiency);

        System.out.println("=".repeat(70) + "\n");
    }

    private void shutdownExecutor() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
                if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                    System.err.println("[WARNING] Executor did not terminate");
                }
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}