import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class HospitalStats {

    private final AtomicInteger totalPatientsSeen;
    private final AtomicInteger patientsWithin4Hours;
    private final AtomicLong totalWaitTimeMinutes;
    private final AtomicInteger maxWaitTimeMinutes;

    public HospitalStats() {
        this.totalPatientsSeen = new AtomicInteger(0);
        this.patientsWithin4Hours = new AtomicInteger(0);
        this.totalWaitTimeMinutes = new AtomicLong(0);
        this.maxWaitTimeMinutes = new AtomicInteger(0);
    }

    /**
     * Record patient treatment
     */
    public void recordPatientSeen(long waitTimeMinutes) {
        totalPatientsSeen.incrementAndGet();
        totalWaitTimeMinutes.addAndGet(waitTimeMinutes);

        // Update max wait time
        int currentMax;
        do {
            currentMax = maxWaitTimeMinutes.get();
            if (waitTimeMinutes <= currentMax) break;
        } while (!maxWaitTimeMinutes.compareAndSet(currentMax, (int)waitTimeMinutes));

        // Check 4-hour target
        if (waitTimeMinutes <= 240) {
            patientsWithin4Hours.incrementAndGet();
        }
    }

    public synchronized void printFinalReport(long totalSimulationTimeMs, PatientQueue queue, int timeScaleMsPerHour) {
        int seen = totalPatientsSeen.get();
        int within4Hours = patientsWithin4Hours.get();
        int arrivals = queue.getTotalArrivals();
        int treated = queue.getTotalTreated();
        int leftWithout = queue.getPatientsLeftWithoutTreatment();

        double percentWithin4Hours = arrivals > 0 ? (within4Hours * 100.0 / arrivals) : 0;
        double avgWaitTime = seen > 0 ? (totalWaitTimeMinutes.get() / (double)seen) : 0;
        double simulationHours = totalSimulationTimeMs / (double) timeScaleMsPerHour;

        System.out.println("\n" + "=".repeat(70));
        System.out.println("ROYAL MANCHESTER HOSPITAL - FINAL PERFORMANCE REPORT");
        System.out.println("=".repeat(70));
        System.out.println();

        System.out.println("PATIENT STATISTICS:");
        System.out.printf("  Total Arrivals: %d%n", arrivals);
        System.out.printf("  Total Treated: %d%n", treated);
        System.out.printf("  Left Without Treatment: %d%n", leftWithout);
        System.out.println();

        System.out.println("NHS 4-HOUR TARGET PERFORMANCE:");
        System.out.printf("  Patients Seen Within 4 Hours: %d / %d%n", within4Hours, arrivals);
        System.out.printf("  Performance: %.2f%% (Target: 95%%)%n", percentWithin4Hours);

        if (percentWithin4Hours >= 95.0) {
            System.out.println("NHS TARGET MET");
        } else {
            System.out.println("NHS TARGET MISSED");
        }
        System.out.println();

        System.out.println("WAIT TIME STATISTICS:");
        System.out.printf("  Average Wait Time: %.2f minutes%n", avgWaitTime);
        System.out.printf("  Maximum Wait Time: %d minutes%n", maxWaitTimeMinutes.get());
        System.out.println();

        System.out.println("SYSTEM EFFICIENCY:");
        double throughput = treated / simulationHours;
        System.out.printf("  Throughput: %.2f patients/hour%n", throughput);
        System.out.println("=".repeat(70) + "\n");
    }
}