import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class main {
    private final Scanner input = new Scanner(System.in);
    private final TaskService tasks;

    private main(TaskDao dao) {
        tasks = new TaskService(dao);
    }

    public static void main(String[] args) {
        try {
            String url = System.getenv("NOTICENEST_DB_URL");
            if (url != null && !url.isBlank()) {
                try (var connection = java.sql.DriverManager.getConnection(url,
                        System.getenv("NOTICENEST_DB_USER"), System.getenv("NOTICENEST_DB_PASSWORD"))) {
                    new main(new MySqlTaskDao(connection)).run();
                }
                return;
            }
            Path file = Path.of(System.getProperty("user.home"), ".noticenest", "tasks.properties");
            new main(new FileTaskDao(file)).run();
        } catch (SQLException e) {
            System.err.println("Check MySQL settings and Connector/J. SQL state: " + e.getSQLState());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Cannot open NoticeNest: " + e.getMessage());
            System.exit(1);
        }
    }

    private String ask(String prompt) {
        System.out.print(prompt + ": ");
        return input.nextLine().strip();
    }

    private long id() {
        return Long.parseLong(ask("Task ID"));
    }
         
    private void run() {
        System.out.println("NoticeNest");
        while (true) {
            System.out.println("\n1 Add | 2 List | 3 Delete | 4 Complete | 5 Exit | 6 Edit | 7 Search");
            try {
                switch (ask("Choose")) {
                    case "1" -> edit(null);
                    case "2" -> show(tasks.list("", "", ""));
                    case "3" -> {
                        Task task = tasks.find(id());
                        if (ask("Delete " + task.name() + "? [y/N]").equalsIgnoreCase("y")) {
                            tasks.delete(task.id());
                            System.out.println("Deleted.");
                        }
                    }
                    case "4" -> {
                        tasks.complete(id());
                        System.out.println("Completed.");
                    }
                    case "5" -> { return; }
                    case "6" -> edit(tasks.find(id()));
                    case "7" -> show(tasks.list(ask("Keyword [any]"),
                            ask("Status [all], pending, completed or overdue").toLowerCase(Locale.ROOT),
                            ask("Sort by [id], priority or due").toLowerCase(Locale.ROOT)));
                    default -> System.out.println("Choose 1 to 7.");
                }
            } catch (NoSuchElementException end) {
                return;
            } catch (NumberFormatException e) {
                System.out.println("Enter a numeric task ID.");
            } catch (DateTimeParseException e) {
                System.out.println("Enter a valid date as YYYY-MM-DD.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            } catch (IOException e) {
                System.err.println("File error: " + e.getMessage());
            } catch (SQLException e) {
                System.err.println("Database error. Check the connection and retry. SQL state: " + e.getSQLState());
            }
        }
    }

    private void edit(Task original) throws IOException, SQLException {
        if (original != null) {
            show(List.of(original));
            System.out.println("Press Enter to keep a value. Use - to remove the deadline.");
        }
        String name = ask("Task name");
        if (name.isEmpty() && original != null) name = original.name();
        Task.Priority priority = switch (ask("Priority (1 High, 2 Medium, 3 Low)")) {
            case "1" -> Task.Priority.HIGH;
            case "2" -> Task.Priority.MEDIUM;
            case "3" -> Task.Priority.LOW;
            case "" -> original == null ? Task.Priority.MEDIUM : original.priority();
            default -> throw new IllegalArgumentException("Choose priority 1 to 3.");
        };
        String date = ask("Due date (YYYY-MM-DD, optional)");
        LocalDate due = switch (date) {
            case "" -> original == null ? null : original.due();
            case "-" -> null;
            default -> LocalDate.parse(date);
        };
        if (original == null) {
            System.out.println("Added #" + tasks.add(name, priority, due));
        } else {
            tasks.edit(original, name, priority, due);
            System.out.println("Updated.");
        }
    }

    private void show(List<Task> results) {
        if (results.isEmpty()) System.out.println("No matching tasks.");
        for (Task task : results) {
            String status = task.completed() ? "Completed" : "Pending";
            if (task.overdue(LocalDate.now())) status = "Overdue";
            System.out.printf("#%d %s | %s | %s | %s%n", task.id(), task.name(),
                    task.priority(), Objects.toString(task.due(), "No deadline"), status);
        }
    }
}
