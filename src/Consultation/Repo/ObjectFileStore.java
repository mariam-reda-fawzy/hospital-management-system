package Consultation.Repo;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ObjectFileStore<T extends Serializable> {
    private final Path file;

    public ObjectFileStore(Path file) {
        this.file = Objects.requireNonNull(file);
    }

    @SuppressWarnings("unchecked")
    public synchronized List<T> readAll() throws IOException {
        if (!Files.exists(file)) return new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
            return (List<T>) in.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Stored data has an incompatible format!!!", e);
        }
    }

    public synchronized void writeAll(List<T> values) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
            out.writeObject(new ArrayList<>(values));
        }
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
