import java.util.Random;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;

public class Marker implements Runnable {
    private final int id;
    private final int[] array;
    private final Random random;
    
    // Synchronization
    public final Semaphore startSemaphore = new Semaphore(0);
    public final Semaphore cantProceedSemaphore = new Semaphore(0);
    public final Semaphore continueSemaphore = new Semaphore(0);
    public final AtomicBoolean terminateFlag = new AtomicBoolean(false);
    
    // Statistics
    private int markedCount = 0;
    private int blockedIndex = -1;
    
    private static final int SLEEP_MS = 5;
    
    public Marker(int id, int[] array) {
        this.id = id;
        this.array = array;
        this.random = new Random(id);
    }
    
    public void waitForStart() {
        try {
            startSemaphore.acquire();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    public void signalStart() {
        startSemaphore.release();
    }
    
    private void consolePrint(String message) {
        Main.consolePrint(message);
    }
    
    @Override
    public void run() {
        // Wait for start signal from main
        waitForStart();
        
        consolePrint("Marker " + id + " started working\n");
        
        try {
            while (!terminateFlag.get()) {
                // Generate random index
                int randomIndex = random.nextInt(array.length);
                
                // Check if cell is empty (zero)
                if (array[randomIndex] == 0) {
                    // Sleep 5ms before marking
                    Thread.sleep(SLEEP_MS);
                    
                    // Mark the cell with marker ID
                    array[randomIndex] = id;
                    markedCount++;
                    
                    // Sleep 5ms after marking
                    Thread.sleep(SLEEP_MS);
                    
                    // Continue to next iteration
                    continue;
                } else {
                    // Cell is already marked
                    blockedIndex = randomIndex;
                    
                    // Print information
                    consolePrint(String.format("Marker %d: marked %d elements, cannot mark index %d\n",
                            id, markedCount, blockedIndex));
                    
                    // Signal main thread that we can't proceed
                    cantProceedSemaphore.release();
                    
                    // Wait for response from main (continue or terminate)
                    boolean shouldContinue = false;
                    
                    // Wait for either continue or terminate signal
                    while (!terminateFlag.get() && !shouldContinue) {
                        if (continueSemaphore.tryAcquire()) {
                            shouldContinue = true;
                        } else if (terminateFlag.get()) {
                            break;
                        } else {
                            Thread.sleep(1);
                        }
                    }
                    
                    if (terminateFlag.get()) {
                        break;
                    }
                    
                    // Continue working
                    blockedIndex = -1;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Clean up: set marked cells to zero
        int cleanedCount = 0;
        for (int i = 0; i < array.length; i++) {
            if (array[i] == id) {
                array[i] = 0;
                cleanedCount++;
            }
        }
        
        consolePrint(String.format("Marker %d finished. Cleaned %d cells (marked %d).\n",
                id, cleanedCount, markedCount));
    }
}