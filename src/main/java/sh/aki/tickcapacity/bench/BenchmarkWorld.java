package sh.aki.tickcapacity.bench;

import net.kyori.adventure.util.TriState;
import org.bukkit.Chunk;
import org.bukkit.Difficulty;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import sh.aki.tickcapacity.compat.ServerCompat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.DoubleSupplier;
import java.util.logging.Level;
import java.util.stream.Stream;

/**
 * The dedicated benchmark world. A marker file identifies worlds created by this plugin; any other world
 * with the configured name is left alone.
 */
final class BenchmarkWorld {

    private static final String MARKER = "tickcapacity-benchmark.marker";
    /** Upper bound for waiting on chunk writes before a world that is to be deleted gets unloaded. */
    private static final int RELEASE_MAX_SECONDS = 120;
    private static final int RELEASE_CHUNK_THRESHOLD = 64;
    private static final int RELEASE_STEP_TICKS = 5;
    private static final int RELEASE_FAST_CHUNKS = 1024;
    private static final int RELEASE_SLOW_CHUNKS = 64;
    private static final int RELEASE_MAX_PAUSE_STEPS = 2;

    private final Plugin plugin;
    private final Server server;
    private final Executor io;
    private final DoubleSupplier heapUsed;
    private World releasing;
    private boolean deleting;
    private BukkitTask release;
    private final AtomicInteger deletingFolders = new AtomicInteger();

    BenchmarkWorld(Plugin plugin, Executor io, DoubleSupplier heapUsed) {
        this.heapUsed = heapUsed;
        this.plugin = plugin;
        this.server = plugin.getServer();
        this.io = io;
    }

    /** True if a folder with this name exists but was not created by the plugin. */
    boolean conflicts(String name) {
        World loaded = server.getWorld(name);
        if (loaded != null) {
            return !Files.exists(ServerCompat.worldFolder(loaded).resolve(MARKER));
        }
        List<Path> folders = folders(server.getWorldContainer().toPath(), name);
        return !folders.isEmpty() && folders.stream().noneMatch(f -> Files.exists(f.resolve(MARKER)));
    }

