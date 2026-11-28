package cipherdesk.util;

import cipherdesk.core.EventLogger;
import cipherdesk.exceptions.FileAccessException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * ActivityLogger keeps a record of what happens in CipherDesk
 * (for example "User logged in") by adding one line per event to a text file,
 * with the date and time at the front of each line.
 * It implements the team's EventLogger interface, so any part of the app
 * that needs logging (like the GUI) can use it.
 */
public class ActivityLogger implements EventLogger {

    // The pattern for the date and time at the start of each line, e.g. 2026-11-28 15:30:00
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // The file where the log lines are stored
    private final Path logFile;

    /**
     * Creates a logger that writes to the given file.
     * @param fileName name of the log file, for example "activity.log"
     */
    public ActivityLogger(String fileName) {
        this.logFile = Paths.get(fileName);
    }

    /**
     * Adds one line "yyyy-MM-dd HH:mm:ss | event" to the end of the log file.
     * The file is created automatically if it does not exist yet.
     */
    @Override
    public void log(String event) {
        // Get the current date and time as text
        String time = LocalDateTime.now().format(TIME_FORMAT);

        // Replace any line breaks in the event with spaces, so each event stays on ONE line
        String safeEvent = (event == null) ? "" : event.replace("\r", " ").replace("\n", " ");

        // Build the full line, ending with a line break
        String line = time + " | " + safeEvent + System.lineSeparator();

        try {
            // CREATE = make the file if it is missing, APPEND = add to the end (don't overwrite)
            Files.writeString(logFile, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            // log() comes from the EventLogger interface, which does not allow
            // checked exceptions, so we cannot throw FileAccessException here.
            // A logging problem should never crash the app, so we just report it.
            System.err.println("ActivityLogger: could not write to " + logFile + ": " + e.getMessage());
        }
    }

    /**
     * Reads every line from the log file.
     * @return all log lines, or an empty list if nothing has been logged yet
     * @throws FileAccessException if the file exists but cannot be read
     */
    public List<String> readAll() throws FileAccessException {
        // If nothing has been logged yet, the file doesn't exist: return an empty list
        if (!Files.exists(logFile)) {
            return new ArrayList<>();
        }
        try {
            return Files.readAllLines(logFile, StandardCharsets.UTF_8);
        } catch (IOException e) {
            // Wrap the low-level IOException in our team's own exception, keeping the original as the "cause"
            throw new FileAccessException("Could not read log file: " + logFile, e);
        }
    }
}
