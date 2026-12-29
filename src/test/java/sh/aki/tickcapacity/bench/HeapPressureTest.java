package sh.aki.tickcapacity.bench;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeapPressureTest {
    @Test
    void transientSpikesAndStaleReadingsDoNotEndARun() {
        var p = new HeapPressure();
        for (int i = 0; i < 12; i++) assertEquals(HeapPressure.Level.NORMAL, p.sample(.91, .70));
        for (int i = 0; i < 9; i++) assertEquals(HeapPressure.Level.NORMAL, p.sample(.90, Double.NaN));
        assertEquals(HeapPressure.Level.SUSTAINED, p.sample(.90, .80));
        assertEquals(HeapPressure.Level.NORMAL, p.sample(.91, .81));
    }

    @Test
    void threeConsecutiveCriticalSamplesOverridePostGcReading() {
        var p = new HeapPressure();
        for (double used : new double[]{.98, .99, .70, .97, .97})
            assertEquals(HeapPressure.Level.NORMAL, p.sample(used, .5));
        assertEquals(HeapPressure.Level.CRITICAL, p.sample(.97, .5));
    }
}
