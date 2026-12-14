package GUI;

import Service.AdminFacade;
import Service.StudentFacade;
import model.Credentials;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginForm {
    private JPanel mainJPanel;
    private JTextField textFieldName;
    private JPasswordField textFieldPassword;
    private JButton buttonLogin;

    private final Color COLOR_BG = new Color(255, 245, 247);
    private final Color COLOR_PRIMARY_PINK = new Color(255, 182, 193);
    private final Color COLOR_GOLD = new Color(218, 165, 32);
    private final Color COLOR_CHOCOLATE = new Color(62, 39, 35);

    public LoginForm() {
        initializeUI();
        setupLogic();
    }

    private void initializeUI() {
        mainJPanel = new JPanel(new GridBagLayout());
        mainJPanel.setBackground(COLOR_BG);

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(60, 50, 60, 50));
        card.setPreferredSize(new Dimension(400, 520));

        JLabel titleLabel = new JLabel("Culinary Academy");
        titleLabel.setFont(new Font("Serif", Font.ITALIC | Font.BOLD, 32));
        titleLabel.setForeground(COLOR_GOLD);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTitle = new JLabel("הקולינריה מחכה לך");
        subTitle.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        subTitle.setForeground(COLOR_CHOCOLATE);
        subTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel userLabel = new JLabel("שם משתמש");
        styleLabel(userLabel);
        textFieldName = new JTextField(15);
        styleTextField(textFieldName);

        JLabel passLabel = new JLabel("סיסמה");
        styleLabel(passLabel);
        textFieldPassword = new JPasswordField(15);
        styleTextField(textFieldPassword);

        buttonLogin = new JButton("בואו נבשל!");
        styleButton(buttonLogin);

        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(subTitle);
        card.add(Box.createRigidArea(new Dimension(0, 40)));
        card.add(userLabel);
        card.add(textFieldName);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(passLabel);
        card.add(textFieldPassword);
        card.add(Box.createRigidArea(new Dimension(0, 35)));
        card.add(buttonLogin);

        mainJPanel.add(card);
    }

    private void styleLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(COLOR_CHOCOLATE);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void styleTextField(JTextField field) {
        field.setMaximumSize(new Dimension(280, 40));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        field.setHorizontalAlignment(JTextField.CENTER);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    private void styleButton(JButton button) {
        button.setMaximumSize(new Dimension(280, 50));
        button.setBackground(COLOR_PRIMARY_PINK);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setBorderPainted(false);
    }

    private void setupLogic() {
        buttonLogin.addActionListener(e -> {
            String username = textFieldName.getText();
            String password = new String(textFieldPassword.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(null, "אופס! שכחת להזין פרטים", "שדה חסר", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Credentials credentials = new Credentials(0, username, password);
            AdminFacade adminFacade = new AdminFacade();
            if (adminFacade.login(credentials)) {
                //adminFacade.startExpiredCoursesCleaner(); // הפעלת ה-Thread.
                // מושהה כדי לא להפריע להצגת הקורסים בשעת הצגת הפרויקט.
                // הלוגיקה עובדת, אבל גורמת שבשעות מסוימות לא יופיעו קורסים בכלל.
                openAdminWindow(adminFacade);
                return;
            }

            StudentFacade studentFacade = new StudentFacade();
            if (studentFacade.login(credentials)) {
                openStudentWindow(studentFacade);
                return;
            }

            JOptionPane.showMessageDialog(null, "הפרטים לא נכונים... נסה שוב 🍰", "שגיאה", JOptionPane.ERROR_MESSAGE);
        });
    }

    private void openAdminWindow(AdminFacade facade) {
        JFrame adminFrame = new JFrame("ניהול אקדמיה - מנהל");
        AdminForm adminForm = new AdminForm(facade, adminFrame);
        adminFrame.setContentPane(adminForm.getAdminPanel());
        closeAndShow(adminFrame);
    }

    private void openStudentWindow(StudentFacade facade) {
        JFrame studentFrame = new JFrame("ניהול אקדמיה - סטודנט");
        StudentForm studentForm = new StudentForm(facade, studentFrame);
        studentFrame.setContentPane(studentForm.getStudentPanel());
        closeAndShow(studentFrame);
    }

    private void closeAndShow(JFrame newFrame) {
        newFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        newFrame.setSize(1200, 800);
        newFrame.setLocationRelativeTo(null);
        newFrame.setVisible(true);
        Window loginFrame = SwingUtilities.getWindowAncestor(mainJPanel);
        if (loginFrame != null) loginFrame.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Login - Culinary Academy");
            LoginForm loginForm = new LoginForm();
            frame.setContentPane(loginForm.mainJPanel);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(500, 650);
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}