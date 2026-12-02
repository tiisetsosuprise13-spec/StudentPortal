import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AdminPage extends JFrame {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/StudentPortal";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private Connection conn;
    private JTable studentTable;
    private DefaultTableModel tableModel;

    private JTextField txtStudentID, txtUsername, txtPassword, txtFirstName, txtLastName, txtProgram, txtYear;
    private JTextField loginUsername;
    private JPasswordField loginPassword;

    public AdminPage() {
        setSize(1920, 1080);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        connectDB();
        showLoginPage();
        setVisible(true);
    }

    private void connectDB() {
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Database connection failed:\n" + e.getMessage(),
                    "DB Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void showLoginPage() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        JLabel header = new JLabel("ADMIN LOGIN - STUDENT PORTAL", SwingConstants.CENTER);
        header.setOpaque(true);
        header.setBackground(new Color(128, 0, 32));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Serif", Font.BOLD, 48));
        header.setPreferredSize(new Dimension(1920, 150));
        add(header, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(new Font("Serif", Font.PLAIN, 28));
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(lblUser, gbc);

        loginUsername = new JTextField(25);
        loginUsername.setFont(new Font("Serif", Font.PLAIN, 28));
        gbc.gridx = 1;
        gbc.gridy = 0;
        panel.add(loginUsername, gbc);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(new Font("Serif", Font.PLAIN, 28));
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(lblPass, gbc);

        loginPassword = new JPasswordField(25);
        loginPassword.setFont(new Font("Serif", Font.PLAIN, 28));
        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(loginPassword, gbc);

        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Serif", Font.BOLD, 28));
        loginBtn.setBackground(new Color(128, 0, 32));
        loginBtn.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(loginBtn, gbc);

        add(panel, BorderLayout.CENTER);
        revalidate();
        repaint();

        loginBtn.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String username = loginUsername.getText().trim();
        String password = new String(loginPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.");
            return;
        }

        try {
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT * FROM Users WHERE Username=? AND Password=? AND Role='admin'");
            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                showAdminDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid admin credentials.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void showAdminDashboard() {
        getContentPane().removeAll();
        setLayout(new BorderLayout(10, 10));

        JLabel lblTitle = new JLabel("ADMIN DASHBOARD - STUDENT MANAGEMENT", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Serif", Font.BOLD, 36));
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(128, 0, 32));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setPreferredSize(new Dimension(1920, 100));
        add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"Student ID", "Username", "First Name", "Last Name", "Program", "Year"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        studentTable = new JTable(tableModel);
        studentTable.setFont(new Font("Serif", Font.PLAIN, 22));
        studentTable.setRowHeight(35);
        studentTable.getTableHeader().setFont(new Font("Serif", Font.BOLD, 24));
        JScrollPane tableScroll = new JScrollPane(studentTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(128, 0, 32), 3),
                "All Students", 0, 0, new Font("Serif", Font.BOLD, 24), new Color(128, 0, 32)));
        add(tableScroll, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout(10, 10));
        southPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 15, 15));
        Font labelFont = new Font("Serif", Font.BOLD, 22);
        Font fieldFont = new Font("Serif", Font.PLAIN, 22);

        txtStudentID = new JTextField();
        txtUsername = new JTextField();
        txtPassword = new JTextField();
        txtFirstName = new JTextField();
        txtLastName = new JTextField();
        txtProgram = new JTextField();
        txtYear = new JTextField();

        formPanel.add(createLabel("Student ID:", labelFont));
        formPanel.add(setTextField(txtStudentID, fieldFont));
        formPanel.add(createLabel("Username:", labelFont));
        formPanel.add(setTextField(txtUsername, fieldFont));
        formPanel.add(createLabel("Password:", labelFont));
        formPanel.add(setTextField(txtPassword, fieldFont));
        formPanel.add(createLabel("First Name:", labelFont));
        formPanel.add(setTextField(txtFirstName, fieldFont));
        formPanel.add(createLabel("Last Name:", labelFont));
        formPanel.add(setTextField(txtLastName, fieldFont));
        formPanel.add(createLabel("Program:", labelFont));
        formPanel.add(setTextField(txtProgram, fieldFont));
        formPanel.add(createLabel("Year (1-6):", labelFont));
        formPanel.add(setTextField(txtYear, fieldFont));

        southPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        JButton btnAdd = createButton("Add Student");
        JButton btnDelete = createButton("Delete Selected");
        JButton btnRefresh = createButton("Refresh Table");
        JButton btnClear = createButton("Clear Fields");
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnClear);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);

        loadStudents();

        studentTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = studentTable.getSelectedRow();
                if (r >= 0) {
                    txtStudentID.setText(String.valueOf(tableModel.getValueAt(r, 0)));
                    txtUsername.setText(String.valueOf(tableModel.getValueAt(r, 1)));
                    txtFirstName.setText(String.valueOf(tableModel.getValueAt(r, 2)));
                    txtLastName.setText(String.valueOf(tableModel.getValueAt(r, 3)));
                    txtProgram.setText(String.valueOf(tableModel.getValueAt(r, 4)));
                    txtYear.setText(String.valueOf(tableModel.getValueAt(r, 5)));
                    txtPassword.setText("");
                }
            }
        });

        btnAdd.addActionListener(e -> addStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnRefresh.addActionListener(e -> loadStudents());
        btnClear.addActionListener(e -> clearFields());

        revalidate();
        repaint();
    }

    private JLabel createLabel(String text, Font f) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(f);
        return lbl;
    }

    private JTextField setTextField(JTextField tf, Font f) {
        tf.setFont(f);
        return tf;
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Serif", Font.BOLD, 24));
        btn.setBackground(new Color(128, 0, 32));
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(220, 50));
        return btn;
    }

    private void loadStudents() {
        tableModel.setRowCount(0);
        String q = "SELECT s.Student_ID, u.Username, s.First_Name, s.Last_Name, s.Program, s.Year_Of_Study " +
                "FROM Student s JOIN Users u ON s.User_ID = u.User_ID ORDER BY s.Student_ID";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(q)) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("Student_ID"),
                        rs.getString("Username"),
                        rs.getString("First_Name"),
                        rs.getString("Last_Name"),
                        rs.getString("Program"),
                        rs.getInt("Year_Of_Study")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage());
        }
    }

    private void addStudent() {
        String sidText = txtStudentID.getText().trim();
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();
        String firstName = txtFirstName.getText().trim();
        String lastName = txtLastName.getText().trim();
        String program = txtProgram.getText().trim();
        String yearText = txtYear.getText().trim();

        if (sidText.isEmpty() || username.isEmpty() || password.isEmpty()
                || firstName.isEmpty() || lastName.isEmpty() || program.isEmpty() || yearText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int studentID = Integer.parseInt(sidText);
            int year = Integer.parseInt(yearText);
            int moduleCount = switch (year) {
                case 1 -> 6;
                case 2 -> 12;
                case 3 -> 18;
                default -> 18;
            };

            conn.setAutoCommit(false);
            int userID;

            // Insert into Users
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Users (Username, Password, Role) VALUES (?, ?, 'student')",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.executeUpdate();
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) userID = gk.getInt(1);
                    else throw new SQLException("Failed to create user record.");
                }
            }

            // Insert into Student
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Student (Student_ID, User_ID, First_Name, Last_Name, Program, Year_Of_Study) VALUES (?, ?, ?, ?, ?, ?)")) {
                ps.setInt(1, studentID);
                ps.setInt(2, userID);
                ps.setString(3, firstName);
                ps.setString(4, lastName); // new
                ps.setString(5, program);
                ps.setInt(6, year);
                ps.executeUpdate();
            }

            // Enroll student in modules according to year
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO Marks (Student_ID, Module_ID, Mark, Grade, Credits_Awarded) " +
                            "SELECT ?, Module_ID, 0, 'Fail', 0 FROM (" +
                            "   SELECT Module_ID FROM Module " +
                            "   WHERE Module_ID NOT IN (SELECT Module_ID FROM Marks WHERE Student_ID=?) " +
                            "   ORDER BY RAND() LIMIT ?" +
                            ") AS selected_modules"
            )) {
                ps.setInt(1, studentID);
                ps.setInt(2, studentID);
                ps.setInt(3, moduleCount);
                int inserted = ps.executeUpdate();

                if (inserted < moduleCount) {
                    JOptionPane.showMessageDialog(this,
                            "Warning: Only " + inserted + " modules were available to enroll this student.",
                            "Module Enrollment", JOptionPane.WARNING_MESSAGE);
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            JOptionPane.showMessageDialog(this, "Student added successfully and enrolled in modules.");
            clearFields();
            loadStudents();
        } catch (SQLException | NumberFormatException ex) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (Exception ignore) {}
            JOptionPane.showMessageDialog(this, "Error adding student: " + ex.getMessage());
        }
    }

    private void deleteStudent() {
        int r = studentTable.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(this, "Select a student to delete.", "Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int studentID = Integer.parseInt(tableModel.getValueAt(r, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete student ID " + studentID + " (Modules and related user will be removed)?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            conn.setAutoCommit(false);
            int userID = -1;
            try (PreparedStatement ps = conn.prepareStatement("SELECT User_ID FROM Student WHERE Student_ID = ?")) {
                ps.setInt(1, studentID);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) userID = rs.getInt("User_ID");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Marks WHERE Student_ID=?")) {
                ps.setInt(1, studentID);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Student WHERE Student_ID=?")) {
                ps.setInt(1, studentID);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Users WHERE User_ID=?")) {
                ps.setInt(1, userID);
                ps.executeUpdate();
            }

            conn.commit();
            conn.setAutoCommit(true);
            JOptionPane.showMessageDialog(this, "Student deleted successfully.");
            loadStudents();
            clearFields();
        } catch (SQLException ex) {
            try { conn.rollback(); conn.setAutoCommit(true); } catch (Exception ignore) {}
            JOptionPane.showMessageDialog(this, "Error deleting student: " + ex.getMessage());
        }
    }

    private void clearFields() {
        txtStudentID.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtFirstName.setText("");
        txtLastName.setText("");
        txtProgram.setText("");
        txtYear.setText("");
        studentTable.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AdminPage::new);
    }
}