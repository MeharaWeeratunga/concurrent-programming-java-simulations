import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class HospitalSimulator {

    private static final int SHIFT_DURATION_HOURS = 12;
    private static final int NUMBER_OF_SHIFTS = 2;
    private static final int PATIENT_ARRIVAL_RATE_PER_HOUR = 50;
    private static final int TIME_SCALE_MS_PER_HOUR = 2000; // 1 hour = 2 seconds

    private static final AtomicBoolean keepGeneratingPatients = new AtomicBoolean(true);

    public static void main(String[] args) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("ROYAL MANCHESTER HOSPITAL - A&E MANAGEMENT SYSTEM");
        System.out.println("Concurrent Patient Processing Simulation");
        System.out.println("=".repeat(70));
        System.out.printf("Simulation Scale: 1 hour = %.1f seconds%n", TIME_SCALE_MS_PER_HOUR / 1000.0);
        System.out.printf("Shift Duration: %d hours (%.1f seconds real time)%n",
                SHIFT_DURATION_HOURS,
                (SHIFT_DURATION_HOURS * TIME_SCALE_MS_PER_HOUR) / 1000.0);
        System.out.printf("Number of Shifts: %d%n", NUMBER_OF_SHIFTS);
        System.out.printf("Expected Patient Arrival Rate: %d patients/hour%n", PATIENT_ARRIVAL_RATE_PER_HOUR);
        System.out.println("=".repeat(70));

        // System components initialization
        PatientQueue patientQueue = new PatientQueue();
        HospitalStats stats = new HospitalStats();

        // Pass stats to ShiftManager
        ShiftManager shiftManager = new ShiftManager(
                patientQueue,
                stats,
                SHIFT_DURATION_HOURS,
                TIME_SCALE_MS_PER_HOUR
        );

        long simulationStartTime = System.currentTimeMillis();

        // Start patient arrival thread
        ExecutorService arrivalService = Executors.newSingleThreadExecutor();
        arrivalService.submit(() -> simulatePatientArrivals(patientQueue, stats));

        // Run multiple shifts
        for (int shiftNum = 1; shiftNum <= NUMBER_OF_SHIFTS; shiftNum++) {
            System.out.println("\n" + "=".repeat(70));
            System.out.printf(">>> STARTING SHIFT #%d (12-hour shift) <<<\n", shiftNum);
            System.out.println("=".repeat(70) + "\n");

            shiftManager.startShift(shiftNum);

            System.out.printf("\n[SHIFT #%d] Shift in progress... (will run for %.1f seconds)\n",
                    shiftNum,
                    (SHIFT_DURATION_HOURS * TIME_SCALE_MS_PER_HOUR) / 1000.0);
            shiftManager.waitForShiftEnd();

            System.out.println("\n" + "=".repeat(70));
            System.out.printf(">>> SHIFT #%d COMPLETED <<<\n", shiftNum);
            System.out.println("=".repeat(70));

            shiftManager.printShiftStatistics();
            patientQueue.displayQueueStatus();

            if (shiftNum < NUMBER_OF_SHIFTS) {
                System.out.println("\n" + "-".repeat(70));
                System.out.println("[HANDOVER] 5-minute shift change period (1 second in simulation)...");
                System.out.println("-".repeat(70) + "\n");
                sleep(1000);
            }
        }

        System.out.println("\n" + "=".repeat(70));
        System.out.println(">>> ALL SHIFTS COMPLETED - STOPPING PATIENT ARRIVALS <<<");
        System.out.println("=".repeat(70) + "\n");

        keepGeneratingPatients.set(false);
        arrivalService.shutdownNow();

        System.out.println("[SYSTEM] Processing remaining patients in queue...");
        sleep(3000);

        shiftManager.shutdown();

        long simulationEndTime = System.currentTimeMillis();
        long totalTime = simulationEndTime - simulationStartTime;

        // Final report with real statistics
        stats.printFinalReport(totalTime, patientQueue, TIME_SCALE_MS_PER_HOUR);


        System.out.println("\n" + "=".repeat(70));
        System.out.println("SIMULATION COMPLETE - SYSTEM SHUTDOWN");
        System.out.println("=".repeat(70) + "\n");

        System.exit(0);
    }

    private static void simulatePatientArrivals(PatientQueue queue, HospitalStats stats) {
        Random random = new Random();
        int patientCounter = 1;

        System.out.println("[ARRIVALS] Patient arrival simulation started\n");

        try {
            while (keepGeneratingPatients.get() && !Thread.currentThread().isInterrupted()) {
                Patient.Specialty specialty = Patient.Specialty.values()[
                        random.nextInt(Patient.Specialty.values().length)
                        ];

                int severity = 1 + random.nextInt(5);

                Patient patient = new Patient(patientCounter++, specialty, severity);
                queue.addPatient(patient);

                int intervalMs = TIME_SCALE_MS_PER_HOUR / PATIENT_ARRIVAL_RATE_PER_HOUR;
                int randomInterval = intervalMs / 2 + random.nextInt(intervalMs);

                Thread.sleep(randomInterval);
            }
        } catch (InterruptedException e) {
            System.out.println("\n[ARRIVALS] Patient arrival simulation stopped");
            Thread.currentThread().interrupt();
        }

        System.out.println("[ARRIVALS] No more patients arriving - simulation phase complete\n");
    }

    private static void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
