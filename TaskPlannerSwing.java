import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Objects;
class Task1 {
    String name;
    int priority;
    boolean completed;
    String dueDate;
    public int id;
    Task1(String name, int priority, String dueDate) {
        this.name = name;
        this.priority = priority;
        this.completed = false;
        this.dueDate = validateAndFormatDueDate(dueDate);
    }
    Task1(int id, String name, int priority, boolean completed, String dueDate) 
{
        this.id = id;
        this.name = name;
  this.priority = priority;
        this.completed = completed;
        this.dueDate = validateAndFormatDueDate(dueDate);
    }
    void markAsCompleted()
 {
        this.completed = true;
    }
    int getPriority() 
{
        return priority;
    }
    String getDueDate() 
{
        return dueDate;
    }
    private String validateAndFormatDueDate(String input)
 {
        if (Objects.equals(input.trim().toLowerCase(), "none") || Objects.equals(input.trim().toLowerCase(), "null"))
 {
            return "None";
        }
        // Add additional date validation logic here if needed
        return input;
    }
    @Override
    public String toString() 
{
        return "Task: " + name + " | Priority: " + priority + " | Due Date: " + dueDate + " | Completed: " + completed;
    }
    void saveToDatabase(Connection connection) throws SQLException
 {
        String query = "INSERT INTO tasks (name, priority, completed, due_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS))
 {
            preparedStatement.setString(1, name);
            preparedStatement.setInt(2, priority);
            preparedStatement.setBoolean(3, completed);
            preparedStatement.setString(4, dueDate);
            preparedStatement.executeUpdate();
            // Retrieve the generated ID and update the task
            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys())
 {
                if (generatedKeys.next()) 
{
                    id = generatedKeys.getInt(1);
                }
            }
        }
    }
}
public class TaskPlannerSwing extends JFrame 
{
    private ArrayList<Task1> tasks;
    private Connection connection;
    private JTextArea taskTextArea;
    private JTextField nameField, priorityField, dueDateField, completeTaskIndexField;
    private JButton addButton, completeButton, clearButton, deleteButton, sortByPriorityButton, sortByDueDateButton;
    public TaskPlannerSwing()
 {
        tasks = new ArrayList<>();
        try 
{
            connection = establishConnection();
            createTableIfNotExists(connection);
            tasks = loadTasksFromDatabase(connection);
        }
 catch (SQLException e)
 {
            e.printStackTrace();
        }
        initializeUI();
    }
    private void initializeUI() 
{
        setTitle("Task Planner");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        taskTextArea = new JTextArea();
        taskTextArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(taskTextArea);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new GridLayout(8, 2, 5, 5)); // Added spacing between components
        inputPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Priority (1-5):"));
        priorityField = new JTextField();
        inputPanel.add(priorityField);
        inputPanel.add(new JLabel("Due Date:"));
        dueDateField = new JTextField();
        inputPanel.add(dueDateField);
        addButton = createButton("Add Task", e -> addTask());
        inputPanel.add(addButton);
        inputPanel.add(new JLabel("Task Index to Complete:"));
        completeTaskIndexField = new JTextField();
        inputPanel.add(completeTaskIndexField);
        completeButton = createButton("Mark Task as Completed", e -> markTaskAsCompleted());
        inputPanel.add(completeButton);
        sortByPriorityButton = createButton("Sort Tasks by Priority", e -> sortTasksByPriority());
        inputPanel.add(sortByPriorityButton);
        sortByDueDateButton = createButton("Sort Tasks by Due Date", e -> sortTasksByDueDate());
        inputPanel.add(sortByDueDateButton);
        clearButton = createButton("Clear Task List", e -> clearTaskList());
        inputPanel.add(clearButton);
        deleteButton = createButton("Delete Task", e -> deleteTask());
        inputPanel.add(deleteButton);
        mainPanel.add(inputPanel, BorderLayout.SOUTH);
        add(mainPanel);
        refreshTaskTextArea();
    }
    private JButton createButton(String label, ActionListener actionListener) 
{
        JButton button = new JButton(label);
        button.addActionListener(actionListener);
        button.setBackground(new Color(173, 216, 230)); // Light blue color
        return button;
    }
    private void addTask()
 {
        try
 {
            String name = nameField.getText();
            int priority = Integer.parseInt(priorityField.getText());
            String dueDate = dueDateField.getText();
            Task1 newTask = new Task1(name, priority, dueDate);
            tasks.add(newTask);
            newTask.saveToDatabase(connection);
            refreshTaskTextArea();
        } 
catch (NumberFormatException | SQLException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input. Please enter valid values.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void markTaskAsCompleted() 
{
        try
 {
            int index = Integer.parseInt(completeTaskIndexField.getText());
            if (isValidIndex(index)) {
                tasks.get(index).markAsCompleted();
                updateTaskInDatabase(connection, tasks.get(index));
                refreshTaskTextArea();
            } else 
{
                JOptionPane.showMessageDialog(this, "Invalid index. Please enter a valid index.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } 
catch (NumberFormatException | SQLException ex) 
{
            JOptionPane.showMessageDialog(this, "Invalid input. Please enter a valid index.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void deleteTask() 
{
        try
 {
            int index = Integer.parseInt(completeTaskIndexField.getText());
            if (isValidIndex(index))
 {
                deleteTaskFromDatabase(connection, tasks.get(index).id);
                tasks.remove(index);
                refreshTaskTextArea();
            } else
 {
                JOptionPane.showMessageDialog(this, "Invalid index. Please enter a valid index.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } 
catch (NumberFormatException | SQLException ex)
 {
            JOptionPane.showMessageDialog(this, "Invalid input. Please enter a valid index.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void clearTaskList() 
{
        try 
{
            clearTasksInDatabase(connection);
            tasks.clear();
            refreshTaskTextArea();
        } 
catch (SQLException e) 
{
            e.printStackTrace();
        }
    }
    private void sortTasksByPriority() 
{
        if (tasks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No tasks available. Add tasks first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Collections.sort(tasks, Comparator.comparingInt(Task1::getPriority));
        refreshTaskTextArea();
    }
    private void sortTasksByDueDate()
 {
        if (tasks.isEmpty()) 
{
            JOptionPane.showMessageDialog(this, "No tasks available. Add tasks first.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Collections.sort(tasks, Comparator.comparing(Task1::getDueDate));
        refreshTaskTextArea();
    }
    private boolean isValidIndex(int index) 
{
        return index >= 0 && index < tasks.size();
    }
    private void refreshTaskTextArea() 
{
        StringBuilder text = new StringBuilder();
        for (Task1 task : tasks) {
            text.append(task).append("\n");
        }
        taskTextArea.setText(text.toString());
    }
    private Connection establishConnection() throws SQLException 
{
        String url = "jdbc:mysql://localhost:3306/taskplanner";
        String username = System.getenv().getOrDefault("DB_USER", "root");
        String password = System.getenv("DB_PASSWORD"); // set DB_PASSWORD in your environment, never hardcode it
        return DriverManager.getConnection(url, username, password);
    }
    private void createTableIfNotExists(Connection connection) throws SQLException
 {
        String query = "CREATE TABLE IF NOT EXISTS tasks (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(255) NOT NULL," +
                "priority INT NOT NULL," +
                "completed BOOLEAN NOT NULL," +
                "due_date VARCHAR(10))";
        try (Statement statement = connection.createStatement())
 {
            statement.executeUpdate(query);
        }
    }
    private ArrayList<Task1> loadTasksFromDatabase(Connection connection) throws SQLException 
{
        ArrayList<Task1> loadedTasks = new ArrayList<>();
        String query = "SELECT * FROM tasks";
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) 
{
            while (resultSet.next()) 
{
                Task1 task = new Task1(
                        resultSet.getInt("id"),
                        resultSet.getString("name"),
                        resultSet.getInt("priority"),
                        resultSet.getBoolean("completed"),
                        resultSet.getString("due_date")
                );
                loadedTasks.add(task);
            }
        }
        return loadedTasks;
    }
    private void updateTaskInDatabase(Connection connection, Task1 task) throws SQLException
 {
        String query = "UPDATE tasks SET completed = ? WHERE id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query))
 {
            preparedStatement.setBoolean(1, task.completed);
            preparedStatement.setInt(2, task.id);
            preparedStatement.executeUpdate();
        }
    }
    private void deleteTaskFromDatabase(Connection connection, int taskId) throws SQLException
 {
        String query = "DELETE FROM tasks WHERE id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query))
 {
            preparedStatement.setInt(1, taskId);
            preparedStatement.executeUpdate();
        }
    }
    private void clearTasksInDatabase(Connection connection) throws SQLException
 {
        String query = "DELETE FROM tasks";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query))
 {
            preparedStatement.executeUpdate();
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TaskPlannerSwing().setVisible(true));
    }
}
