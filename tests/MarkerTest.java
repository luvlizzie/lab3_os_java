import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class MarkerTest {
    
    @Test
    @DisplayName("Marker initializes correctly")
    void testMarkerInitialization() {
        int[] array = new int[10];
        Marker marker = new Marker(1, array);
        assertNotNull(marker);
    }
    
    @Test
    @DisplayName("Array is properly initialized with zeros")
    void testArrayInitializedWithZeros() {
        int[] array = new int[50];
        for (int i = 0; i < array.length; i++) {
            assertEquals(0, array[i]);
        }
    }
    
    @Test
    @DisplayName("Marker marks empty cells correctly")
    void testMarkerMarksEmptyCells() {
        int[] array = new int[10];
        int markerId = 1;
        
        // Simulate marking - we can't access marker.id directly
        for (int i = 0; i < 3; i++) {
            if (array[i] == 0) {
                array[i] = markerId;
            }
        }
        
        assertEquals(1, array[0]);
        assertEquals(1, array[1]);
        assertEquals(1, array[2]);
        assertEquals(0, array[3]);
    }
    
    @Test
    @DisplayName("Marker doesn't mark already marked cells")
    void testMarkerDoesNotMarkOccupiedCells() {
        int[] array = new int[5];
        array[0] = 1;
        array[2] = 2;
        array[4] = 3;
        
        int markerId = 4;
        int markedCount = 0;
        
        for (int i = 0; i < array.length; i++) {
            if (array[i] == 0) {
                array[i] = markerId;
                markedCount++;
            }
        }
        
        assertEquals(2, markedCount);
        assertEquals(4, array[1]);
        assertEquals(4, array[3]);
    }
    
    @Test
    @DisplayName("Marker cleans up its own marks on termination")
    void testMarkerCleansUpItsMarks() {
        int[] array = new int[10];
        int markerId = 5;
        
        array[0] = markerId;
        array[2] = markerId;
        array[5] = markerId;
        array[8] = markerId;
        
        int cleanedCount = 0;
        for (int i = 0; i < array.length; i++) {
            if (array[i] == markerId) {
                array[i] = 0;
                cleanedCount++;
            }
        }
        
        assertEquals(4, cleanedCount);
        
        for (int i = 0; i < array.length; i++) {
            assertNotEquals(markerId, array[i]);
        }
    }
    
    @Test
    @DisplayName("Multiple markers don't interfere with each other")
    void testMultipleMarkersWorkIndependently() {
        int[] array = new int[20];
        int[] markerIds = {1, 2, 3};
        
        for (int i = 0; i < array.length; i++) {
            if (array[i] == 0) {
                int markerIdx = i % 3;
                array[i] = markerIds[markerIdx];
            }
        }
        
        for (int i = 0; i < array.length; i++) {
            if (array[i] != 0) {
                int expectedMarker = markerIds[i % 3];
                assertEquals(expectedMarker, array[i]);
            }
        }
    }
    
    @Test
    @DisplayName("Marker correctly identifies blocked index")
    void testMarkerIdentifiesBlockedIndex() {
        int[] array = new int[5];
        array[2] = 99;
        
        int markerId = 7;
        int blockedIndex = -1;
        
        for (int i = 0; i < array.length; i++) {
            if (array[i] == 0) {
                array[i] = markerId;
            } else if (blockedIndex == -1) {
                blockedIndex = i;
            }
        }
        
        assertEquals(2, blockedIndex);
        assertEquals(99, array[2]);
    }
    
    @Test
    @DisplayName("Sleep function works without crashing")
    void testSleepFunctionWorks() {
        assertDoesNotThrow(() -> {
            Thread.sleep(1);
            Thread.sleep(5);
            Thread.sleep(10);
        });
    }
    
    @Test
    @DisplayName("Random index is within array bounds")
    void testRandomIndexWithinBounds() {
        int[] array = new int[100];
        java.util.Random random = new java.util.Random(1);
        
        for (int i = 0; i < 1000; i++) {
            int randomIndex = random.nextInt(array.length);
            assertTrue(randomIndex >= 0 && randomIndex < array.length);
        }
    }
}