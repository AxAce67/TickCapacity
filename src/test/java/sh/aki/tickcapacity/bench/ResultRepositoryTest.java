package sh.aki.tickcapacity.bench;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ResultRepositoryTest {
    @Test
    void looksPastTwentyOneUnusableRunsAndPreservesIds(@TempDir Path dir) throws Exception {
        var repository = new ResultRepository(dir, Logger.getAnonymousLogger());
        String id = "2026-12-30_000000";
        String json = """
                {"id":"2026-12-30_000000","status":"COMPLETED","parameters":{},"hardware":{},
                 "stages":[],"estimate":{"confidence":"HIGH"}}
                """;
        var valid = ResultRepository.GSON.fromJson(json, BenchmarkResult.class);
        Path saved = repository.save(valid);
        assertThrows(java.nio.file.FileAlreadyExistsException.class, () -> repository.save(valid));
        assertTrue(Files.size(saved) > 0);
        for (int i = 1; i <= 21; i++)
            Files.writeString(dir.resolve(id + "-" + i + ".json"), json.replace("HIGH", "INSUFFICIENT"));
        assertEquals(id, repository.latestUsable().orElseThrow().id());
    }

    @Test
    void changedPopulationInvalidatesOnlyTheActiveWindow() {
        assertNull(BenchmarkRunner.populationChange(2, 2, false));
        assertNotNull(BenchmarkRunner.populationChange(1, 0, false));
        assertNotNull(BenchmarkRunner.populationChange(2, 3, false));
        assertNotNull(BenchmarkRunner.populationChange(1, 1, true));
    }
}
