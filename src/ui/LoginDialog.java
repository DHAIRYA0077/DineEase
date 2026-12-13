package ui;

import model.User;
import service.AuthService;
import utils.AppConstants;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

/**
 * Staff Login Dialog for DineEase – Restaurant Management System.
 * Authenticates staff accounts (Manager, Cashier, Staff) against MySQL via AuthService.
 */
public class LoginDialog extends JDialog {
    private final AuthService authService;
    private User authenticatedUser;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox showPasswordBox;

    public LoginDialog(Frame parent, AuthService authService) {
        super(parent, "DineEase – Staff Login", true);
        this.authService = authService;

        setSize(480, 400);
        setResizable(false);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppConstants.COLOR_BACKGROUND);

        initComponents();
    }

    private void initComponents() {
        // Top Dark Navy Branding Banner
        JPanel banner = new JPanel(new GridLayout(2, 1, 0, 4));
        banner.setBackground(AppConstants.COLOR_SIDEBAR);
        banner.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel titleLabel = new JLabel("DINEEASE STAFF LOGIN");
        titleLabel.setFont(AppConstants.FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);

        JLabel subLabel = new JLabel("Sign in or create a new account to access DineEase");
        subLabel.setFont(AppConstants.FONT_SMALL);
        subLabel.setForeground(new Color(148, 163, 184));

        banner.add(titleLabel);
        banner.add(subLabel);
        add(banner, BorderLayout.NORTH);

        // Center Form Card
        JPanel formContainer = new JPanel(new BorderLayout(0, 12));
        formContainer.setBackground(AppConstants.COLOR_CARD_BG);
        formContainer.setBorder(new EmptyBorder(22, 28, 14, 28));

        JPanel fieldsGrid = new JPanel(new GridLayout(4, 1, 0, 6));
        fieldsGrid.setOpaque(false);

        JLabel userLbl = new JLabel("Username *");
        userLbl.setFont(AppConstants.FONT_REGULAR_BOLD);
        userLbl.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        usernameField = UIUtils.createStyledTextField(20);
        usernameField.setToolTipText("Enter username (e.g. admin)");

        JLabel passLbl = new JLabel("Password *");
        passLbl.setFont(AppConstants.FONT_REGULAR_BOLD);
        passLbl.setForeground(AppConstants.COLOR_TEXT_PRIMARY);

        passwordField = new JPasswordField(20);
        passwordField.setFont(AppConstants.FONT_REGULAR);
        passwordField.setBackground(Color.WHITE);
        passwordField.setForeground(AppConstants.COLOR_TEXT_PRIMARY);
        passwordField.setCaretColor(AppConstants.COLOR_PRIMARY);
        passwordField.setBorder(new CompoundBorder(
                new LineBorder(AppConstants.COLOR_CARD_BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));

        fieldsGrid.add(userLbl);
        fieldsGrid.add(usernameField);
        fieldsGrid.add(passLbl);
        fieldsGrid.add(passwordField);

        formContainer.add(fieldsGrid, BorderLayout.NORTH);

        // Options & Hint Area
        JPanel metaBox = new JPanel(new GridLayout(2, 1, 0, 8));
        metaBox.setOpaque(false);

        char defaultEcho = passwordField.getEchoChar();
        showPasswordBox = new JCheckBox("Show Password");
        showPasswordBox.setFont(AppConstants.FONT_SMALL);
        showPasswordBox.setForeground(AppConstants.COLOR_TEXT_MUTED);
        showPasswordBox.setOpaque(false);
        showPasswordBox.addActionListener(e -> {
            if (showPasswordBox.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar(defaultEcho);
            }
        });

        JLabel hintLabel = new JLabel("Demo accounts: admin / admin123  |  cashier / cashier123  |  staff / staff123");
        hintLabel.setFont(AppConstants.FONT_SMALL);
        hintLabel.setForeground(AppConstants.COLOR_TEXT_MUTED);

        metaBox.add(showPasswordBox);
        metaBox.add(hintLabel);
        formContainer.add(metaBox, BorderLayout.CENTER);

        add(formContainer, BorderLayout.CENTER);

        // Bottom Button Bar
        JPanel btnPanel = new JPanel(new BorderLayout());
        btnPanel.setBackground(AppConstants.COLOR_BACKGROUND);
        btnPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppConstants.COLOR_CARD_BORDER),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JButton createAccountBtn = UIUtils.createSuccessButton("Create Account");
        createAccountBtn.setToolTipText("Register a new user outside the 3 default accounts");
        createAccountBtn.addActionListener(e -> showRegisterDialog());

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBtns.setOpaque(false);
        JButton cancelBtn = UIUtils.createSecondaryButton("Cancel");
        JButton loginBtn = UIUtils.createPrimaryButton("Login");

        cancelBtn.addActionListener(e -> {
            authenticatedUser = null;
            dispose();
        });

        loginBtn.addActionListener(e -> handleLogin());

        // Allow pressing Enter key to trigger Login
        getRootPane().setDefaultButton(loginBtn);

        rightBtns.add(cancelBtn);
        rightBtns.add(loginBtn);

        btnPanel.add(createAccountBtn, BorderLayout.WEST);
        btnPanel.add(rightBtns, BorderLayout.EAST);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void showRegisterDialog() {
        JDialog regDialog = new JDialog(this, "Create New Account", true);
        regDialog.setSize(460, 490);
        regDialog.setResizable(false);
        regDialog.setLocationRelativeTo(this);
        regDialog.setLayout(new BorderLayout());
        regDialog.getContentPane().setBackground(AppConstants.COLOR_BACKGROUND);

        JPanel banner = new JPanel(new GridLayout(2, 1, 0, 4));
        banner.setBackground(AppConstants.COLOR_SIDEBAR);
        banner.setBorder(new EmptyBorder(16, 22, 16, 22));

        JLabel title = new JLabel("REGISTER NEW ACCOUNT");
        title.setFont(AppConstants.FONT_TITLE);
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Create your own credentials to log in and use DineEase");
        sub.setFont(AppConstants.FONT_SMALL);
        sub.setForeground(new Color(148, 163, 184));
        banner.add(title);
        banner.add(sub);
        regDialog.add(banner, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 12));
        form.setBackground(AppConstants.COLOR_CARD_BG);
        form.setBorder(new EmptyBorder(18, 24, 14, 24));

        JTextField fullNameField = UIUtils.createStyledTextField(16);
        JTextField regUsernameField = UIUtils.createStyledTextField(16);
        JPasswordField regPasswordField = createStyledPasswordField();
        JPasswordField confirmPassField = createStyledPasswordField();
        JComboBox<String> roleCombo = UIUtils.createStyledComboBox(new String[]{"STAFF", "CASHIER", "MANAGER"});
        JTextField phoneField = UIUtils.createStyledTextField(16);
        JTextField emailField = UIUtils.createStyledTextField(16);

        form.add(new JLabel("Full Name: *"));
        form.add(fullNameField);
        form.add(new JLabel("Username: *"));
        form.add(regUsernameField);
        form.add(new JLabel("Password: *"));
        form.add(regPasswordField);
        form.add(new JLabel("Confirm Password: *"));
        form.add(confirmPassField);
        form.add(new JLabel("Access Role: *"));
        form.add(roleCombo);
        form.add(new JLabel("Phone (Optional):"));
        form.add(phoneField);
        form.add(new JLabel("Email (Optional):"));
        form.add(emailField);

        regDialog.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        actions.setBackground(AppConstants.COLOR_BACKGROUND);
        actions.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppConstants.COLOR_CARD_BORDER));

        JButton cancelRegBtn = UIUtils.createSecondaryButton("Cancel");
        JButton submitRegBtn = UIUtils.createSuccessButton("Register & Login");

        cancelRegBtn.addActionListener(e -> regDialog.dispose());
        submitRegBtn.addActionListener(e -> {
            String fullName = fullNameField.getText().trim();
            String user = regUsernameField.getText().trim();
            String pass = new String(regPasswordField.getPassword());
            String confirm = new String(confirmPassField.getPassword());
            String role = (String) roleCombo.getSelectedItem();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (!pass.equals(confirm)) {
                UIUtils.showError(regDialog, "Passwords do not match.");
                confirmPassField.setText("");
                confirmPassField.requestFocusInWindow();
                return;
            }

            try {
                User created = authService.register(user, pass, fullName, role, phone, email);
                this.authenticatedUser = created;
                String modeNote = authService.wasOfflineFallbackUsed()
                        ? "\n(Offline session mode: saved in memory while MySQL is unreachable)"
                        : "";
                UIUtils.showSuccess(regDialog,
                        "Account created! Welcome, " + created.getName() + " (" + created.getRole() + ")." + modeNote);
                regDialog.dispose();
                dispose();
            } catch (Exception ex) {
                UIUtils.showWarning(regDialog, ex.getMessage());
            }
        });

        regDialog.getRootPane().setDefaultButton(submitRegBtn);
        actions.add(cancelRegBtn);
        actions.add(submitRegBtn);
        regDialog.add(actions, BorderLayout.SOUTH);

        regDialog.setVisible(true);
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField pf = new JPasswordField(16);
        pf.setFont(AppConstants.FONT_REGULAR);
        pf.setBackground(Color.WHITE);
        pf.setForeground(AppConstants.COLOR_TEXT_PRIMARY);
        pf.setCaretColor(AppConstants.COLOR_PRIMARY);
        pf.setBorder(new CompoundBorder(
                new LineBorder(AppConstants.COLOR_CARD_BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return pf;
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try {
            User user = authService.login(username, password);
            if (user != null) {
                this.authenticatedUser = user;
                String modeNote = authService.wasOfflineFallbackUsed()
                        ? "\n(Offline demo mode: MySQL is currently unreachable)"
                        : "";
                UIUtils.showSuccess(this,
                        "Welcome to DineEase, " + user.getName() + " (" + user.getRole() + ")!" + modeNote);
                dispose();
            } else {
                UIUtils.showError(this, "Invalid username or password. Please try again.");
                passwordField.setText("");
                passwordField.requestFocusInWindow();
            }
        } catch (IllegalArgumentException ex) {
            UIUtils.showWarning(this, ex.getMessage());
        }
    }

    public User getAuthenticatedUser() {
        return authenticatedUser;
    }
}
