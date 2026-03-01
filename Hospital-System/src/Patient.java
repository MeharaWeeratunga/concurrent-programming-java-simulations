import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Patient {

    public enum Specialty {
        PAEDIATRICIAN("Paediatrician"),
        SURGEON("Surgeon"),
        CARDIOLOGIST("Cardiologist");

        private final String displayName;

        Specialty(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private final int patientId;
    private final String name;
    private final Specialty requiredSpecialty;
    private final LocalDateTime arrivalTime; // Real-world time (for display)
    private final long arrivalTimeMs; // Simulation time (for calculations)
    private final int severityLevel;

    public Patient(int patientId, Specialty requiredSpecialty, int severityLevel) {
        this.patientId = patientId;
        this.name = "Patient_" + patientId;
        this.requiredSpecialty = requiredSpecialty;
        this.arrivalTime = LocalDateTime.now();
        this.arrivalTimeMs = System.currentTimeMillis();
        this.severityLevel = severityLevel;
    }


    public String getName() {
        return name;
    }

    public Specialty getRequiredSpecialty() {
        return requiredSpecialty;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public int getSeverityLevel() {
        return severityLevel;
    }

    /**
     * Converts real milliseconds to simulation minutes using timescale
     */
    public long getWaitingTimeMinutes(int timeScaleMsPerHour) {
        long realWaitTimeMs = System.currentTimeMillis() - arrivalTimeMs;
        double simulationHours = (double) realWaitTimeMs / timeScaleMsPerHour;
        long simulationMinutes = (long) (simulationHours * 60);

        return simulationMinutes;
    }

    @Deprecated
    public long getWaitingTimeMinutes() {
        return java.time.Duration.between(arrivalTime, LocalDateTime.now()).toMinutes();
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        return String.format("Patient[ID=%d, Specialty=%s, Severity=%d, Arrived=%s]",
                patientId,
                requiredSpecialty.getDisplayName(),
                severityLevel,
                arrivalTime.format(formatter));
    }
}