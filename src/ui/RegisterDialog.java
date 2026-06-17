package ui;

import model.*;
import service.*;

import javax.swing.*;
import java.awt.*;

/**
 * Registration dialog accessible from the Login screen.
 * Supports registering both Player and Admin accounts.
 * All fonts inherit from global UIManager defaults (DPI-aware).
 */
public class RegisterDialog extends JDialog {

    private final AuthenticationService authService;
    private boolean registered = false;

    private JTextField idField, nameField;
    private JPasswordField passwordField, confirmField;
    private JRadioButton playerRadio, adminRadio;
    private JComboBox<PlayerRank> rankCombo;
    private JComboBox<HeroRole> roleCombo;
    private JComboBox<AdminLevel> levelCombo;
    private JPanel playerFields, adminFields;
    private JLabel errorLabel;

    public RegisterDialog(JFrame parent, AuthenticationService authService) {
        super(parent, "Register New Account", true);
        this.authService = authService;

        setSize(440, 540);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int y = 0;

        // Title — derived from UIManager font (respects DPI scaling)
        gbc.gridx = 0; gbc.gridy = y++; gbc.gridwidth = 2;
        gbc.weightx = 0;
        JLabel title = new JLabel("Create New Account", SwingConstants.CENTER);
        Font baseFont = UIManager.getFont("Label.font");
        title.setFont(baseFont.deriveFont(Font.BOLD, baseFont.getSize() + 4f));
        panel.add(title, gbc);

        // ID
        gbc.weightx = 0;
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = y;
        panel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        idField = new JTextField(20);
        panel.add(idField, gbc);
        y++;

        // Username
        gbc.gridx = 0; gbc.gridy = y; gbc.weightx = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        nameField = new JTextField(20);
        panel.add(nameField, gbc);
        y++;

        // Password
        gbc.gridx = 0; gbc.gridy = y; gbc.weightx = 0;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        passwordField = new JPasswordField(20);
        panel.add(passwordField, gbc);
        y++;

        // Confirm password
        gbc.gridx = 0; gbc.gridy = y; gbc.weightx = 0;
        panel.add(new JLabel("Confirm:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        confirmField = new JPasswordField(20);
        panel.add(confirmField, gbc);
        y++;

        // Account type radio
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; gbc.weightx = 0;
        JPanel radioPanel = new JPanel();
        playerRadio = new JRadioButton("Player", true);
        adminRadio = new JRadioButton("Admin");
        ButtonGroup group = new ButtonGroup();
        group.add(playerRadio);
        group.add(adminRadio);
        radioPanel.add(playerRadio);
        radioPanel.add(adminRadio);
        panel.add(radioPanel, gbc);
        y++;

        // Player-specific fields
        playerFields = new JPanel(new GridBagLayout());
        GridBagConstraints pg = new GridBagConstraints();
        pg.insets = new Insets(3, 5, 3, 5); pg.fill = GridBagConstraints.HORIZONTAL;
        pg.gridx = 0; pg.gridy = 0;
        playerFields.add(new JLabel("Rank:"), pg);
        pg.gridx = 1; pg.weightx = 1.0;
        rankCombo = new JComboBox<>(PlayerRank.values());
        playerFields.add(rankCombo, pg);
        pg.gridx = 0; pg.gridy = 1; pg.weightx = 0;
        playerFields.add(new JLabel("Preferred Role:"), pg);
        pg.gridx = 1; pg.weightx = 1.0;
        roleCombo = new JComboBox<>(HeroRole.values());
        playerFields.add(roleCombo, pg);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2;
        panel.add(playerFields, gbc);
        y++;

        // Admin-specific fields
        adminFields = new JPanel(new GridBagLayout());
        GridBagConstraints ag = new GridBagConstraints();
        ag.insets = new Insets(3, 5, 3, 5); ag.fill = GridBagConstraints.HORIZONTAL;
        ag.gridx = 0; ag.gridy = 0;
        adminFields.add(new JLabel("Admin Level:"), ag);
        ag.gridx = 1; ag.weightx = 1.0;
        levelCombo = new JComboBox<>(AdminLevel.values());
        adminFields.add(levelCombo, ag);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2;
        panel.add(adminFields, gbc);
        adminFields.setVisible(false);
        y++;

        // Error label
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2; gbc.weightx = 0;
        errorLabel = new JLabel(" ", SwingConstants.CENTER);
        errorLabel.setForeground(Color.RED);
        panel.add(errorLabel, gbc);
        y++;

        // Buttons
        gbc.gridy = y; gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.weightx = 1.0;
        JButton registerButton = new JButton("Register");
        registerButton.addActionListener(e -> doRegister());
        panel.add(registerButton, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0;
        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        panel.add(cancelButton, gbc);

        // Toggle player/admin fields
        playerRadio.addActionListener(e -> {
            playerFields.setVisible(true);
            adminFields.setVisible(false);
            pack(); setSize(440, 540);
        });
        adminRadio.addActionListener(e -> {
            playerFields.setVisible(false);
            adminFields.setVisible(true);
            pack(); setSize(440, 540);
        });

        add(panel);
    }

    private void doRegister() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (!password.equals(confirm)) {
            errorLabel.setText("Passwords do not match.");
            return;
        }

        String result;
        if (playerRadio.isSelected()) {
            PlayerRank rank = (PlayerRank) rankCombo.getSelectedItem();
            HeroRole role = (HeroRole) roleCombo.getSelectedItem();
            result = authService.registerPlayer(id, name, password, rank, role);
        } else {
            AdminLevel level = (AdminLevel) levelCombo.getSelectedItem();
            result = authService.registerAdmin(id, name, password, level);
        }

        if (result != null) {
            errorLabel.setText(result);
        } else {
            registered = true;
            JOptionPane.showMessageDialog(this,
                "Account registered successfully!\nYou can now log in with ID: " + id,
                "Registration Complete", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }
    }

    public boolean isRegistered() { return registered; }
}
