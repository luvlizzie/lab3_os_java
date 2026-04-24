import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;

public class Main {
    // Constants
    private static final int MIN_ARRAY_SIZE = 1;
    private static final int MAX_ARRAY_SIZE = 1000;
    private static final int MIN_MARKERS = 1;
    private static final int MAX_MARKERS = 10;
    
    // Synchronization primitives
    private static final Object consoleLock = new Object();
    
    public static void printArray(int[] array) {
        synchronized (consoleLock) {
            System.out.print("[");
            for (int i = 0; i < array.length; i++) {
                System.out.print(array[i]);
                if (i < array.length - 1) System.out.print(", ");
            }
            System.out.println("]");
        }
    }
    
    public static void consolePrint(String message) {
        synchronized (consoleLock) {
            System.out.print(message);
        }
    }
    
    public static void sleepMs(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    public static int getValidatedInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                if (value >= min && value <= max) {
                    scanner.nextLine();
                    return value;
                }
                System.err.println("Invalid input. Please enter a number between " + min + " and " + max);
            } else {
                System.err.println("Invalid input. Please enter a valid integer.");
                scanner.nextLine();
            }
        }
    }
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        try {
            System.out.println("\n=== Threads Lab3 - Java Version ===");
            System.out.println("=".repeat(50));
            
            // Step 1: Allocate array
            int arraySize = getValidatedInt(scanner, "Enter array size: ", MIN_ARRAY_SIZE, MAX_ARRAY_SIZE);
            
            // Step 2: Initialize array with zeros
            int[] array = new int[arraySize];
            
            // Step 3: Get number of marker threads
            int markerCount = getValidatedInt(scanner, "Enter number of markers: ", MIN_MARKERS, MAX_MARKERS);
            
            // Step 4: Create marker threads
            List<Marker> markers = new ArrayList<>();
            List<Thread> markerThreads = new ArrayList<>();
            
            for (int i = 0; i < markerCount; i++) {
                Marker marker = new Marker(i + 1, array);
                markers.add(marker);
                Thread thread = new Thread(marker);
                markerThreads.add(thread);
            }
            
            // Step 5: Start all marker threads
            System.out.println("\nStarting all marker threads...");
            for (Thread thread : markerThreads) {
                thread.start();
            }

            // Signal all markers to start working
            System.out.println("Signaling markers to begin...");
            for (Marker marker : markers) {
                marker.signalStart();
            }

            // Give markers time to start
            sleepMs(10);
            
            // Step 6: Main loop
            boolean[] activeMarkers = new boolean[markerCount];
            for (int i = 0; i < markerCount; i++) {
                activeMarkers[i] = true;
            }
            int activeCount = markerCount;
            
            while (activeCount > 0) {
                // Step 6.1: Wait for all active markers to signal they can't proceed
                System.out.println("\nWaiting for all markers to block...");
                for (int i = 0; i < markerCount; i++) {
                    if (activeMarkers[i]) {
                        try {
                            markers.get(i).cantProceedSemaphore.acquire();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
                
                // Step 6.2: Print array contents
                System.out.println("\nCurrent array contents:");
                printArray(array);
                
                // Step 6.3: Ask which marker to terminate
                int markerToTerminate;
                do {
                    markerToTerminate = getValidatedInt(scanner, 
                        "Enter marker ID to terminate (1-" + markerCount + "): ", 1, markerCount);
                } while (!activeMarkers[markerToTerminate - 1]);
                
                // Step 6.4: Signal selected marker to terminate
                System.out.println("Terminating marker " + markerToTerminate + "...");
                markers.get(markerToTerminate - 1).terminateFlag.set(true);
                
                // Step 6.5: Wait for marker to finish
                try {
                    markerThreads.get(markerToTerminate - 1).join();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                
                activeMarkers[markerToTerminate - 1] = false;
                activeCount--;
                
                // Step 6.6: Print array after marker cleanup
                System.out.println("\nArray after marker " + markerToTerminate + " cleanup:");
                printArray(array);
                
                // Step 6.7: Signal remaining markers to continue
                if (activeCount > 0) {
                    System.out.println("Signaling remaining markers to continue...");
                    for (int i = 0; i < markerCount; i++) {
                        if (activeMarkers[i]) {
                            markers.get(i).continueSemaphore.release();
                        }
                    }
                }
            }
            
            // Step 7: Cleanup
            System.out.println("\nAll markers finished. Final array:");
            printArray(array);
            
            System.out.println("\n=== Program completed successfully ===");
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}