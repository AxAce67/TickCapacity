package sh.aki.tickcapacity.report;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ReportWriterTest {
    @Test
    void sameSecondAndLanguageCannotOverwriteReports(@TempDir Path dir) throws Exception {
        var time = LocalDateTime.of(2026, 12, 30, 1, 2);
        var a = ReportWriter.writePair(dir, time, Locale.JAPANESE, "one", "ichi");
        var b = ReportWriter.writePair(dir, time, Locale.ENGLISH, "two", "ni");
        var c = ReportWriter.writePair(dir, time, Locale.JAPANESE, "three", "san");
        assertEquals("one", Files.readString(a.markdown()));
        assertEquals("ni", Files.readString(b.html()));
        assertEquals("three", Files.readString(c.markdown()));
        try (var files = Files.list(dir)) { assertEquals(6, files.count()); }
    }
}
