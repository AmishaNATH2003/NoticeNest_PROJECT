import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class MySqlTaskDao implements TaskDao {
    private final Connection connection;

    public MySqlTaskDao(Connection connection) throws SQLException {
        this.connection = connection;
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS notice_tasks (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        name VARCHAR(200) NOT NULL,
                        priority VARCHAR(6) NOT NULL,
                        due DATE,
                        completed BOOLEAN NOT NULL DEFAULT FALSE
                    ) CHARACTER SET utf8mb4
                    """);
        }
    }

    public List<Task> all() throws SQLException {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT id, name, priority, due, completed FROM notice_tasks ORDER BY id";
        try (var statement = connection.prepareStatement(sql);
             var rows = statement.executeQuery()) {
            while (rows.next()) {
                Date due = rows.getDate("due");
                tasks.add(new Task(rows.getLong("id"), rows.getString("name"),
                        Task.Priority.valueOf(rows.getString("priority")),
                        due == null ? null : due.toLocalDate(), rows.getBoolean("completed")));
            }
        }
        return tasks;
    }

    private void bind(PreparedStatement statement, Task task) throws SQLException {
        statement.setString(1, task.name());
        statement.setString(2, task.priority().name());
        statement.setObject(3, task.due(), Types.DATE);
        statement.setBoolean(4, task.completed());
    }

    public long add(Task task) throws SQLException {
        String sql = "INSERT INTO notice_tasks (name, priority, due, completed) VALUES (?, ?, ?, ?)";
        try (var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, task);
            statement.executeUpdate();
            try (var keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Missing task ID");
                return keys.getLong(1);
            }
        }
    }

    public void update(Task task) throws SQLException {
        String sql = "UPDATE notice_tasks SET name=?, priority=?, due=?, completed=? WHERE id=?";
        try (var statement = connection.prepareStatement(sql)) {
            bind(statement, task);
            statement.setLong(5, task.id());
            statement.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        try (var statement = connection.prepareStatement("DELETE FROM notice_tasks WHERE id=?")) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }
}
