import java.util.Random;

/**
 * Represents a student submitting an exam
 */
public class Student implements Runnable {

    private final int studentId;
    private final String name;
    private final Random random;
    private final SubmissionStats stats;

    public Student(int studentId, SubmissionStats stats) {
        this.studentId = studentId;
        this.name = "Student_" + studentId;
        this.random = new Random();
        this.stats = stats;
    }

    /**
     * Simulating exam submission process
     */
    @Override
    public void run() {
        submitExam();
    }

    /**
     * Submit exam with realistic simulation
     */
    public String submitExam() {
        try {
            // Simulate submission processing time
            int processingTime = 10 + random.nextInt(91);
            Thread.sleep(processingTime);

            // Simulate 10% failure rate
            boolean success = random.nextInt(100) < 90;

            if (success) {
                stats.recordSuccess();
                String successMsg = String.format(
                        "[SUCCESS] %s (ID: %d) submitted exam successfully in %dms",
                        name, studentId, processingTime
                );
                System.out.println(successMsg);
                return successMsg;
            } else {
                stats.recordFailure();
                String failMsg = String.format(
                        "[FAILURE] %s (ID: %d) submission failed (timeout/error)",
                        name, studentId
                );
                System.err.println(failMsg);
                return failMsg;
            }

        } catch (InterruptedException e) {
            stats.recordFailure();
            String errorMsg = String.format(
                    "[ERROR] %s (ID: %d) submission interrupted: %s",
                    name, studentId, e.getMessage()
            );
            System.err.println(errorMsg);
            Thread.currentThread().interrupt(); // Restore interrupt status
            return errorMsg;
        }
    }

    public int getStudentId() {
        return studentId;
    }
}