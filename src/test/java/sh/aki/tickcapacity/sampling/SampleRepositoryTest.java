package sh.aki.tickcapacity.sampling;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import sh.aki.tickcapacity.core.model.Sample;
import sh.aki.tickcapacity.core.model.TickSummary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SampleRepositoryTest {

    private static Sample sample(int players) {
        return new Sample(System.currentTimeMillis(), 10_000, players, new TickSummary(200, 5, 5, 8, 9, 10, 1000),
                20, 0.1, 0.2, 900, 1000, 4000, 1, 5, 100, 50, 10, 3);
    }

    @Test
    void rowCutOffByACrashDoesNotSwallowTheNext(@TempDir Path dir) throws IOException {
        Logger log = Logger.getLogger("test");
        new SampleRepository(dir, log).append(sample(3));
        Path file;
        try (Stream<Path> s = Files.list(dir)) {
            file = s.findFirst().orElseThrow();
        }
        String text = Files.readString(file);
        Files.writeString(file, text + text.lines().toList().getLast().substring(0, 20));
        SampleRepository restarted = new SampleRepository(dir, log);
        restarted.append(sample(4));
        restarted.append(sample(5));
        assertEquals(java.util.List.of(3, 4, 5),
                restarted.loadRecentDays(2).stream().map(Sample::players).sorted().toList());
    }

    @Test
    void futureFilesAndFutureRowsAreIgnored(@TempDir Path dir) throws IOException {
        var today = java.time.LocalDate.now();
        var repo = new SampleRepository(dir, Logger.getAnonymousLogger());
        String row = sh.aki.tickcapacity.core.storage.SampleCsv.encode(sample(5));
        Files.writeString(dir.resolve(today.plusDays(1) + ".csv"), row);
        Files.writeString(dir.resolve(today + ".csv"), row.replaceFirst("^[0-9]+", Long.toString(Long.MAX_VALUE)));
        assertEquals(0, repo.loadRecentDays(1).size());
    }
}