    /** Folders that hold a world of this name: its own up to 1.21, one inside the main world's since 26.1. */
    static List<Path> folders(Path container, String name) {
        List<Path> found = new ArrayList<>();
        if (Files.isDirectory(container.resolve(name))) {
            found.add(container.resolve(name));
        }
        String id = name.toLowerCase(Locale.ROOT).replace(' ', '_');
        try (Stream<Path> worlds = Files.list(container)) {
            worlds.map(w -> w.resolve("dimensions").resolve("minecraft").resolve(id)).filter(Files::isDirectory).forEach(found::add);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return found;
    }

    boolean isReleasing() {
        return deletingFolders.get() > 0 || releasing != null && server.getWorld(releasing.getUID()) != null;
    }

    /**
     * Loads or creates the world and prepares it for measuring.
     *
     * @return null if a world with that name exists and is not ours
     */
    World open(String name, long seed) {
        // Before creating it: afterwards a world that was there already looks like a new one.
        if (conflicts(name)) {
            return null;
        }
        World existing = server.getWorld(name);
        World world = existing != null ? existing : server.createWorld(new WorldCreator(name)
                .seed(seed)
                .environment(World.Environment.NORMAL)
                .type(WorldType.NORMAL)
                // Virtual players load their own chunks. Preparing spawn here stalls the server thread.
                .keepSpawnLoaded(TriState.FALSE)
                .generateStructures(false)); // villages would add villagers we do not control
        if (world == null) {
            return null;
        }
        Path folder = ServerCompat.worldFolder(world);
        if (!Files.exists(folder.resolve(MARKER))) {
            try {
                Files.writeString(folder.resolve(MARKER), "Created by TickCapacity for benchmarking. Safe to delete.\n");
            } catch (IOException e) {
                plugin.getLogger().log(Level.WARNING, "Could not write benchmark marker", e);
            }
        }
        world.setDifficulty(Difficulty.NORMAL); // peaceful would remove the hostile mobs
        for (ServerCompat.Rule rule : ServerCompat.Rule.values()) {
            if (!ServerCompat.setRule(world, rule, false)) {
                plugin.getLogger().warning("Could not set game rule " + rule + " in the benchmark world");
            }
        }
        world.setTime(18000); // night, so zombies and skeletons do not burn
        world.setStorm(false);
        return world;
    }

    /**
     * Releases the world after a run.
     *
     * <p>Unloading a world blocks the main thread until every queued chunk write is done, which after a
     * benchmark can take 10-20 seconds. A kept world is therefore left loaded: once its tickets are
     * gone the server unloads the chunks in the background and the next run reuses it. A world that is to be deleted
     * is unloaded only after its chunk count has been low for a while.
     */
    void release(World world, boolean delete, boolean now) {
        releasing = world;
        deleting = delete;
        if (now) {
            releaseNow();
            return;
        }
        letGo(world, () -> {
            if (delete) {
                drain(world);
            } else {
                releasing = null;
            }
        });
    }

    /**
     * Gives the chunks back a few at a time and then runs {@code after}. Every chunk that unloads is held in
     * memory until it is written, so letting go of thousands at once can fill a small heap.
     */
    void letGo(World world, Runnable after) {
        stopRelease();
        Deque<long[]> held = new ArrayDeque<>();
        for (Chunk c : world.getPluginChunkTickets().getOrDefault(plugin, List.of())) {
            held.add(new long[]{c.getX(), c.getZ()});
        }
        int[] paused = {0};
        release = server.getScheduler().runTaskTimer(plugin, () -> {
            int step = chunksToLetGo(heapUsed.getAsDouble());
            // Used memory includes garbage, so a high value alone must not stop this for good.
            if (step == 0 && paused[0]++ < RELEASE_MAX_PAUSE_STEPS) {
                return;
            }
            paused[0] = 0;
            for (int i = Math.max(step, RELEASE_SLOW_CHUNKS); i > 0 && !held.isEmpty(); i--) {
                long[] c = held.poll();
                world.removePluginChunkTicket((int) c[0], (int) c[1], plugin);
            }
            if (held.isEmpty()) {
                stopRelease();
                world.removePluginChunkTickets(plugin);
                after.run();
            }
        }, 1L, RELEASE_STEP_TICKS);
    }

    /** How many chunks to give back in one step, by how full the heap is (0 to 1). 0 means wait. */
    static int chunksToLetGo(double heapUsed) {
        return heapUsed < 0.6 ? RELEASE_FAST_CHUNKS : heapUsed >= 0.85 ? 0 : RELEASE_SLOW_CHUNKS;
    }

    private void stopRelease() {
        if (release != null) {
            release.cancel();
            release = null;
        }
    }

    private void drain(World world) {
        int drainSeconds = Math.clamp(world.getChunkCount() / 1000 + 5, 5, 60);
        int[] waited = {0};
        int[] quiet = {0};
        release = server.getScheduler().runTaskTimer(plugin, () -> {
            waited[0]++;
            if (server.getWorld(world.getUID()) == null) {
                releasing = null;
                stopRelease();
                return;
            }
            quiet[0] = world.getChunkCount() <= RELEASE_CHUNK_THRESHOLD ? quiet[0] + 1 : 0;
            if (quiet[0] >= drainSeconds || waited[0] >= RELEASE_MAX_SECONDS) {
                stopRelease();
                unload(world, true);
                releasing = null;
            }
        }, 20L, 20L);
    }

    /** Finishes a pending release immediately (plugin disable). */
    void releaseNow() {
        stopRelease();
        if (releasing != null && server.getWorld(releasing.getUID()) != null) {
            releasing.removePluginChunkTickets(plugin);
            if (deleting) {
                unload(releasing, true);
            }
        }
        releasing = null;
    }

    private void unload(World world, boolean delete) {
        Path folder = ServerCompat.worldFolder(world);
        boolean unloaded = server.unloadWorld(world, !delete);
        if (unloaded && delete && Files.exists(folder.resolve(MARKER))) {
            deletingFolders.incrementAndGet(); // a new run must not create the world while its folder is going
            io.execute(() -> {
                try {
                    deleteRecursively(folder);
                } finally {
                    deletingFolders.decrementAndGet();
                }
            });
        }
    }

    private void deleteRecursively(Path root) {
        try (Stream<Path> walk = Files.walk(root)) {
            for (Path p : walk.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(p);
            }
        } catch (IOException | UncheckedIOException e) {
            plugin.getLogger().log(Level.WARNING, "Could not delete benchmark world " + root, e);
        }
    }
}
