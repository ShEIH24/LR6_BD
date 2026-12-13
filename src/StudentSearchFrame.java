import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

public class StudentSearchFrame extends JFrame {
    // слой доступа к базе
    private final StudentDao dao = new StudentDao();

    // поле ввода части имени
    private final JTextField nameField = new JTextField(20);
    // кнопки поиска
    private final JButton searchButton = new JButton("Найти");
    private final JButton mathButton = new JButton("Студенты курса «Математика»");
    // строка состояния
    private final JLabel status = new JLabel("Введите часть имени и нажмите «Найти»");

    // модель таблицы, редактирование ячеек запрещено
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Имя", "Возраст", "Группа"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public StudentSearchFrame() {
        super("ЛР6. База данных - Студенты");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // верхняя панель с полем поиска и кнопками
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.add(new JLabel("Имя содержит:"));
        top.add(nameField);
        top.add(searchButton);
        top.add(mathButton);

        // настройка таблицы
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(650, 300));

        status.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 10));

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        // поиск по имени по кнопке или по нажатию enter в поле
        searchButton.addActionListener(e -> searchByName());
        nameField.addActionListener(e -> searchByName());
        // поиск студентов курса математика
        mathButton.addActionListener(e -> searchByCourse("Математика"));

        pack();
        // окно по центру экрана
        setLocationRelativeTo(null);
    }

    // запуск поиска по части имени
    private void searchByName() {
        String part = nameField.getText().trim();
        runSearch(() -> dao.findByName(part), "Поиск по имени \"" + part + "\"");
    }

    // запуск поиска студентов заданного курса
    private void searchByCourse(String title) {
        runSearch(() -> dao.findByCourse(title), "Курс \"" + title + "\"");
    }

    // выполнение запроса в фоновом потоке и вывод результата в таблицу
    private void runSearch(Callable<List<Student>> query, String description) {
        setButtonsEnabled(false);
        status.setText("Выполняется запрос...");

        new SwingWorker<List<Student>, Void>() {
            @Override
            protected List<Student> doInBackground() throws Exception {
                // обращение к базе не блокирует интерфейс
                return query.call();
            }

            @Override
            protected void done() {
                try {
                    showStudents(get(), description);
                } catch (ExecutionException ex) {
                    // ошибка подключения или запроса
                    showError(ex.getCause());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } finally {
                    setButtonsEnabled(true);
                }
            }
        }.execute();
    }

    // заполнение таблицы найденными студентами
    private void showStudents(List<Student> students, String description) {
        model.setRowCount(0);
        for (Student s : students) {
            model.addRow(new Object[]{s.id(), s.name(), s.age(), s.groupName()});
        }
        status.setText(description + ": найдено " + students.size());
    }

    // вывод сообщения об ошибке
    private void showError(Throwable cause) {
        model.setRowCount(0);
        status.setText("Ошибка при выполнении запроса");
        JOptionPane.showMessageDialog(this,
                "Ошибка базы данных:\n" + cause.getMessage()
                        + "\n\nПроверьте, что MySQL запущен в OpenServer, и данные в Database.java",
                "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    // блокировка кнопок на время выполнения запроса
    private void setButtonsEnabled(boolean enabled) {
        searchButton.setEnabled(enabled);
        mathButton.setEnabled(enabled);
    }

    public static void main(String[] args) {
        // создание окна в потоке обработки событий
        SwingUtilities.invokeLater(() -> new StudentSearchFrame().setVisible(true));
    }
}