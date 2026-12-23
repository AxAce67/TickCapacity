package sh.aki.tickcapacity.monitor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TickMonitorTest {

    private static final long MS = 1_000_000L;

    /** @return when the last tick ended */
    private static long ticks(TickMonitor m, long from, int count, long everyMs) {
        long now = from;
        for (int i = 0; i < count; i++) {
            now += everyMs * MS;
            m.tick(5, now);
        }
        return now;
    }

    @Test
    void pauseDoesNotCountAsSlowTicks() {
        TickMonitor m = new TickMonitor();
        long paused = ticks(m, 0, 400, 50);
        assertEquals(20, m.tps(5, paused + 60_000 * MS), 0.01, "while paused");
        long now = ticks(m, paused + 600_000 * MS, 60, 50);
        assertEquals(20, m.tps(5, now), 0.01);
        assertEquals(20, m.tps(60, now), 0.01);
    }

    @Test
    void slowTicksStillCount() {
        TickMonitor m = new TickMonitor();
        long now = ticks(m, 0, 200, 100);
        assertEquals(10, m.tps(5, now), 0.1);
        m.tick(8000, now + 8000 * MS); // one tick that took 8 seconds is lag, not a pause
        assertTrue(m.tps(5, now + 8000 * MS) < 10);
    }

    @Test
    void recentSinceLeavesOutEarlierTicks() {
        TickMonitor m = new TickMonitor();
        ticks(m, 0, 50, 50);
        long mark = m.totalTicks();
        assertTrue(m.recentSince(5, mark).isEmpty());
        assertTrue(m.recentSince(5, mark + 1).isEmpty());
        ticks(m, 10_000 * MS, 7, 50);
        assertEquals(7, m.recentSince(5, mark).ticks());
    }
}
