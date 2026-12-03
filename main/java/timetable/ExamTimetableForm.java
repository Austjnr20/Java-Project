
package timetable;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import java.sql.ResultSet;

public class ExamTimetableForm extends JFrame {

    private JTextField courseCodeField;
    private JTextField examDateField;
    private JTextField startTimeField;
    private JTextField endTimeField;
    private JTextField semesterField;
    private JTextField academicYearField;
    private JTable timetableTable;
    private DefaultTableModel tableModel;

    private JComboBox<String> assessmentTypeBox;

    public ExamTimetableForm() {

        setTitle("University Examination Timetable");
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        courseCodeField = new JTextField();
        examDateField = new JTextField();
        startTimeField = new JTextField();
        endTimeField = new JTextField();
        semesterField = new JTextField();
        academicYearField = new JTextField();

        assessmentTypeBox = new JComboBox<>(
                new String[]{"CAT", "EXAM"}
        );
        String[] columns = {
                "ID",
                "Course Code",
                "Assessment",
                "Exam Date",
                "Start Time",
                "End Time",
                "Semester",
                "Academic Year"
        };

        tableModel = new DefaultTableModel(columns, 0);

        timetableTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(timetableTable);

        panel.add(new JLabel("Course Code:"));
        panel.add(courseCodeField);

        panel.add(new JLabel("Assessment Type:"));
        panel.add(assessmentTypeBox);

        panel.add(new JLabel("Exam Date (YYYY-MM-DD):"));
        panel.add(examDateField);

        panel.add(new JLabel("Start Time (HH:MM:SS):"));
        panel.add(startTimeField);

        panel.add(new JLabel("End Time (HH:MM:SS):"));
        panel.add(endTimeField);

        panel.add(new JLabel("Semester:"));
        panel.add(semesterField);

        panel.add(new JLabel("Academic Year:"));
        panel.add(academicYearField);

        JButton saveButton = new JButton("Save Timetable");
        JButton clearButton = new JButton("Clear");

        panel.add(saveButton);
        panel.add(clearButton);

        add(panel);

        saveButton.addActionListener(e -> saveTimetable());

        clearButton.addActionListener(e -> clearFields());
    }

    private void saveTimetable() {

        TimetableService service = new TimetableService();

        boolean saved = service.addTimetable(
                courseCodeField.getText(),
                assessmentTypeBox.getSelectedItem().toString(),
                examDateField.getText(),
                startTimeField.getText(),
                endTimeField.getText(),
                semesterField.getText(),
                academicYearField.getText()
        );

        if (saved) {
            JOptionPane.showMessageDialog(
                    this,
                    "Timetable saved successfully!"
            );
            clearFields();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to save timetable. Check your entries."
            );
        }
    }

    private void clearFields() {
        courseCodeField.setText("");
        examDateField.setText("");
        startTimeField.setText("");
        endTimeField.setText("");
        semesterField.setText("");
        academicYearField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ExamTimetableForm().setVisible(true);
        });
    }
}
