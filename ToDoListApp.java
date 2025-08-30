import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.SwingConstants;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

public class ToDoListApp extends JFrame {
    private DefaultTableModel tableModel;
    private JTable taskTable;
    private JTextField nameInput, taskInput;
    private JButton addButton, removeButton, exportButton;
    private ArrayList<TaskItem> tasks;
    private Timer timer;
    private int serialNumber = 1;

    public ToDoListApp() {
        setTitle("📌 Task Tracker");
        setSize(800, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 248, 255));

        tasks = new ArrayList<>();
        timer = new Timer();

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(70, 130, 180));
        JLabel titleLabel = new JLabel("📌 Task Tracker");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Input Panel (manually positioned components)
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(null);
        inputPanel.setBackground(new Color(173, 216, 230));
        inputPanel.setBounds(20, 250, 750, 120); // Smaller height for input fields

        // Name input + Add Button
        JLabel nameLabel = new JLabel("Name: ");
        nameLabel.setBounds(20, 20, 60, 30);
        nameInput = new JTextField();
        nameInput.setBounds(80, 20, 550, 30);  // Adjust width to 550px
        addButton = new JButton("Add");
        addButton.setBounds(640, 20, 100, 30);
        addButton.setBackground(new Color(34, 139, 34));
        addButton.setForeground(Color.WHITE);
        addButton.addMouseListener(new ButtonHoverEffect(addButton, new Color(0, 100, 0), new Color(34, 139, 34)));
        addButton.addActionListener(e -> addTask());

        // Task input + Remove Button
        JLabel taskLabel = new JLabel("Task: ");
        taskLabel.setBounds(20, 60, 60, 30);
        taskInput = new JTextField();
        taskInput.setBounds(80, 60, 550, 30); // Adjust width to 550px
        removeButton = new JButton("Remove");
        removeButton.setBounds(640, 60, 100, 30);
        removeButton.setBackground(new Color(178, 34, 34));
        removeButton.setForeground(Color.WHITE);
        removeButton.addMouseListener(new ButtonHoverEffect(removeButton, new Color(139, 0, 0), new Color(178, 34, 34)));
        removeButton.addActionListener(e -> removeTask());

        // Export Button (Updated to Sky Blue)
        exportButton = new JButton("Export");
        exportButton.setBounds(640, 100, 100, 30);
        exportButton.setBackground(new Color(135, 206, 235)); // Sky Blue
        exportButton.setForeground(Color.BLACK); // Black text
        exportButton.addMouseListener(new ButtonHoverEffect(exportButton, new Color(176, 224, 230), new Color(135, 206, 235))); // Hover effect to keep it light blue
        exportButton.addActionListener(e -> exportToCSV());

        // Adding components to inputPanel
        inputPanel.add(nameLabel);
        inputPanel.add(nameInput);
        inputPanel.add(addButton);
        inputPanel.add(taskLabel);
        inputPanel.add(taskInput);
        inputPanel.add(removeButton);
        inputPanel.add(exportButton);

        // Table Setup
        String[] columnNames = {"SL No.", "Name", "Task Description", "Start Time", "Duration", "Status", "Action"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskTable.setBackground(new Color(255, 250, 240));
        taskTable.setFont(new Font("Arial", Font.PLAIN, 14));
        taskTable.setRowHeight(30);
        taskTable.getColumn("Action").setCellRenderer(new CheckMarkRenderer());

        taskTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = taskTable.rowAtPoint(e.getPoint());
                int col = taskTable.columnAtPoint(e.getPoint());
                if (col == 6) { // Action column
                    stopTask(row);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(taskTable);

        // Layout
        setLayout(null);
        add(headerPanel);
        add(inputPanel);
        add(scrollPane);

        // Header Panel Position
        headerPanel.setBounds(20, 20, 750, 50); // Header position

        // Table Position (Make it longer and fill most of the window)
        scrollPane.setBounds(20, 100, 750, 130); // Table position (height adjusted)

        // Timer to update durations
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                updateDurations();
            }
        }, 0, 1000);
    }

    private void addTask() {
        String name = nameInput.getText().trim();
        String task = taskInput.getText().trim();
        if (!name.isEmpty() && !task.isEmpty()) {
            String startTime = new SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
            TaskItem taskItem = new TaskItem(name, task, startTime);
            tasks.add(taskItem);
            tableModel.addRow(new Object[]{
                    serialNumber++,
                    taskItem.getName(),
                    taskItem.getDescription(),
                    taskItem.getStartTime(),
                    taskItem.getDurationString(),
                    "Running",
                    "Stop"
            });
            taskInput.setText("");
            nameInput.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Please enter both name and task.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow != -1) {
            tasks.remove(selectedRow);
            tableModel.removeRow(selectedRow);
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                tableModel.setValueAt(i + 1, i, 0);
            }
            serialNumber = tableModel.getRowCount() + 1;
        } else {
            JOptionPane.showMessageDialog(this, "Please select a task to remove.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateDurations() {
        for (int i = 0; i < tasks.size(); i++) {
            TaskItem taskItem = tasks.get(i);
            if (taskItem.isRunning()) {
                taskItem.updateDuration();
                tableModel.setValueAt(taskItem.getDurationString(), i, 4);
            }
        }
    }

    private void stopTask(int row) {
        TaskItem taskItem = tasks.get(row);
        if (taskItem.isRunning()) {
            taskItem.stopTimer();
            tableModel.setValueAt(taskItem.getDurationString(), row, 4);
            tableModel.setValueAt("Completed", row, 5);
            tableModel.setValueAt("\u2713", row, 6); // ✔
        }
    }

    private void exportToCSV() {
        try (FileWriter writer = new FileWriter("tasks.csv")) {
            writer.append("SL No.,Name,Task Description,Start Time,Duration,Status\n");
            for (int i = 0; i < tasks.size(); i++) {
                TaskItem taskItem = tasks.get(i);
                writer.append(i + 1 + ",");
                writer.append(taskItem.getName() + ",");
                writer.append(taskItem.getDescription() + ",");
                writer.append(taskItem.getStartTime() + ",");
                writer.append(taskItem.getDurationString() + ",");
                writer.append(taskItem.isRunning() ? "Running" : "Completed");
                writer.append("\n");
            }
            JOptionPane.showMessageDialog(this, "Tasks exported to tasks.csv", "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error exporting tasks.", "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ToDoListApp().setVisible(true));
    }

    class TaskItem {
        private String name;
        private String description;
        private String startTime;
        private long startTimeMillis;
        private long duration;
        private boolean running;

        public TaskItem(String name, String description, String startTime) {
            this.name = name;
            this.description = description;
            this.startTime = startTime;
            this.startTimeMillis = System.currentTimeMillis();
            this.duration = 0;
            this.running = true;
        }

        public void updateDuration() {
            if (running) {
                duration = System.currentTimeMillis() - startTimeMillis;
            }
        }

        public String getDurationString() {
            long seconds = (duration / 1000) % 60;
            long minutes = (duration / (1000 * 60)) % 60;
            long hours = (duration / (1000 * 60 * 60));
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        }

        public String getName() {
            return name;
        }

        public String getDescription() {
            return description;
        }

        public String getStartTime() {
            return startTime;
        }

        public boolean isRunning() {
            return running;
        }

        public void stopTimer() {
            running = false;
            duration = System.currentTimeMillis() - startTimeMillis;
        }
    }

    class ButtonHoverEffect extends MouseAdapter {
        private final JButton button;
        private final Color hoverColor;
        private final Color defaultColor;

        public ButtonHoverEffect(JButton button, Color hoverColor, Color defaultColor) {
            this.button = button;
            this.hoverColor = hoverColor;
            this.defaultColor = defaultColor;
        }

        @Override
        public void mouseEntered(MouseEvent e) {
            button.setBackground(hoverColor);
        }

        @Override
        public void mouseExited(MouseEvent e) {
            button.setBackground(defaultColor);
        }
    }

    class CheckMarkRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            JLabel label = new JLabel();
            label.setHorizontalAlignment(SwingConstants.CENTER);
            if (value != null && value.toString().equals("\u2713")) {
                label.setText("\u2713");
                label.setForeground(new Color(0, 128, 0));
            }
            return label;
        }
    }
}