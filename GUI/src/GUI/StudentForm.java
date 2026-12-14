package GUI;

import Service.StudentFacade;
import model.Course;
import model.Student;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class StudentForm {

    private JPanel studentPanel;
    private StudentFacade facade;
    private JFrame parentFrame;
    private JTable gradesTable, scheduleTable, registrationTable;
    private DefaultTableModel gradesModel, scheduleModel, registrationModel;
    private JLabel statusLabel;

    private final Color COLOR_BG = new Color(255, 245, 247);
    private final Color COLOR_PRIMARY_PINK = new Color(255, 182, 193);
    private final Color COLOR_GOLD = new Color(218, 165, 32);
    private final Color COLOR_CHOCOLATE = new Color(62, 39, 35);
    private final Color COLOR_DIVIDER = new Color(240, 230, 230);
    private final Color COLOR_SOFT_RED = new Color(230, 160, 160);

    public StudentForm(StudentFacade facade, JFrame frame) {
        this.facade = facade;
        this.parentFrame = frame;
        this.studentPanel = new JPanel(new BorderLayout());
        setupTabLook();
        initializeUI();
    }

    private void setupTabLook() {
        UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0));
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("TabbedPane.contentAreaColor", Color.WHITE);
        UIManager.put("TabbedPane.borderHighlightColor", Color.WHITE);
    }

    private void initializeUI() {
        studentPanel.removeAll();
        studentPanel.setBackground(COLOR_BG);

        Student s = facade.getLoggedInStudent().orElse(null);

        // --- Header ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(30, 50, 20, 50));

        JLabel title = new JLabel("WELCOME  " + (s != null ? s.getName().toUpperCase() : "STUDENT"));
        title.setFont(new Font("Serif", Font.BOLD, 28));
        title.setForeground(COLOR_GOLD);

        // כפתור EXIT SYSTEM - זהה למנהל
        JButton logoutBtn = new JButton("EXIT SYSTEM");
        logoutBtn.setPreferredSize(new Dimension(130, 35));
        logoutBtn.setBackground(Color.WHITE);
        logoutBtn.setForeground(COLOR_GOLD);
        logoutBtn.setFont(new Font("Serif", Font.ITALIC | Font.BOLD, 14));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(BorderFactory.createLineBorder(COLOR_GOLD, 1));
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            parentFrame.dispose();
            LoginForm.main(null);
        });

        header.add(title, BorderLayout.WEST);
        header.add(logoutBtn, BorderLayout.EAST);

        // --- Tabs ---
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tabs.setBorder(new EmptyBorder(0, 40, 20, 40));

        tabs.addTab("  MY PROFILE  ", createProfileTab(s));

        gradesModel = new DefaultTableModel(new String[]{"Course Name", "All Grades", "Average"}, 0);
        tabs.addTab("  GRADES  ", setupTablePanel(gradesTable = new JTable(gradesModel), null));

        scheduleModel = new DefaultTableModel(new String[]{"Course", "Day", "Time"}, 0);
        JButton cancelBtn = createActionButton("UNREGISTER", COLOR_SOFT_RED);
        cancelBtn.addActionListener(e -> handleUnregister());
        tabs.addTab("  SCHEDULE  ", setupTablePanel(scheduleTable = new JTable(scheduleModel), cancelBtn));

        registrationModel = new DefaultTableModel(new String[]{"Available Course", "Day", "Time"}, 0);
        JButton regBtn = createActionButton("REGISTER NOW", COLOR_PRIMARY_PINK);
        regBtn.addActionListener(e -> handleRegister());
        tabs.addTab("  REGISTRATION  ", setupTablePanel(registrationTable = new JTable(registrationModel), regBtn));

        studentPanel.add(header, BorderLayout.NORTH);
        studentPanel.add(tabs, BorderLayout.CENTER);

        // --- Footer ---
        statusLabel = new JLabel();
        statusLabel.setForeground(COLOR_CHOCOLATE);
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        footer.add(statusLabel);
        studentPanel.add(footer, BorderLayout.SOUTH);

        refreshAllData();

        studentPanel.revalidate();
        studentPanel.repaint();
    }

    public void refreshAllData() {
        // 1. טעינת הסטודנט העדכני ביותר מה-Facade (שמושך מה-DB)
        Student s = facade.getLoggedInStudent().orElse(null);
        if (s == null) return;

        // 2. ניקוי מודלים
        gradesModel.setRowCount(0);
        scheduleModel.setRowCount(0);
        registrationModel.setRowCount(0);

        // 3. עיבוד קורסים וציונים
        Map<Course, List<Integer>> gradesMap = facade.getMyGrades();
        if (gradesMap != null) {
            gradesMap.forEach((course, grades) -> {
                // חישוב GPA רק על ציונים מעל 0
                double avg = grades.stream()
                        .filter(g -> g > 0)
                        .mapToInt(i -> i)
                        .average()
                        .orElse(0.0);

                // עיצוב הצגת הציונים
                String displayGrades;
                if (grades.size() == 1 && grades.get(0) == 0) {
                    displayGrades = "Registered (Pending)";
                } else {
                    displayGrades = grades.stream()
                            .filter(g -> g > 0)
                            .toList()
                            .toString();
                    if (displayGrades.equals("[]")) displayGrades = "Registered";
                }

                // עדכון טבלת ציונים
                gradesModel.addRow(new Object[]{
                        course.getName(),
                        displayGrades,
                        (avg > 0 ? String.format("%.1f", avg) : "N/A")
                });

                // עדכון מערכת שעות (כל קורס ב-gradesMap הוא קורס רשום)
                scheduleModel.addRow(new Object[]{
                        course.getName(),
                        course.getDayOfWeek(),
                        course.getStartTime() + " - " + course.getEndTime()
                });
            });
        }

        // 4. עדכון קורסים זמינים (רק מה שהסטודנט לא רשום אליו)
        List<Course> available = facade.getAllAvailableCourses();
        if (available != null) {
            available.forEach(c ->
                    registrationModel.addRow(new Object[]{
                            c.getName(),
                            c.getDayOfWeek(),
                            c.getStartTime() + " - " + c.getEndTime()
                    })
            );
        }

        // 5. עדכון הסטטוס בר בתחתית
        int count = (gradesMap != null) ? gradesMap.size() : 0;
        statusLabel.setText("Enrolled in " + count + " Courses | System Active");
    }

    private void handleRegister() {
        int row = registrationTable.getSelectedRow();
        if (row == -1) {
            showWarning("Please select a course to register");
            return;
        }
        try {
            List<Course> available = facade.getAllAvailableCourses();
            facade.registerToCourse(available.get(row));
            JOptionPane.showMessageDialog(null, "Successfully Registered!", "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshAllData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
        }
    }

    private void handleUnregister() {
        int row = scheduleTable.getSelectedRow();
        if (row == -1) {
            showWarning("Please select a course to unregister from");
            return;
        }
        try {
            List<Course> myCourses = new ArrayList<>(facade.getMyGrades().keySet());
            Course toRemove = myCourses.get(row);

            if (JOptionPane.showConfirmDialog(null, "Unregister from " + toRemove.getName() + "?", "Confirm", JOptionPane.YES_NO_OPTION) == 0) {
                facade.unregisterFromCourse(toRemove);
                refreshAllData();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
        }
    }

    private JPanel createProfileTab(Student s) {
        JPanel container = new JPanel(new GridBagLayout());
        container.setBackground(Color.WHITE);
        container.setBorder(new EmptyBorder(40, 40, 40, 40));
        if (s == null) return container;

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20); gbc.anchor = GridBagConstraints.WEST;

        String[][] info = {
                {"FULL NAME:", s.getName()},
                {"ID NUMBER:", String.valueOf(s.getId())},
                {"ADDRESS:", s.getAddress()},
                {"BIRTH DATE:", s.getBirthDate() != null ? s.getBirthDate().toString() : "Not Provided"}
        };

        for (int i = 0; i < info.length; i++) {
            gbc.gridy = i; gbc.gridx = 0;
            JLabel lbl = new JLabel(info[i][0]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14)); lbl.setForeground(COLOR_GOLD);
            container.add(lbl, gbc);

            gbc.gridx = 1;
            JLabel val = new JLabel(info[i][1]);
            val.setFont(new Font("Segoe UI", Font.PLAIN, 16)); val.setForeground(COLOR_CHOCOLATE);
            container.add(val, gbc);
        }
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(Color.WHITE); outer.add(container, BorderLayout.NORTH);
        return outer;
    }

    private JPanel setupTablePanel(JTable table, JButton actionBtn) {
        JPanel panel = new JPanel(new BorderLayout(0, 25));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        styleModernTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        // ביטול בחירה בלחיצה על שטח מת (הלבן של הסקול פיין)
        scrollPane.getViewport().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) { table.clearSelection(); }
        });

        panel.add(scrollPane, BorderLayout.CENTER);
        if (actionBtn != null) {
            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            btnPanel.setOpaque(false); btnPanel.add(actionBtn);
            panel.add(btnPanel, BorderLayout.SOUTH);
        }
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
            public Component getTableCellRendererComponent(JTable t, Object v, boolean isS, boolean hasF, int r, int c) {
                super.getTableCellRendererComponent(t, v, isS, hasF, r, c);
                setBorder(noFocusBorder);
                return this;
            }
        };
        center.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) table.getColumnModel().getColumn(i).setCellRenderer(center);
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
        return button;
    }

    private void showWarning(String msg) {
        JOptionPane.showMessageDialog(null, msg, "Selection Required", JOptionPane.WARNING_MESSAGE);
    }

    public JPanel getStudentPanel() { return studentPanel; }
}