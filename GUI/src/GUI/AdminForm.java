package GUI;

import Service.AdminFacade;
import model.Course;
import model.Student;
import model.Credentials;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

public class AdminForm {

    private JPanel adminPanel;
    private AdminFacade facade;
    private JFrame parentFrame;
    private JTable courseTable, studentTable;
    private DefaultTableModel courseModel, studentModel;
    private JLabel statusLabel;

    private final Color COLOR_BG = new Color(255, 245, 247);
    private final Color COLOR_PRIMARY_PINK = new Color(255, 182, 193);
    private final Color COLOR_GOLD = new Color(218, 165, 32);
    private final Color COLOR_CHOCOLATE = new Color(62, 39, 35);
    private final Color COLOR_DIVIDER = new Color(240, 230, 230);
    private final Color COLOR_SOFT_RED = new Color(230, 160, 160);

    public AdminForm(AdminFacade facade, JFrame frame) {
        this.facade = facade;
        this.parentFrame = frame;
        setupTabLook();
        initializeUI();
    }

    private void setupTabLook() {
        UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0));
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("TabbedPane.contentAreaColor", Color.WHITE);
        UIManager.put("TabbedPane.borderHighlightColor", Color.WHITE);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
    }

    private void initializeUI() {
        adminPanel = new JPanel(new BorderLayout());
        adminPanel.setBackground(COLOR_BG);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(30, 50, 20, 50));

        JLabel title = new JLabel("CULINARY ACADEMY");
        title.setFont(new Font("Serif", Font.BOLD, 28));
        title.setForeground(COLOR_GOLD);

        JButton logoutBtn = new JButton("EXIT SYSTEM");
        logoutBtn.setPreferredSize(new Dimension(130, 35));
        logoutBtn.setBackground(Color.WHITE);
        logoutBtn.setForeground(COLOR_GOLD);
        logoutBtn.setFont(new Font("Serif", Font.ITALIC | Font.BOLD, 14));
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(BorderFactory.createLineBorder(COLOR_GOLD, 1));
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            parentFrame.dispose();
            LoginForm.main(null);
        });

        header.add(title, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tabs.setBorder(new EmptyBorder(0, 40, 20, 40));

        tabs.addTab("  MANAGEMENT  ", createMainContent(courseModel = new DefaultTableModel(new String[]{"ID", "Course Name", "Day", "Hours"}, 0), courseTable = new JTable(), "course"));
        tabs.addTab("  STUDENTS  ", createMainContent(studentModel = new DefaultTableModel(new String[]{"ID", "Full Name", "Address", "Birth Date", "GPA"}, 0), studentTable = new JTable(), "student"));

        adminPanel.add(header, BorderLayout.NORTH);
        adminPanel.add(tabs, BorderLayout.CENTER);

        statusLabel = new JLabel("System Status: Active");
        statusLabel.setForeground(COLOR_CHOCOLATE);
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        footer.add(statusLabel);
        adminPanel.add(footer, BorderLayout.SOUTH);

        refreshCourseTable();
        refreshStudentTable();
    }

    private JPanel createMainContent(DefaultTableModel model, JTable table, String type) {
        JPanel panel = new JPanel(new BorderLayout(0, 25));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));
        table.setModel(model);
        styleModernTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        // הוספת המאזין לשטח הלבן של הסקול-פיין (כמו בסייר הקבצים)
        scrollPane.getViewport().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                table.clearSelection(); // מבטל את הבחירה הורודה
            }
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actions.setOpaque(false);
        if (type.equals("course")) {
            actions.add(createActionButton("ADD COURSE", COLOR_PRIMARY_PINK));
            actions.add(createActionButton("DELETE COURSE", COLOR_SOFT_RED));
        } else {
            actions.add(createActionButton("REGISTER STUDENT", COLOR_PRIMARY_PINK));
            actions.add(createActionButton("ADD GRADE", COLOR_SOFT_RED));
            actions.add(createActionButton("REMOVE STUDENT", new Color(213, 159, 121)));
        }

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void styleModernTable(JTable table) {
        table.setRowHeight(45);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(255, 240, 243));
        table.setSelectionForeground(COLOR_CHOCOLATE);
        table.setShowHorizontalLines(true);
        table.setGridColor(COLOR_DIVIDER);
        table.setFocusable(false);
        table.getTableHeader().setBackground(Color.WHITE);
        table.getTableHeader().setForeground(COLOR_CHOCOLATE);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBorder(new MatteBorder(0, 0, 1, 0, COLOR_GOLD));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean isSelected, boolean hasFocus, int r, int c) {
                super.getTableCellRendererComponent(t, v, isSelected, hasFocus, r, c);
                setBorder(noFocusBorder);
                return this;
            }
        };
        center.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }
    }

    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(160, 45));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { button.setBackground(color.darker()); }
            public void mouseExited(java.awt.event.MouseEvent evt) { button.setBackground(color); }
        });
        button.addActionListener(e -> handleAction(text));
        return button;
    }

    private void styleDialogField(JComponent field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(new LineBorder(COLOR_GOLD, 1), new EmptyBorder(5, 5, 5, 5)));
    }

    private void handleAction(String text) {
        try {
            if (text.equals("ADD COURSE")) openAddCourseDialog();
            else if (text.equals("DELETE COURSE")) deleteSelectedCourse();
            else if (text.equals("REGISTER STUDENT")) openAddStudentDialog();
            else if (text.equals("ADD GRADE")) openGradeDialog();
            else if (text.equals("REMOVE STUDENT")) deleteSelectedStudent();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
        }
    }

    public void refreshCourseTable() {
        courseModel.setRowCount(0);
        facade.getAllCourses().forEach(c -> courseModel.addRow(new Object[]{c.getId(), c.getName(), c.getDayOfWeek(), c.getStartTime() + " - " + c.getEndTime()}));
        updateStatus();
    }

    public void refreshStudentTable() {
        studentModel.setRowCount(0);
        facade.getAllStudents().forEach(s -> {
            double avg = facade.getStudentAverage(s.getId());
            studentModel.addRow(new Object[]{s.getId(), s.getName(), s.getAddress(), s.getBirthDate(), (avg > 0 ? String.format("%.1f", avg) : "N/A")});
        });
        updateStatus();
    }

    private void updateStatus() {
        statusLabel.setText("System Stats: " + facade.getAllStudents().size() + " Students | " + facade.getAllCourses().size() + " Courses");
    }

    // --- מודלים ודיאלוגים משופרים ---

    private void openAddCourseDialog() throws Exception {
        JTextField idF = new JTextField(), nameF = new JTextField();
        JComboBox<DayOfWeek> dayBox = new JComboBox<>(DayOfWeek.values());

        // ביטול מסגרת התכלת המעצבנת בסלקט
        dayBox.setFocusable(false);

        styleDialogField(idF); styleDialogField(nameF); styleDialogField(dayBox);
        Object[] msg = {"Course ID:", idF, "Course Name:", nameF, "Day:", dayBox};

        if (JOptionPane.showConfirmDialog(null, msg, "New Course", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == 0) {
            if(idF.getText().isEmpty() || nameF.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please fill all fields");
                return;
            }
            facade.addCourse(new Course(Long.parseLong(idF.getText()), nameF.getText(), (DayOfWeek)dayBox.getSelectedItem(), LocalTime.of(9,0), LocalTime.of(23,59)));
            refreshCourseTable();
        }
    }

    private void openAddStudentDialog() throws Exception {
        JTextField idF = new JTextField(), nameF = new JTextField(), addrF = new JTextField();
        styleDialogField(idF); styleDialogField(nameF); styleDialogField(addrF);
        Object[] msg = {"ID:", idF, "Name:", nameF, "Address:", addrF};

        if (JOptionPane.showConfirmDialog(null, msg, "New Student", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == 0) {
            facade.addStudent(new Student.Builder()
                    .setId(Long.parseLong(idF.getText()))
                    .setName(nameF.getText())
                    .setAddress(addrF.getText())
                    .setBirthDate(LocalDate.now())
                    .setCredentials(new Credentials(0, nameF.getText(), "1234"))
                    .build());
            refreshStudentTable();
        }
    }

    private void openGradeDialog() throws Exception {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "Please select a student from the table first!");
            return;
        }

        long sId = Long.parseLong(studentModel.getValueAt(row, 0).toString());
        Student student = facade.getAllStudents().stream()
                .filter(s -> s.getId() == sId).findFirst().orElse(null);

        if (student == null || student.getCoursesAndGrades().isEmpty()) {
            JOptionPane.showMessageDialog(null, "This student is not registered to any courses.");
            return;
        }

        // בחירת קורס רק מתוך הקורסים שהתלמיד רשום אליהם
        JComboBox<Course> courseBox = new JComboBox<>(student.getCoursesAndGrades().keySet().toArray(new Course[0]));
        courseBox.setFocusable(false); // ביטול מסגרת תכלת

        JTextField gradeF = new JTextField();
        styleDialogField(courseBox); styleDialogField(gradeF);

        Object[] msg = {"Select Course:", courseBox, "Grade (0-100):", gradeF};

        if (JOptionPane.showConfirmDialog(null, msg, "Add Grade for " + student.getName(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == 0) {
            try {
                int grade = Integer.parseInt(gradeF.getText());
                facade.addGradeToStudent(sId, (Course)courseBox.getSelectedItem(), grade);
                refreshStudentTable();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "Please enter a valid number for the grade.");
            }
        }
    }

    private void deleteSelectedCourse() {
        int row = courseTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "No course selected for deletion.");
            return;
        }
        if (JOptionPane.showConfirmDialog(null, "Delete this course?", "Confirm", JOptionPane.YES_NO_OPTION) == 0) {
            facade.deleteCourse(Long.parseLong(courseModel.getValueAt(row, 0).toString()));
            refreshCourseTable();
        }
    }

    private void deleteSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "No student selected.");
            return;
        }
        if (JOptionPane.showConfirmDialog(null, "Remove student from system?", "Confirm", JOptionPane.YES_NO_OPTION) == 0) {
            facade.deleteStudent(Long.parseLong(studentModel.getValueAt(row, 0).toString()));
            refreshStudentTable();
        }
    }

    public JPanel getAdminPanel() { return adminPanel; }
}