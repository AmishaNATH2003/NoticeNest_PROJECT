import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public interface TaskDao {
    List<Task> all() throws IOException, SQLException;
    long add(Task task) throws IOException, SQLException;
    void update(Task task) throws IOException, SQLException;
    void delete(long id) throws IOException, SQLException;
}
