import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

// One local session owns the file. Publish changes only after the write succeeds.
public final class FileTaskDao implements TaskDao {
    private final Path file;
    private final Map<Long, Task> tasks = new TreeMap<>();
    private long nextId = 1;

    public FileTaskDao(Path file) throws IOException {
        this.file = file.toAbsolutePath();
        if (Files.notExists(file)) return;

        Properties data = new Properties();
        try (var reader = Files.newBufferedReader(file)) {
            data.load(reader);
            nextId = Long.parseLong(data.getProperty("nextId"));
            if (nextId < 1) throw new IllegalArgumentException();
            for (String key : data.stringPropertyNames()) {
                if (!key.endsWith(".name")) continue;
                String prefix = key.substring(0, key.length() - 4);
                long id = Long.parseLong(prefix.substring(0, prefix.length() - 1));
                if (id < 1 || id >= nextId) throw new IllegalArgumentException();
                String due = data.getProperty(prefix + "due");
                String done = data.getProperty(prefix + "done");
                if (!"true".equals(done) && !"false".equals(done)) throw new IllegalArgumentException();
                tasks.put(id, new Task(id, data.getProperty(key),
                        Task.Priority.valueOf(data.getProperty(prefix + "priority")),
                        due.isEmpty() ? null : LocalDate.parse(due), Boolean.parseBoolean(done)));
            }
        } catch (RuntimeException e) {
            throw new IOException("Cannot read tasks from " + file, e);
        }
    }

    public List<Task> all() {
        return List.copyOf(tasks.values());
    }

    public long add(Task task) throws IOException {
        long id = nextId;
        save(new Task(id, task.name(), task.priority(), task.due(), task.completed()), id, id + 1);
        return id;
    }

    public void update(Task task) throws IOException {
        save(task, task.id(), nextId);
    }

    public void delete(long id) throws IOException {
        save(null, id, nextId);
    }

    private void save(Task replacement, long id, long next) throws IOException {
        var changed = new TreeMap<>(tasks);
        if (replacement == null) changed.remove(id);
        else changed.put(id, replacement);

        Properties data = new Properties();
        data.setProperty("nextId", Long.toString(next));
        for (Task task : changed.values()) {
            String key = task.id() + ".";
            data.setProperty(key + "name", task.name());
            data.setProperty(key + "priority", task.priority().name());
            data.setProperty(key + "due", Objects.toString(task.due(), ""));
            data.setProperty(key + "done", Boolean.toString(task.completed()));
        }

        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "tasks", ".tmp");
        try {
            try (var writer = Files.newBufferedWriter(temp)) {
                data.store(writer, "NoticeNest");
            }
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
        tasks.clear();
        tasks.putAll(changed);
        nextId = next;
    }
}
