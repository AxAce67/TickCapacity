package sh.aki.tickcapacity.bench;

import org.bukkit.Server;
import sh.aki.tickcapacity.compat.ServerCompat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.OptionalInt;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Keeps an empty server from pausing during a benchmark. The server writes the setting to server.properties at
 * once, so the original value is also kept in a file: after a crash it is put back at the next start.
 */
final class PauseGuard {

    private final Server server;
    private final Path file;
    private final Logger logger;
    /** Above 0 while pausing is off because of us. */
    private int original;

    PauseGuard(Server server, Path file, Logger logger) {
        this.server = server;
        this.file = file;
        this.logger = logger;
    }

    void disablePausing() {
        OptionalInt current = ServerCompat.pauseWhenEmptySeconds(server);
        if (current.isEmpty() || current.getAsInt() <= 0) {
            return; // never pauses
        }
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, Integer.toString(current.getAsInt()), StandardCharsets.UTF_8);
        } catch (IOException e) {
            logger.log(Level.WARNING, "Could not write " + file, e);
        }
        ServerCompat.setPauseWhenEmptySeconds(server, 0);
        original = current.getAsInt();
    }

    void restore() {
        if (original > 0) {
            ServerCompat.setPauseWhenEmptySeconds(server, original);
            original = 0;
            delete();
        }
    }

    /** At startup: puts back what a benchmark cut short by a crash left behind. */
    void recover() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            int seconds = Integer.parseInt(Files.readString(file, StandardCharsets.UTF_8).trim());
            // Anything but 0 was set by someone since.
            if (seconds > 0 && ServerCompat.pauseWhenEmptySeconds(server).orElse(-1) == 0) {
                ServerCompat.setPauseWhenEmptySeconds(server, seconds);
                logger.info("Set pause-when-empty-seconds back to " + seconds
                        + " after a benchmark that did not finish");
            }
        } catch (IOException | NumberFormatException e) {
            logger.log(Level.WARNING, "Could not read " + file, e);
        }
        delete();
    }

    private void delete() {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            logger.log(Level.WARNING, "Could not delete " + file, e);
        }
    }
}
