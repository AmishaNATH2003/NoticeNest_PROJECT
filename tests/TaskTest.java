import java.nio.file.Files;
import java.time.LocalDate;

public class TaskTest {
    public static void main(String[] args) throws Exception {
        var dir = Files.createTempDirectory("notice-test");
        var file = dir.resolve("tasks.properties");
        try {
            var tasks = new TaskService(new FileTaskDao(file));
            var today = LocalDate.now();
            long first = tasks.add("Read = अध्याय", Task.Priority.LOW, null);
            long second = tasks.add("Review SQL", Task.Priority.HIGH, today.minusDays(1));
            assert tasks.list("", "pending", "priority").get(0).id() == second;
            assert tasks.list("", "", "due").get(0).id() == second;
            assert tasks.list("sql", "overdue", "").size() == 1;
            tasks.complete(second);
            tasks.edit(tasks.find(second), "Review joins", Task.Priority.MEDIUM, today);
            tasks = new TaskService(new FileTaskDao(file));
            assert tasks.find(first).name().equals("Read = अध्याय");
            assert tasks.find(second).completed();
            assert tasks.find(second).due().equals(today);
            assert tasks.list("JOIN", "completed", "").size() == 1;
            assert tasks.list("", "overdue", "").isEmpty();
            tasks.delete(second);
            tasks = new TaskService(new FileTaskDao(file));
            assert tasks.list("", "", "").size() == 1;
            long third = tasks.add("Plan", Task.Priority.HIGH, today);
            assert third > second;
            assert !tasks.find(third).overdue(today);
            try {
                tasks.add("  ", Task.Priority.HIGH, null);
                throw new AssertionError("Accepted blank name");
            } catch (IllegalArgumentException expected) {
                // Blank names are rejected before writing.
            }
            System.out.println("Task tests passed");
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(dir);
        }
    }
}
