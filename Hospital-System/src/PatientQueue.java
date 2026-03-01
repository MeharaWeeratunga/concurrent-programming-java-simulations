import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class PatientQueue {

    // Separate queues for each specialty
    private final BlockingQueue<Patient> paediatricQueue;
    private final BlockingQueue<Patient> surgicalQueue;
    private final BlockingQueue<Patient> cardiologyQueue;

    // Statistics
    private final AtomicInteger totalArrivals;
    private final AtomicInteger totalTreated;
    private final AtomicInteger patientsLeftWithoutTreatment;

    // Maximum queue capacity
    private static final int MAX_QUEUE_SIZE = 1000;

    /**
     * Constructor initializes all queues and statistics
     */
    public PatientQueue() {
        // LinkedBlockingQueue provides FIFO ordering
        this.paediatricQueue = new LinkedBlockingQueue<>(MAX_QUEUE_SIZE);
        this.surgicalQueue = new LinkedBlockingQueue<>(MAX_QUEUE_SIZE);
        this.cardiologyQueue = new LinkedBlockingQueue<>(MAX_QUEUE_SIZE);

        this.totalArrivals = new AtomicInteger(0);
        this.totalTreated = new AtomicInteger(0);
        this.patientsLeftWithoutTreatment = new AtomicInteger(0);
    }

    /**
     * Add patient to appropriate queue (Producer operation)
     */
    public boolean addPatient(Patient patient) {
        totalArrivals.incrementAndGet();

        try {
            BlockingQueue<Patient> targetQueue = getQueueForSpecialty(patient.getRequiredSpecialty());

            // Try to add with timeout
            boolean added = targetQueue.offer(patient, 100, TimeUnit.MILLISECONDS);

            if (added) {
                System.out.printf("[ARRIVAL] %s arrived, requires %s (Queue size: %d)%n",
                        patient.getName(),
                        patient.getRequiredSpecialty().getDisplayName(),
                        targetQueue.size());
                return true;
            } else {
                // Queue full - patient leaves without treatment
                patientsLeftWithoutTreatment.incrementAndGet();
                System.err.printf("[OVERFLOW] %s left without treatment - queue full!%n",
                        patient.getName());
                return false;
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            patientsLeftWithoutTreatment.incrementAndGet();
            return false;
        }
    }

    /**
     * Get next patient for specific specialty (Consumer operation)
     */
    public Patient getNextPatient(Patient.Specialty specialty, long timeoutSeconds) {
        try {
            BlockingQueue<Patient> queue = getQueueForSpecialty(specialty);

            // Poll with timeout
            Patient patient = queue.poll(timeoutSeconds, TimeUnit.SECONDS);

            if (patient != null) {
                totalTreated.incrementAndGet();
            }

            return patient;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    /**
     * Get appropriate queue for specialty
     */
    private BlockingQueue<Patient> getQueueForSpecialty(Patient.Specialty specialty) {
        switch (specialty) {
            case PAEDIATRICIAN:
                return paediatricQueue;
            case SURGEON:
                return surgicalQueue;
            case CARDIOLOGIST:
                return cardiologyQueue;
            default:
                throw new IllegalArgumentException("Unknown specialty: " + specialty);
        }
    }

    public int getTotalWaitingPatients() {
        return paediatricQueue.size() + surgicalQueue.size() + cardiologyQueue.size();
    }

    public int getTotalArrivals() {
        return totalArrivals.get();
    }

    public int getTotalTreated() {
        return totalTreated.get();
    }

    public int getPatientsLeftWithoutTreatment() {
        return patientsLeftWithoutTreatment.get();
    }

    /**
     * Display current queue status
     */
    public synchronized void displayQueueStatus() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("CURRENT QUEUE STATUS");
        System.out.println("=".repeat(60));
        System.out.printf("Paediatric Queue: %d patients%n", paediatricQueue.size());
        System.out.printf("Surgical Queue: %d patients%n", surgicalQueue.size());
        System.out.printf("Cardiology Queue: %d patients%n", cardiologyQueue.size());
        System.out.printf("Total Waiting: %d patients%n", getTotalWaitingPatients());
        System.out.println("=".repeat(60) + "\n");
    }
}