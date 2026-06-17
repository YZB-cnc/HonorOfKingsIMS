package ui;

import service.*;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

/**
 * Login panel with ID and password fields.
 * Uses AuthenticationService to validate credentials.
 * Notifies MainFrame via callback on successful login.
 */
public class LoginPanel extends JPanel {

    private final AuthenticationService authService;
    private final GameDataManager dataManager;
    private final FileStorageService fileService;
    private final Runnable onLoginSuccess;

    private JTextField idField;
    private JPasswordField passwordField;
    private JLabel errorLabel;

    public LoginPanel(AuthenticationService authService, GameDataManager dataManager,
                      FileStorageService fileService, Runnable onLoginSuccess) {
        this.authService = authService;
        this.dataManager = dataManager;
        this.fileService = fileService;
        this.onLoginSuccess = onLoginSuccess;

        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));

        // --- Center: login form ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("Honor of Kings IMS", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        titleLabel.setForeground(new Color(30, 60, 120));
        formPanel.add(titleLabel, gbc);

        gbc.gridy = 1;
        JLabel subtitleLabel = new JLabel("Information Management System", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        formPanel.add(subtitleLabel, gbc);

        // Spacer
        gbc.gridy = 2; gbc.gridwidth = 2;
        formPanel.add(Box.createVerticalStrut(30), gbc);

        // ID field
        gbc.gridy = 3; gbc.gridwidth = 1;
        JLabel idLabel = new JLabel("ID:");
        idLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        formPanel.add(idLabel, gbc);

        gbc.gridx = 1;
        idField = new JTextField(20);
        idField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        idField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        formPanel.add(idField, gbc);

        // Password field
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel pwLabel = new JLabel("Password:");
        pwLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        formPanel.add(pwLabel, gbc);

        gbc.gridx = 1;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        formPanel.add(passwordField, gbc);

        // Error label
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        errorLabel = new JLabel(" ", SwingConstants.CENTER);
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        errorLabel.setForeground(Color.RED);
        formPanel.add(errorLabel, gbc);

        // Login button
        gbc.gridy = 6;
        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("SansSerif", Font.BOLD, 15));
        loginButton.setBackground(new Color(30, 100, 200));
        loginButton.setForeground(Color.WHITE);
        loginButton.setOpaque(true);
        loginButton.setContentAreaFilled(true);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> attemptLogin());

        // Wrap button in a panel for centering
        JPanel buttonWrapper = new JPanel();
        buttonWrapper.setOpaque(false);
        buttonWrapper.add(loginButton);
        formPanel.add(buttonWrapper, gbc);

        // Login hint
        gbc.gridy = 7;
        JLabel hintLabel = new JLabel(
            "<html><center>Players: <b>player123</b> &nbsp;|&nbsp; Admins: <b>admin123</b></center></html>",
            SwingConstants.CENTER);
        hintLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hintLabel.setForeground(new Color(140, 140, 140));
        formPanel.add(hintLabel, gbc);

        // Register button
        gbc.gridy = 8; gbc.gridwidth = 1;
        gbc.gridx = 0;
        JPanel regWrapper = new JPanel();
        regWrapper.setOpaque(false);
        JButton registerButton = new JButton("Create New Account");
        registerButton.setFont(new Font("SansSerif", Font.PLAIN, 11));
        registerButton.setForeground(new Color(30, 100, 200));
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerButton.addActionListener(e -> openRegisterDialog());
        regWrapper.add(registerButton);
        formPanel.add(regWrapper, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Enter key triggers login
        passwordField.addActionListener(e -> attemptLogin());
        idField.addActionListener(e -> passwordField.requestFocus());
    }

    private void openRegisterDialog() {
        RegisterDialog dialog = new RegisterDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this), authService);
        dialog.setVisible(true);
        if (dialog.isRegistered()) {
            // Persist the new account immediately
            try {
                fileService.saveAll(dataManager);
            } catch (java.io.IOException ex) {
                System.err.println("[WARN] Could not save after registration: " + ex.getMessage());
            }
        }
    }

    private void attemptLogin() {
        String id = idField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (id.isEmpty()) {
            errorLabel.setText("Please enter an ID.");
            return;
        }

        if (authService.login(id, password)) {
            errorLabel.setText(" ");
            onLoginSuccess.run();
        } else {
            errorLabel.setText("Invalid ID or password. Please try again.");
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }

    /** Clears all input fields (called after logout). */
    public void clearFields() {
        idField.setText("");
        passwordField.setText("");
        errorLabel.setText(" ");
        idField.requestFocus();
    }
}
