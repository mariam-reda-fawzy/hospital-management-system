package Appointment.Ids;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Properties;

/**
 * Persistent, cross-instance ID sequence generator. A separate lock file and atomic
 * replacement prevent two application instances from reserving the same sequence.
 */
@SuppressWarnings("try")
public class IdGenerator {
    private static final Object JVM_LOCK = new Object();
    private final Path sequenceFile;
    private final Path lockFile;

    public IdGenerator(String sequenceFilePath) throws IOException {
        this(Paths.get(sequenceFilePath));
    }

    public IdGenerator(Path sequenceFile) throws IOException {
        this.sequenceFile = sequenceFile.toAbsolutePath();
        Path parent = this.sequenceFile.getParent();
        if (parent != null) Files.createDirectories(parent);
        this.lockFile = this.sequenceFile.resolveSibling(this.sequenceFile.getFileName() + ".lock");
        if (!Files.exists(this.sequenceFile)) {
            synchronized (JVM_LOCK) {
                try (FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                     FileLock ignored = channel.lock()) {
                    if (!Files.exists(this.sequenceFile)) writeProperties(new Properties());
                }
            }
        }
    }

    public String nextPatientId() throws IOException { return nextId("PAT"); }
    public String nextDoctorId() throws IOException { return nextId("DOC"); }
    public String nextAppointmentId() throws IOException { return nextId("APT"); }

    /** Reserves and persists the next ID, e.g. nextId("APT") returns "APT-1". */
    public String nextId(String prefix) throws IOException {
        validatePrefix(prefix);
        synchronized (JVM_LOCK) {
            try (FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 FileLock ignored = channel.lock()) {
                Properties properties = readProperties();
                String key = prefix + ".next";
                int next = parseCounter(properties.getProperty(key), prefix);
                if (next == Integer.MAX_VALUE) throw new IOException("ID sequence exhausted for " + prefix);
                properties.setProperty(key, Integer.toString(next + 1));
                writeProperties(properties); // Persist reservation before returning the ID.
                return prefix + "-" + next;
            }
        }
    }

    /** Raises a sequence to at least maxExisting + 1 after a repository loads its records. */
    public void ensureNextAtLeast(String prefix, int nextValue) throws IOException {
        validatePrefix(prefix);
        if (nextValue < 1) return;
        if (nextValue == Integer.MAX_VALUE) throw new IOException("ID sequence exhausted for " + prefix);
        synchronized (JVM_LOCK) {
            try (FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 FileLock ignored = channel.lock()) {
                Properties properties = readProperties();
                int current = parseCounter(properties.getProperty(prefix + ".next"), prefix);
                if (nextValue > current) {
                    properties.setProperty(prefix + ".next", Integer.toString(nextValue));
                    writeProperties(properties);
                }
            }
        }
    }

    private Properties readProperties() throws IOException {
        Properties properties = new Properties();
        if (Files.exists(sequenceFile)) {
            try (java.io.Reader reader = Files.newBufferedReader(sequenceFile, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        }
        return properties;
    }

    private void writeProperties(Properties properties) throws IOException {
        Path temp = sequenceFile.resolveSibling(sequenceFile.getFileName() + ".tmp");
        try (java.io.Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            properties.store(writer, "Persistent Smart Hospital ID sequences. Do not delete while records exist.");
        }
        try {
            Files.move(temp, sequenceFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, sequenceFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static int parseCounter(String value, String prefix) throws IOException {
        if (value == null) return 1;
        try {
            int parsed = Integer.parseInt(value);
            if (parsed < 1) throw new NumberFormatException("not positive");
            return parsed;
        } catch (NumberFormatException e) {
            throw new IOException("Invalid saved ID counter for " + prefix + ". Do not reset it manually.", e);
        }
    }

    private static void validatePrefix(String prefix) {
        if (prefix == null || !prefix.matches("[A-Z]{2,8}"))
            throw new IllegalArgumentException("ID prefix must contain 2-8 uppercase English letters.");
    }

    /** Returns the numeric suffix, or 0 if the ID does not match the prefix-number format. */
    public static int numericSuffix(String id, String prefix) {
        if (id == null || prefix == null || !id.matches(java.util.regex.Pattern.quote(prefix) + "-[1-9][0-9]*")) return 0;
        try { return Integer.parseInt(id.substring(prefix.length() + 1)); }
        catch (NumberFormatException e) { return Integer.MAX_VALUE; }
    }
}
