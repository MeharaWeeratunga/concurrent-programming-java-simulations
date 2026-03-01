import java.util.Random;

public class Consultant implements Runnable {

    private final int consultantId;
    private final String name;
    private final Patient.Specialty specialty;
    private final PatientQueue patientQueue;
    private final HospitalStats stats;
    private final int shiftDurationHours;
    private final int timeScaleMsPerHour; // Used for wait time calculations
    private final Random random;

    private volatile boolean onDuty;
    private int patientsTreated;

    public Consultant(int consultantId, Patient.Specialty specialty,
                      PatientQueue patientQueue, HospitalStats stats,
                      int shiftDurationHours, int timeScaleMsPerHour) {
        this.consultantId = consultantId;
        this.name = "Dr." + specialty.getDisplayName().substring(0, 3).toUpperCase() + "_" + consultantId;
        this.specialty = specialty;
        this.patientQueue = patientQueue;
        this.stats = stats;
        this.shiftDurationHours = shiftDurationHours;
        this.timeScaleMsPerHour = timeScaleMsPerHour;
        this.random = new Random();
        this.onDuty = true;
        this.patientsTreated = 0;
    }

    @Override
    public void run() {
        System.out.printf("[SHIFT START] %s (%s) started %d-hour shift%n",
                name, specialty.getDisplayName(), shiftDurationHours);

        long shiftStartTime = System.currentTimeMillis();
        long shiftEndTime = shiftStartTime + ((long) shiftDurationHours * timeScaleMsPerHour);

        // Consultants completes current patient even after shift ends (smooth handover)
        while (onDuty && System.currentTimeMillis() < shiftEndTime) {
            try {
                Patient patient = patientQueue.getNextPatient(specialty, 2);

                if (patient != null) {
                    treatPatient(patient);
                } else {
                    Thread.sleep(50);
                }

            } catch (InterruptedException e) {
                System.out.printf("[INTERRUPTED] %s shift interrupted%n", name);
                Thread.currentThread().interrupt();
                break;
            }
        }

        endShift();
    }

    /**
     * Calculates wait time using simulation timescale
     */
    private void treatPatient(Patient patient) throws InterruptedException {
        long waitTime = patient.getWaitingTimeMinutes(timeScaleMsPerHour);

        System.out.printf("[TREATING] %s treating %s (Waited: %d min, Severity: %d)%n",
                name, patient.getName(), waitTime, patient.getSeverityLevel());

        int treatmentTime = 50 + random.nextInt(150);
        Thread.sleep(treatmentTime);

        patientsTreated++;

        stats.recordPatientSeen(waitTime);

        // Check NHS 4-hour target
        if (waitTime > 240) {
            System.err.printf("[WARNING] %s breached 4-hour target (waited %d min)%n",
                    patient.getName(), waitTime);
        }

        System.out.printf("[COMPLETED] %s finished treating %s (Total wait: %d min)%n",
                name, patient.getName(), waitTime);
    }

    private void endShift() {
        onDuty = false;
        System.out.printf("[SHIFT END] %s finished shift - treated %d patients%n",
                name, patientsTreated);
    }

    public void stopShift() {
        onDuty = false;
    }

    public String getName() {
        return name;
    }

    public Patient.Specialty getSpecialty() {
        return specialty;
    }

    public int getPatientsTreated() {
        return patientsTreated;
    }
}