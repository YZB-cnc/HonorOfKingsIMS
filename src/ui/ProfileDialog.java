package ui;

import service.*;

import javax.swing.*;
import java.awt.*;

/**
 * Profile/Settings dialog for logged-in users.
 * Allows changing username, password, and deleting own account.
 * All fonts inherit from global UIManager defaults (DPI-aware).
 */
public class ProfileDialog extends JDialog {

    private final AuthenticationService authService;
    private final Runnable onAccountChanged;

    private JTextField newNameField;
    private JPasswordField oldPassField, newPassField, confirmPassField;
    private JLabel errorLabel;

    public ProfileDialog(JFrame parent, AuthenticationService authService,
                         Runnable onAccountChanged) {
        super(parent, "Profile Settings", true);
        this.authService = authService;
        this.onAccountChanged = onAccountChanged;

        setSize(460, 440);
        setLocationRelativeTo(parent);
        setResizable(false);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Change Username", createUsernamePanel());
        tabs.addTab("Change Password", createPasswordPanel());
        tabs.addTab("Delete Account", createDeletePanel());

        add(tabs);
    }

    // ========================================================================
    //  Tab: Change Username
    // ========================================================================

    private JPanel createUsernamePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Current name — derive from UIManager font
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 0;
        JLabel currentLabel = new JLabel("Current: " + authService.getCurrentUser().getName());
        Font baseFont = UIManager.getFont("Label.font");
        currentLabel.setFont(baseFont.deriveFont(Font.ITALIC, baseFont.getSize()));
        panel.add(currentLabel, gbc);

        gbc.gridy = 1; gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.weightx = 0;
        panel.add(new JLabel("New Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        newNameField = new JTextField(20);
        panel.add(newNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weightx = 0;
        JButton changeButton = new JButton("Change Username");
        changeButton.addActionListener(e -> {
            String result = authService.changeUsername(newNameField.getText().trim());
            if (result != null) {
                JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Username updated successfully.");
                onAccountChanged.run();
                dispose();
            }
        });
        panel.add(changeButton, gbc);

        return panel;
    }

    // ========================================================================
    //  Tab: Change Password
    // ========================================================================

    private JPanel createPasswordPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1; gbc.weightx = 0;
        panel.add(new JLabel("Current Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        oldPassField = new JPasswordField(20);
        panel.add(oldPassField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        newPassField = new JPasswordField(20);
        panel.add(newPassField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panel.add(new JLabel("Confirm:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        confirmPassField = new JPasswordField(20);
        panel.add(confirmPassField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.weightx = 0;
        errorLabel = new JLabel(" ", SwingConstants.CENTER);
        errorLabel.setForeground(Color.RED);
        panel.add(errorLabel, gbc);

        gbc.gridy = 4;
        JButton changeButton = new JButton("Change Password");
        changeButton.addActionListener(e -> {
            String oldPass = new String(oldPassField.getPassword());
            String newPass = new String(newPassField.getPassword());
            String confirm = new String(confirmPassField.getPassword());

            if (!newPass.equals(confirm)) {
                errorLabel.setText("New passwords do not match.");
                return;
            }
            String result = authService.changePassword(oldPass, newPass);
            if (result != null) {
                errorLabel.setText(result);
            } else {
                JOptionPane.showMessageDialog(this, "Password changed successfully.");
                dispose();
            }
        });
        panel.add(changeButton, gbc);

        return panel;
    }

    // ========================================================================
    //  Tab: Delete Account
    // ========================================================================

    private JPanel createDeletePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        Font baseFont = UIManager.getFont("Label.font");

        JLabel dangerHeader = new JLabel("Danger Zone", SwingConstants.CENTER);
        dangerHeader.setFont(baseFont.deriveFont(Font.BOLD, baseFont.getSize() + 6f));
        dangerHeader.setForeground(Color.RED);
        panel.add(dangerHeader);

        JPanel spacer = new JPanel();
        spacer.setPreferredSize(new Dimension(10, 16));
        panel.add(spacer);

        JLabel warning = new JLabel(
            "<html><center>Deleting your account is permanent.<br>"
            + "All your data will be lost.<br><br>"
            + "Are you sure you want to proceed?</center></html>",
            SwingConstants.CENTER);
        warning.setFont(baseFont);
        panel.add(warning);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
        JButton deleteButton = new JButton("Delete My Account");
        deleteButton.setBackground(new Color(200, 50, 50));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you absolutely sure you want to delete your account?\n"
                + "This action cannot be undone.",
                "Confirm Account Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                authService.deleteOwnAccount();
                JOptionPane.showMessageDialog(this, "Your account has been deleted.");
                onAccountChanged.run();
                dispose();
            }
        });
        buttonBar.add(deleteButton);

        panel.add(buttonBar);

        return panel;
    }
}
