package sh.aki.tickcapacity.bench;

/** One sample per second. The post-GC reading may be stale, so check current use as well. */
final class HeapPressure {
    enum Level { NORMAL, SUSTAINED, CRITICAL }

    private static final double MEMORY_USED_LIMIT = 0.90;
    private static final double MEMORY_AFTER_GC_LIMIT = 0.80;
    private static final int MEMORY_SUSTAIN_SECONDS = 10;
    private static final double MEMORY_CRITICAL = 0.97;
    private static final int MEMORY_CRITICAL_SECONDS = 3;

    private int highSeconds;
    private int criticalSeconds;

    Level sample(double used, double afterGc) {
        criticalSeconds = used >= MEMORY_CRITICAL ? criticalSeconds + 1 : 0;
        if (criticalSeconds >= MEMORY_CRITICAL_SECONDS) return Level.CRITICAL;
        boolean high = used >= MEMORY_USED_LIMIT && (Double.isNaN(afterGc) || afterGc >= MEMORY_AFTER_GC_LIMIT);
        highSeconds = high ? highSeconds + 1 : 0;
        if (highSeconds < MEMORY_SUSTAIN_SECONDS) return Level.NORMAL;
        highSeconds = 0;
        return Level.SUSTAINED;
    }
}
