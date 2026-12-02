import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class StudentPortalDemo extends JFrame {

    private Connection conn;
    private JLabel gpaLabel; // For GPA display

    public StudentPortalDemo() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/StudentPortal",
                    "root", ""
            );
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage());
            System.exit(1);
        }
        showLogin();
    }

    // ---------------- LOGIN PAGE ----------------
    private void showLogin() {
        getContentPane().removeAll();
        setTitle("Login - Sol Plaatjie University");
        setSize(1920, 1080);
        setResizable(false);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel header = new JLabel("Sol Plaatjie University", SwingConstants.CENTER);
        header.setOpaque(true);
        header.setBackground(new Color(128, 0, 32));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Serif", Font.BOLD, 40));
        header.setPreferredSize(new Dimension(1920, 100));
        add(header, BorderLayout.NORTH);

        JLabel footer = new JLabel("Sol Plaatjie University Portal", SwingConstants.CENTER);
        footer.setOpaque(true);
        footer.setBackground(new Color(128, 0, 32));
        footer.setForeground(Color.WHITE);
        footer.setFont(new Font("Serif", Font.BOLD, 20));
        footer.setPreferredSize(new Dimension(1920, 50));
        add(footer, BorderLayout.SOUTH);

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 80, 0, 80);

        // ---------------- STUDENT LOGIN BOX ----------------
        JPanel studentBox = createLoginBox("Student Login");
        JTextField usernameFieldStudent = new JTextField(25);
        JPasswordField passwordFieldStudent = new JPasswordField(25);
        addLoginFields(studentBox, usernameFieldStudent, passwordFieldStudent);
        JButton loginBtnStudent = new JButton("Login");
        styleButton(loginBtnStudent);
        addButtonToBox(studentBox, loginBtnStudent);
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(studentBox, gbc);

        // ---------------- LECTURER LOGIN BOX ----------------
        JPanel lecturerBox = createLoginBox("Lecturer Login");
        JTextField usernameFieldLecturer = new JTextField(25);
        JPasswordField passwordFieldLecturer = new JPasswordField(25);
        addLoginFields(lecturerBox, usernameFieldLecturer, passwordFieldLecturer);
        JButton loginBtnLecturer = new JButton("Login");
        styleButton(loginBtnLecturer);
        addButtonToBox(lecturerBox, loginBtnLecturer);
        gbc.gridx = 1;
        gbc.gridy = 0;
        panel.add(lecturerBox, gbc);

        add(panel, BorderLayout.CENTER);

        loginBtnStudent.addActionListener(e ->
                handleLogin(usernameFieldStudent.getText().trim(),
                        new String(passwordFieldStudent.getPassword()).trim(), "student"));

        loginBtnLecturer.addActionListener(e ->
                handleLogin(usernameFieldLecturer.getText().trim(),
                        new String(passwordFieldLecturer.getPassword()).trim(), "lecturer"));

        setVisible(true);
    }

    private void handleLogin(String username, String password, String expectedRole) {
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.");
            return;
        }
        try {
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT * FROM Users WHERE Username=? AND Password=?");
            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                String role = rs.getString("Role");
                int userId = rs.getInt("User_ID");
                if (!role.equals(expectedRole)) {
                    JOptionPane.showMessageDialog(this, "Incorrect login box for your role.");
                    return;
                }
                if (role.equals("student")) showStudentView(userId);
                else showLecturerView(userId);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private JPanel createLoginBox(String title) {
        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(128, 0, 32), 3, true),
                title,
                0, 0,
                new Font("Serif", Font.BOLD, 26),
                new Color(128, 0, 32)
        ));
        box.setPreferredSize(new Dimension(600, 300));
        return box;
    }

    private void addLoginFields(JPanel box, JTextField usernameField, JPasswordField passwordField) {
        GridBagConstraints gbcInner = new GridBagConstraints();
        gbcInner.insets = new Insets(15, 15, 15, 15);
        gbcInner.anchor = GridBagConstraints.WEST;

        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(new Font("Serif", Font.PLAIN, 24));
        gbcInner.gridx = 0;
        gbcInner.gridy = 0;
        box.add(lblUser, gbcInner);

        usernameField.setFont(new Font("Serif", Font.PLAIN, 22));
        gbcInner.gridx = 1;
        gbcInner.gridy = 0;
        box.add(usernameField, gbcInner);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(new Font("Serif", Font.PLAIN, 24));
        gbcInner.gridx = 0;
        gbcInner.gridy = 1;
        box.add(lblPass, gbcInner);

        passwordField.setFont(new Font("Serif", Font.PLAIN, 22));
        gbcInner.gridx = 1;
        gbcInner.gridy = 1;
        box.add(passwordField, gbcInner);
    }

    private void addButtonToBox(JPanel box, JButton button) {
        GridBagConstraints gbcInner = new GridBagConstraints();
        gbcInner.gridx = 0;
        gbcInner.gridy = 2;
        gbcInner.gridwidth = 2;
        gbcInner.insets = new Insets(20, 10, 10, 10);
        gbcInner.anchor = GridBagConstraints.CENTER;
        box.add(button, gbcInner);
    }

    private void styleButton(JButton btn) {
        btn.setFont(new Font("Serif", Font.BOLD, 24));
        btn.setBackground(new Color(128, 0, 32));
        btn.setForeground(Color.WHITE);
    }

    // ---------------- STUDENT DASHBOARD ----------------
    private void showStudentView(int userId) {
        getContentPane().removeAll();
        setTitle("Student Portal - Sol Plaatjie University");
        setLayout(new BorderLayout());

        JLabel header = new JLabel("Sol Plaatjie University", SwingConstants.CENTER);
        header.setOpaque(true);
        header.setBackground(new Color(128, 0, 32));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Serif", Font.BOLD, 32));
        header.setPreferredSize(new Dimension(1920, 80));
        add(header, BorderLayout.NORTH);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(new Color(128, 0, 32));
        JButton logoutBtn = new JButton("Logout");
        styleButton(logoutBtn);
        footer.add(logoutBtn);
        add(footer, BorderLayout.SOUTH);
        logoutBtn.addActionListener(e -> showLogin());

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(245, 245, 245));
        add(centerPanel, BorderLayout.CENTER);

        JPanel topButtons = new JPanel();
        topButtons.setBackground(new Color(245, 245, 245));
        JButton semesterBtn = new JButton("Semester Slip");
        JButton yearBtn = new JButton("Academic Record (Year)");
        JButton transcriptBtn = new JButton("Full Transcript");
        JButton downloadBtn = new JButton("Download Record");
        styleButton(semesterBtn); styleButton(yearBtn); styleButton(transcriptBtn); styleButton(downloadBtn);
        topButtons.add(semesterBtn); topButtons.add(yearBtn); topButtons.add(transcriptBtn); topButtons.add(downloadBtn);
        centerPanel.add(topButtons, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel();
        JTable table = new JTable(model);
        table.setFont(new Font("Serif", Font.PLAIN, 20));
        table.setRowHeight(30);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // GPA Label
        gpaLabel = new JLabel("GPA: -");
        gpaLabel.setFont(new Font("Serif", Font.BOLD, 24));
        gpaLabel.setHorizontalAlignment(SwingConstants.CENTER);
        centerPanel.add(gpaLabel, BorderLayout.SOUTH);

        final int[] currentSelection = {-1}; // 0=semester,1=year,2=full

        semesterBtn.addActionListener(e -> {
            String semStr = JOptionPane.showInputDialog("Enter Semester (1-6):");
            if (semStr != null) {
                try { loadSemesterMarks(userId, Integer.parseInt(semStr), model); currentSelection[0] = 0;}
                catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Invalid semester."); }
            }
        });

        yearBtn.addActionListener(e -> {
            String yearStr = JOptionPane.showInputDialog("Enter Academic Year (1-3):");
            if (yearStr != null) {
                try { loadAcademicYear(userId, Integer.parseInt(yearStr), model); currentSelection[0] = 1;}
                catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Invalid year."); }
            }
        });

        transcriptBtn.addActionListener(e -> {loadFullTranscript(userId, model); currentSelection[0] = 2;});

        downloadBtn.addActionListener(e -> {
            if(currentSelection[0] == 1)
                saveTranscriptAsHTML(model, "Academic Record Year");
            else if(currentSelection[0] == 2)
                saveTranscriptAsHTML(model, "Full Transcript");
            else
                JOptionPane.showMessageDialog(this,"Please view a yearly or full transcript first to download.");
        });

        setVisible(true);
    }

    // ---------------- GRADE AND LOAD FUNCTIONS ----------------
    private double gradePoint(String grade) {
        switch (grade) {
            case "Distinction": return 4.0;
            case "Pass": return 3.0;
            default: return 0.0;
        }
    }

    private void loadSemesterMarks(int userId, int semester, DefaultTableModel model) {
        model.setRowCount(0); model.setColumnCount(0);
        model.addColumn("Module"); model.addColumn("Mark"); model.addColumn("Grade"); model.addColumn("Credits");
        try {
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT m.Module_Name, mk.Mark, mk.Grade, mk.Credits_Awarded " +
                            "FROM Marks mk JOIN Student s ON s.Student_ID=mk.Student_ID " +
                            "JOIN Module m ON m.Module_ID=mk.Module_ID " +
                            "WHERE s.User_ID=? AND m.Semester=?");
            pst.setInt(1, userId); pst.setInt(2, semester);
            ResultSet rs = pst.executeQuery();
            int totalCredits = 0;
            double totalPoints = 0;
            while(rs.next()) {
                String grade = rs.getString("Grade");
                int credits = rs.getInt("Credits_Awarded");
                model.addRow(new Object[]{rs.getString("Module_Name"), rs.getInt("Mark"), grade, credits});
                totalCredits += credits;
                totalPoints += gradePoint(grade) * credits;
            }
            gpaLabel.setText("GPA: " + (totalCredits>0 ? String.format("%.2f", totalPoints/totalCredits) : "-"));
        } catch(SQLException e) { JOptionPane.showMessageDialog(this,"Error loading data: "+e.getMessage()); }
    }

    private void loadAcademicYear(int userId, int year, DefaultTableModel model) {
        model.setRowCount(0); model.setColumnCount(0);
        model.addColumn("Module"); model.addColumn("Semester"); model.addColumn("Mark"); model.addColumn("Grade"); model.addColumn("Credits");
        try {
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT m.Module_Name, m.Semester, mk.Mark, mk.Grade, mk.Credits_Awarded " +
                            "FROM Marks mk JOIN Student s ON s.Student_ID=mk.Student_ID " +
                            "JOIN Module m ON m.Module_ID=mk.Module_ID " +
                            "WHERE s.User_ID=? AND CEIL(m.Semester/2)=?");
            pst.setInt(1,userId); pst.setInt(2,year);
            ResultSet rs = pst.executeQuery();
            int totalCredits = 0;
            double totalPoints = 0;
            while(rs.next()) {
                int credits = rs.getInt("Credits_Awarded"); totalCredits += credits;
                String grade = rs.getString("Grade");
                totalPoints += gradePoint(grade) * credits;
                model.addRow(new Object[]{rs.getString("Module_Name"), rs.getInt("Semester"), rs.getInt("Mark"), grade, credits});
            }
            model.addRow(new Object[]{"-","-","-","Total Credits",totalCredits});
            gpaLabel.setText("GPA: " + (totalCredits>0 ? String.format("%.2f", totalPoints/totalCredits) : "-"));
        } catch(SQLException e) { JOptionPane.showMessageDialog(this,"Error loading data: "+e.getMessage()); }
    }

    private void loadFullTranscript(int userId, DefaultTableModel model) {
        model.setRowCount(0); model.setColumnCount(0);
        model.addColumn("Year"); model.addColumn("Semester"); model.addColumn("Module"); model.addColumn("Mark"); model.addColumn("Grade"); model.addColumn("Credits");
        try {
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT m.Semester, m.Module_Name, mk.Mark, mk.Grade, mk.Credits_Awarded " +
                            "FROM Marks mk JOIN Student s ON s.Student_ID=mk.Student_ID " +
                            "JOIN Module m ON m.Module_ID=mk.Module_ID " +
                            "WHERE s.User_ID=? ORDER BY m.Semester");
            pst.setInt(1,userId);
            ResultSet rs = pst.executeQuery();
            int totalCredits = 0;
            double totalPoints = 0;
            while(rs.next()) {
                int semester = rs.getInt("Semester"); 
                int year = (int)Math.ceil(semester/2.0);
                int credits = rs.getInt("Credits_Awarded"); totalCredits += credits;
                String grade = rs.getString("Grade"); totalPoints += gradePoint(grade)*credits;
                model.addRow(new Object[]{year, semester, rs.getString("Module_Name"), rs.getInt("Mark"), grade, credits});
            }
            model.addRow(new Object[]{"-","-","TOTAL CREDITS EARNED","-","-",totalCredits});
            gpaLabel.setText("GPA: " + (totalCredits>0 ? String.format("%.2f", totalPoints/totalCredits) : "-"));
        } catch(SQLException e) { JOptionPane.showMessageDialog(this,"Error loading data: "+e.getMessage()); }
    }

    // ---------------- SAVE HTML ----------------
    private void saveTranscriptAsHTML(DefaultTableModel model, String title) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File(title.replaceAll("\\s+","_") + ".html"));
        int option = fileChooser.showSaveDialog(this);
        if(option == JFileChooser.APPROVE_OPTION){
            try (java.io.PrintWriter writer = new java.io.PrintWriter(fileChooser.getSelectedFile())) {
                writer.println("<html><head><title>" + title + "</title>");
                writer.println("<style>");
                writer.println("body { font-family: Arial, sans-serif; background-color: #f8f8f8; }");
                writer.println("table { border-collapse: collapse; margin: auto; width: 80%; }");
                writer.println("th, td { border: 1px solid #800020; padding: 10px; text-align: center; }");
                writer.println("th { background-color: #800020; color: white; }");
                writer.println("h2 { color: #800020; text-align: center; }");
                writer.println("p { text-align: center; font-weight: bold; font-size: 18px; }");
                writer.println("</style></head><body>");
                writer.println("<h2>" + title + "</h2>");
                writer.println("<table>");
                // Header
                writer.println("<tr>");
                for(int i=0;i<model.getColumnCount();i++){
                    writer.println("<th>" + model.getColumnName(i) + "</th>");
                }
                writer.println("</tr>");
                // Data rows
                for(int i=0;i<model.getRowCount();i++){
                    writer.println("<tr>");
                    for(int j=0;j<model.getColumnCount();j++){
                        writer.println("<td>" + model.getValueAt(i,j) + "</td>");
                    }
                    writer.println("</tr>");
                }
                writer.println("</table>");
                if(gpaLabel != null){
                    writer.println("<p>"+gpaLabel.getText()+"</p>");
                }
                writer.println("</body></html>");
                JOptionPane.showMessageDialog(this,"Transcript saved successfully!");
            } catch(Exception e){ JOptionPane.showMessageDialog(this,"Error saving transcript: " + e.getMessage()); }
        }
    }

    // ---------------- LECTURER DASHBOARD ----------------
    private void showLecturerView(int userId) {
        getContentPane().removeAll();
        setTitle("Lecturer Portal - Sol Plaatjie University");
        setLayout(new BorderLayout());

        JLabel header = new JLabel("Sol Plaatjie University", SwingConstants.CENTER);
        header.setOpaque(true);
        header.setBackground(new Color(128, 0, 32));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Serif", Font.BOLD, 32));
        header.setPreferredSize(new Dimension(1920, 80));
        add(header, BorderLayout.NORTH);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(new Color(128, 0, 32));
        JButton logoutBtn = new JButton("Logout");
        styleButton(logoutBtn);
        footer.add(logoutBtn);
        add(footer, BorderLayout.SOUTH);
        logoutBtn.addActionListener(e -> showLogin());

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(245, 245, 245));
        add(centerPanel, BorderLayout.CENTER);

        // ---------------- CENTER TABLE ----------------
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Module","Mark","Grade","Credits","Mark_ID"},0);
        JTable table = new JTable(model);
        table.setFont(new Font("Serif", Font.PLAIN, 20));
        table.setRowHeight(30);
        table.removeColumn(table.getColumnModel().getColumn(4));
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // ---------------- TOP PANEL (STUDENT SELECTION) ----------------
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(245, 245, 245));
        JComboBox<String> studentDropdown = new JComboBox<>();
        ArrayList<Integer> studentIds = loadStudentsIntoDropdown(studentDropdown);
        topPanel.add(new JLabel("Select Student:"));
        topPanel.add(studentDropdown);
        centerPanel.add(topPanel, BorderLayout.NORTH);

        // ---------------- BOTTOM PANEL (Update, Refresh, Analytics) ----------------
        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(245, 245, 245));
        JTextField markField = new JTextField(7);
        JButton updateBtn = new JButton("Update Mark");
        JButton refreshBtn = new JButton("Refresh");
        JButton analyticsBtn = new JButton("Analytics Dashboard");
        styleButton(updateBtn); styleButton(refreshBtn); styleButton(analyticsBtn);
        bottom.add(new JLabel("New Mark:"));
        bottom.add(markField); bottom.add(updateBtn); bottom.add(refreshBtn); bottom.add(analyticsBtn);
        centerPanel.add(bottom, BorderLayout.SOUTH);

        studentDropdown.addActionListener(e -> {
            int index = studentDropdown.getSelectedIndex();
            if (index >= 0) loadMarksForStudent(studentIds.get(index), model);
        });

        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row<0){ JOptionPane.showMessageDialog(this,"Select a row first."); return; }
            try{
                int newMark = Integer.parseInt(markField.getText().trim());
                if(newMark<0||newMark>100){ JOptionPane.showMessageDialog(this,"Mark must be 0-100."); return; }
                int markId = (int) model.getValueAt(row,4);
                String grade = (newMark>=75)?"Distinction":(newMark>=50)?"Pass":"Fail";
                int credits = grade.equals("Fail")?0:20;
                PreparedStatement pst = conn.prepareStatement(
                        "UPDATE Marks SET Mark=?, Grade=?, Credits_Awarded=? WHERE Mark_ID=?");
                pst.setInt(1,newMark); pst.setString(2,grade); pst.setInt(3,credits); pst.setInt(4,markId);
                pst.executeUpdate();
                loadMarksForStudent(studentIds.get(studentDropdown.getSelectedIndex()), model);
                JOptionPane.showMessageDialog(this,"Mark updated successfully!");
                markField.setText("");
            }catch(Exception ex){ JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());}
        });

        refreshBtn.addActionListener(e -> loadMarksForStudent(studentIds.get(studentDropdown.getSelectedIndex()), model));

        analyticsBtn.addActionListener(e -> showAnalytics());

        setVisible(true);
    }

    private ArrayList<Integer> loadStudentsIntoDropdown(JComboBox<String> dropdown){
        ArrayList<Integer> ids = new ArrayList<>();
        dropdown.removeAllItems();
        try{
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT Student_ID, First_Name, Last_Name FROM Student ORDER BY First_Name");
            ResultSet rs = pst.executeQuery();
            while(rs.next()){
                dropdown.addItem(rs.getString("First_Name")+" "+rs.getString("Last_Name"));
                ids.add(rs.getInt("Student_ID"));
            }
        }catch(SQLException e){ JOptionPane.showMessageDialog(this,"Error loading students: "+e.getMessage());}
        return ids;
    }

    private void loadMarksForStudent(int studentId, DefaultTableModel model){
        model.setRowCount(0);
        try{
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT m.Module_Name, mk.Mark, mk.Grade, mk.Credits_Awarded, mk.Mark_ID " +
                            "FROM Marks mk JOIN Module m ON mk.Module_ID=m.Module_ID WHERE mk.Student_ID=?");
            pst.setInt(1, studentId);
            ResultSet rs = pst.executeQuery();
            while(rs.next()) model.addRow(new Object[]{rs.getString("Module_Name"),rs.getInt("Mark"),rs.getString("Grade"),rs.getInt("Credits_Awarded"),rs.getInt("Mark_ID")});
        }catch(SQLException e){ JOptionPane.showMessageDialog(this,"Error loading marks: "+e.getMessage());}
    }

    // ---------------- LECTURER ANALYTICS ----------------
    private void showAnalytics() {
        JEditorPane editor = new JEditorPane();
        editor.setContentType("text/html");
        editor.setEditable(false);

        StringBuilder html = new StringBuilder();
        html.append("<html><head><title>Analytics Dashboard</title>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; background-color: #f8f8f8; }");
        html.append("table { border-collapse: collapse; margin: auto; width: 90%; }");
        html.append("th, td { border: 1px solid #800020; padding: 8px; text-align: center; }");
        html.append("th { background-color: #800020; color: white; }");
        html.append("h2 { color: #800020; text-align: center; }");
        html.append("p { text-align: center; font-weight: bold; font-size: 16px; }");
        html.append("</style></head><body>");
        html.append("<h2>Analytics Dashboard</h2>");

        try{
            // Fetch all students
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT Student_ID, First_Name, Last_Name FROM Student");
            ResultSet rs = pst.executeQuery();

            ArrayList<Integer> studentIds = new ArrayList<>();
            ArrayList<String> studentNames = new ArrayList<>();
            while(rs.next()){
                studentIds.add(rs.getInt("Student_ID"));
                studentNames.add(rs.getString("First_Name")+" "+rs.getString("Last_Name"));
            }

            int totalStudents = studentIds.size();
            int totalMarks = 0, totalCredits = 0;
            int distinctionCount = 0, passCount = 0, failCount = 0;
            ArrayList<Double> gpas = new ArrayList<>();

            html.append("<table><tr><th>Student</th><th>Total Marks</th><th>GPA</th><th>Distinctions</th><th>Passes</th><th>Fails</th></tr>");

            for(int i=0;i<studentIds.size();i++){
                int studentId = studentIds.get(i);
                int studentTotalMarks = 0, studentTotalCredits = 0;
                int studentDistinction=0, studentPass=0, studentFail=0;

                pst = conn.prepareStatement(
                        "SELECT mk.Mark, mk.Grade, mk.Credits_Awarded FROM Marks mk WHERE mk.Student_ID=?");
                pst.setInt(1,studentId);
                ResultSet marksRS = pst.executeQuery();

                while(marksRS.next()){
                    int mark = marksRS.getInt("Mark");
                    studentTotalMarks += mark;
                    studentTotalCredits += marksRS.getInt("Credits_Awarded");
                    String grade = marksRS.getString("Grade");
                    switch(grade){
                        case "Distinction": studentDistinction++; break;
                        case "Pass": studentPass++; break;
                        default: studentFail++; break;
                    }
                }

                double gpa = (studentTotalCredits>0) ? (double)(studentDistinction*4 + studentPass*3)/studentTotalCredits : 0;
                gpas.add(gpa);
                distinctionCount += studentDistinction;
                passCount += studentPass;
                failCount += studentFail;
                totalMarks += studentTotalMarks;
                totalCredits += studentTotalCredits;

                html.append("<tr><td>").append(studentNames.get(i)).append("</td>")
                        .append("<td>").append(studentTotalMarks).append("</td>")
                        .append("<td>").append(String.format("%.2f",gpa)).append("</td>")
                        .append("<td>").append(studentDistinction).append("</td>")
                        .append("<td>").append(studentPass).append("</td>")
                        .append("<td>").append(studentFail).append("</td></tr>");
            }

            html.append("</table>");
            double avgGPA = gpas.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            html.append("<p>Total Students: ").append(totalStudents).append("</p>");
            html.append("<p>Total Marks Awarded: ").append(totalMarks).append("</p>");
            html.append("<p>Average GPA: ").append(String.format("%.2f",avgGPA)).append("</p>");
            html.append("<p>Total Distinctions: ").append(distinctionCount).append("</p>");
            html.append("<p>Total Passes: ").append(passCount).append("</p>");
            html.append("<p>Total Fails: ").append(failCount).append("</p>");

        } catch(SQLException e){ html.append("<p>Error loading analytics: ").append(e.getMessage()).append("</p>"); }

        html.append("</body></html>");
        editor.setText(html.toString());

        JScrollPane scrollPane = new JScrollPane(editor);
        scrollPane.setPreferredSize(new Dimension(1200,600));

        int option = JOptionPane.showOptionDialog(this, scrollPane, "Analytics Dashboard",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                new String[]{"Close","Download HTML"}, "Close");

        if(option==1){
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new java.io.File("Analytics_Report.html"));
            int choice = fileChooser.showSaveDialog(this);
            if(choice==JFileChooser.APPROVE_OPTION){
                try(java.io.PrintWriter writer = new java.io.PrintWriter(fileChooser.getSelectedFile())){
                    writer.println(html.toString());
                    JOptionPane.showMessageDialog(this,"Analytics saved successfully!");
                } catch(Exception e){ JOptionPane.showMessageDialog(this,"Error saving analytics: "+e.getMessage()); }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentPortalDemo().setVisible(true));
    }
}