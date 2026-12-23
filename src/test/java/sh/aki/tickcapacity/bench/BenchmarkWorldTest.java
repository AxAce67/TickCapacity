package sh.aki.tickcapacity.bench;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BenchmarkWorldTest {

    @TempDir
    Path container;

    @Test
    void findsWorldsInBothLayouts() throws IOException {
        Files.createDirectories(container.resolve("world/dimensions/minecraft/overworld"));
        assertEquals(List.of(), BenchmarkWorld.folders(container, "My Bench"));
        Path inside = Files.createDirectories(container.resolve("world/dimensions/minecraft/my_bench"));
        assertEquals(List.of(inside), BenchmarkWorld.folders(container, "My Bench"));
        Path own = Files.createDirectories(container.resolve("My Bench"));
        assertEquals(List.of(own, inside), BenchmarkWorld.folders(container, "My Bench"));
    }

    @Test
    void letsGoOfChunksSlowlyWhenMemoryIsShort() {
        assertTrue(BenchmarkWorld.chunksToLetGo(0.3) > BenchmarkWorld.chunksToLetGo(0.7));
        assertTrue(BenchmarkWorld.chunksToLetGo(0.7) > 0);
        assertEquals(0, BenchmarkWorld.chunksToLetGo(0.9));
    }
}
