import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {

    // поиск студентов, в имени которых есть заданный фрагмент (одна таблица)
    public List<Student> findByName(String part) throws SQLException {
        String sql = "SELECT id, name, age, group_name FROM students WHERE name LIKE ?";
        // подстановочные знаки добавляем к параметру, а не к запросу
        return query(sql, "%" + part + "%");
    }

    // поиск студентов, записанных на курс с заданным названием (три таблицы)
    public List<Student> findByCourse(String courseTitle) throws SQLException {
        String sql = "SELECT s.id, s.name, s.age, s.group_name "
                + "FROM students s "
                + "JOIN enrollments e ON e.student_id = s.id "
                + "JOIN courses c ON c.id = e.course_id "
                + "WHERE c.title = ? "
                + "ORDER BY s.name";
        return query(sql, courseTitle);
    }

    // выполнение запроса с одним параметром и преобразование строк в студентов
    private List<Student> query(String sql, String param) throws SQLException {
        List<Student> result = new ArrayList<>();
        // соединение и запрос закрываются автоматически
        try (Connection conn = Database.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Student(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getInt("age"),
                            rs.getString("group_name")));
                }
            }
        }
        return result;
    }
}