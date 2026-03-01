import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Represents the 12-hour Shift Management
 */
public class ShiftManager {

    private final PatientQueue patientQueue;
    private final HospitalStats stats;
    private final ExecutorService consultantPool;
    private final List<Consultant> currentShiftConsultants;
    private final int shiftDurationHours;
    private final int timeScaleMsPerHour;

    public ShiftManager(PatientQueue patientQueue, HospitalStats stats,
                        int shiftDurationHours, int timeScaleMsPerHour) {
        this.patientQueue = patientQueue;
        this.stats = stats;
        this.shiftDurationHours = shiftDurationHours;
        this.timeScaleMsPerHour = timeScaleMsPerHour;
        this.consultantPool = Executors.newCachedThreadPool();
        this.currentShiftConsultants = new ArrayList<>();
    }

    public void startShift(int shiftNumber) {
        currentShiftConsultants.clear();

        int consultantId = shiftNumber * 10;

        Consultant paediatrician = new Consultant(
                consultantId + 1,
                Patient.Specialty.PAEDIATRICIAN,
                patientQueue,
                stats,
                shiftDurationHours,
                timeScaleMsPerHour
        );

        Consultant surgeon = new Consultant(
                consultantId + 2,
                Patient.Specialty.SURGEON,
                patientQueue,
                stats,
                shiftDurationHours,
                timeScaleMsPerHour
        );

        Consultant cardiologist = new Consultant(
                consultantId + 3,
                Patient.Specialty.CARDIOLOGIST,
                patientQueue,
                stats,
                shiftDurationHours,
                timeScaleMsPerHour
        );

        currentShiftConsultants.add(paediatrician);
        currentShiftConsultants.add(surgeon);
        currentShiftConsultants.add(cardiologist);

        System.out.printf("[SHIFT #%d] Deploying consultants: %s, %s, %s%n",
                shiftNumber,
                paediatrician.getName(),
                surgeon.getName(),
                cardiologist.getName());

        for (Consultant consultant : currentShiftConsultants) {
            consultantPool.submit(consultant);
        }
    }

    public void waitForShiftEnd() {
        long shiftDurationMs = (long) shiftDurationHours * timeScaleMsPerHour;

        try {
            Thread.sleep(shiftDurationMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void printShiftStatistics() {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("SHIFT STATISTICS");
        System.out.println("=".repeat(70));

        int totalTreated = 0;
        for (Consultant consultant : currentShiftConsultants) {
            int treated = consultant.getPatientsTreated();
            totalTreated += treated;
            System.out.printf("%-20s (%-15s): %3d patients treated%n",
                    consultant.getName(),
                    consultant.getSpecialty().getDisplayName(),
                    treated);
        }

        System.out.printf("%nTOTAL: %d patients treated this shift%n", totalTreated);
        System.out.println("=".repeat(70));
    }

    public void shutdown() {
        System.out.println("\n[SYSTEM] Shutting down shift manager...");

        for (Consultant consultant : currentShiftConsultants) {
            consultant.stopShift();
        }

        consultantPool.shutdown();
        try {
            if (!consultantPool.awaitTermination(10, TimeUnit.SECONDS)) {
                consultantPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            consultantPool.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println("[SYSTEM] Shift manager shutdown complete");
    }
}