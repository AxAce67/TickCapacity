package sh.aki.tickcapacity.core.storage;

import sh.aki.tickcapacity.core.model.Sample;
import sh.aki.tickcapacity.core.model.TickSummary;

import java.util.Locale;
import java.util.Optional;

/** New columns are only ever appended, so older files stay readable. */
public final class SampleCsv {

    public static final String HEADER = "epoch_ms,interval_ms,players,ticks,mspt_mean,mspt_p50,mspt_p95,"
            + "mspt_p99,mspt_max,tick_busy_ms,tps,process_cpu,system_cpu,main_thread_cpu_ms,heap_used_mb,"
            + "heap_max_mb,gc_count,gc_time_ms,loaded_chunks,entities,ticking_block_entities,new_chunks";

    /** Rows written before new_chunks existed. */
    private static final int MIN_COLUMNS = 21;

    private SampleCsv() {
    }

    public static String encode(Sample s) {
        TickSummary t = s.ticks();
        return String.join(",",
                Long.toString(s.epochMillis()),
                Long.toString(s.intervalMs()),
                Integer.toString(s.players()),
                Integer.toString(t.ticks()),
                num(t.meanMs()), num(t.p50Ms()), num(t.p95Ms()), num(t.p99Ms()), num(t.maxMs()), num(t.busyMs()),
                num(s.tps()),
                num(s.processCpu()), num(s.systemCpu()), num(s.mainThreadCpuMs()),
                Long.toString(s.heapUsedMb()), Long.toString(s.heapMaxMb()),
                Long.toString(s.gcCount()), Long.toString(s.gcTimeMs()),
                Integer.toString(s.loadedChunks()), Integer.toString(s.entities()),
                Integer.toString(s.tickingBlockEntities()),
                Integer.toString(s.newChunks()));
    }

    /** Empty for the header and for broken rows (e.g. a crash mid-write) instead of failing the file. */
    public static Optional<Sample> decode(String line) {
        if (line == null || line.isBlank() || line.startsWith("epoch_ms")) {
            return Optional.empty();
        }
        String[] c = line.split(",", -1);
        if (c.length < MIN_COLUMNS) {
            return Optional.empty();
        }
        try {
            long time = Long.parseLong(c[0]);
            long interval = Long.parseLong(c[1]);
            int players = Integer.parseInt(c[2]);
            if (time < 0 || interval <= 0 || players < 0) return Optional.empty();
            TickSummary ticks = new TickSummary(Integer.parseInt(c[3]), timing(c[4]), timing(c[5]), timing(c[6]),
                    timing(c[7]), timing(c[8]), timing(c[9]));
            if (ticks.ticks() < 0 || ticks.ticks() > 0 && !Double.isFinite(ticks.meanMs())) return Optional.empty();
            return Optional.of(new Sample(time, interval, players, ticks,
                    timing(c[10]), dbl(c[11]), dbl(c[12]), dbl(c[13]),
                    Long.parseLong(c[14]), Long.parseLong(c[15]), Long.parseLong(c[16]), Long.parseLong(c[17]),
                    Integer.parseInt(c[18]), Integer.parseInt(c[19]), Integer.parseInt(c[20]),
                    c.length > 21 && !c[21].isEmpty() ? Integer.parseInt(c[21]) : -1));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static String num(double v) {
        if (Double.isNaN(v)) {
            return "";
        }
        return String.format(Locale.ROOT, "%.4f", v);
    }

    private static double timing(String value) {
        double parsed = dbl(value);
        if (parsed < 0) throw new NumberFormatException("negative sample time");
        return parsed;
    }

    private static double dbl(String s) {
        if (s.isEmpty()) return Double.NaN;
        double v = Double.parseDouble(s);
        if (!Double.isFinite(v)) throw new NumberFormatException("non-finite sample");
        return v;
    }
}
