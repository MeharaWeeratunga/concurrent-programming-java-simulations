public class ExamSubmissionSimulator {

    public static void main(String[] args) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("EASTMINSTER UNIVERSITY - EXAM SUBMISSION SYSTEM SIMULATOR");
        System.out.println("=".repeat(70));

        // Testing scenarios based on university growth projections
        runScenario("SCENARIO 1: Small Load Test", 5_000, 500);

        // runScenario("SCENARIO 2: Current Enrollment", 35_000, 1_000);
        // runScenario("SCENARIO 3: 2030 Projection", 100_000, 2_000);
    }

    private static void runScenario(String scenarioName, int numStudents, int poolSize) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println(scenarioName);
        System.out.println("=".repeat(70));

        NewSubmissionSystem system = new NewSubmissionSystem(numStudents, poolSize);
        system.processSubmissions();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
