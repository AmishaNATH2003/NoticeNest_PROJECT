import java.sql.DriverManager;
import java.time.LocalDate;

public class MySqlTest {
    public static void main(String[] args) throws Exception {
        String url = System.getenv("NOTICENEST_DB_URL");
        if (url == null || !url.startsWith("jdbc:mysql:")) {
            throw new IllegalArgumentException("Set NOTICENEST_DB_URL to a test database");
        }
        try (var connection = DriverManager.getConnection(url, System.getenv("NOTICENEST_DB_USER"),
                System.getenv("NOTICENEST_DB_PASSWORD"))) {
            var dao = new MySqlTaskDao(connection);
            connection.setAutoCommit(false);
            try {
                var tasks = new TaskService(dao);
                long id = tasks.add("Tomorrow's work", Task.Priority.HIGH, null);
                assert tasks.find(id).due() == null;
                LocalDate due = LocalDate.now().plusDays(1);
                tasks.edit(tasks.find(id), "Review", Task.Priority.LOW, due);
                tasks.complete(id);
                assert tasks.find(id).completed();
                assert due.equals(tasks.find(id).due());
                tasks.delete(id);
                assert dao.all().stream().noneMatch(t -> t.id() == id);
                System.out.println("MySQL tests passed");
            } finally {
                connection.rollback();
            }
        }
    }
}
