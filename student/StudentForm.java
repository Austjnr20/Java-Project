import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class StudentForm extends JFrame {

    private JTextField txtRegNo = new JTextField(20);
    private JTextField txtName = new JTextField(20);
    private JTextField txtDob = new JTextField(20);
    private JComboBox<String> cmbGender =
            new JComboBox<>(new String[]{"Male", "Female"});
    private JTextField txtNationality = new JTextField(20);

    public StudentForm() {
        setTitle("Student Form");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        form.add(new JLabel("Registration No:"));
        form.add(txtRegNo);
        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Date of Birth (yyyy-mm-dd):"));
        form.add(txtDob);
        form.add(new JLabel("Gender:"));
        form.add(cmbGender);
        form.add(new JLabel("Nationality:"));
        form.add(txtNationality);

        JPanel buttons = new JPanel(new FlowLayout());
        JButton btnSave = new JButton("Save");
        JButton btnClear = new JButton("Clear");
        buttons.add(btnSave);
        buttons.add(btnClear);

        btnSave.addActionListener(e -> saveStudent());
        btnClear.addActionListener(e -> clearFields());

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void saveStudent() {
        String regNo = txtRegNo.getText().trim();
        String name = txtName.getText().trim();
        String dob = txtDob.getText().trim();
        String gender = (String) cmbGender.getSelectedItem();
        String nationality = txtNationality.getText().trim();

        if (regNo.isEmpty() || name.isEmpty() || dob.isEmpty() || nationality.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        try {
            LocalDate.parse(dob);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Date must look like 2004-05-17.");
            return;
        }

        // TODO: database part (left blank for now)
        // Insert regNo, name, dob, gender, nationality into the student table
        // using the group's shared DBConnection class.

        JOptionPane.showMessageDialog(this, "Form is valid (database save not connected yet).");
    }

    private void clearFields() {
        txtRegNo.setText("");
        txtName.setText("");
        txtDob.setText("");
        txtNationality.setText("");
        cmbGender.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentForm().setVisible(true));
    }
}