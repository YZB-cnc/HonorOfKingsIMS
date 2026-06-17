package ui;

import model.*;
import service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Super Admin panel for viewing all users, deleting users, and resetting passwords.
 * Only accessible when logged in as a Super Admin (AdminLevel.SUPER_ADMIN).
 * Excludes the currently logged-in Super Admin from the table.
 */
public class UserManagementPanel extends JPanel {

    private final AuthenticationService authService;
    private final GameDataManager dataManager;
    private final Runnable onDataChanged;

    private JTable userTable;
    private DefaultTableModel tableModel;

    public UserManagementPanel(AuthenticationService authService,
                               GameDataManager dataManager,
                               Runnable onDataChanged) {
        this.authService = authService;
        this.dataManager = dataManager;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Header — derive from global UIManager font (respects DPI scaling)
        JLabel header = new JLabel("User Management — Super Admin", SwingConstants.CENTER);
        Font baseFont = UIManager.getFont("Label.font");
        header.setFont(baseFont.deriveFont(Font.BOLD, baseFont.getSize() + 4f));
        header.setForeground(new Color(30, 60, 120));
        add(header, BorderLayout.NORTH);

        // Table: ID, Name, Type, Role/Level, Password (masked)
        String[] columns = {"ID", "Name", "Type", "Role / Level", "Password"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        userTable = new JTable(tableModel);
        userTable.setRowHeight(24);
        userTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        userTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        userTable.getColumnModel().getColumn(2).setPreferredWidth(60);
        userTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        userTable.getColumnModel().getColumn(4).setPreferredWidth(100);

        JScrollPane scroll = new JScrollPane(userTable);
        add(scroll, BorderLayout.CENTER);

        // Button bar
        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));

        JButton deleteButton = new JButton("Delete Selected User");
        deleteButton.setBackground(new Color(200, 50, 50));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(e -> deleteSelectedUser());
        buttonBar.add(deleteButton);

        JButton resetPwButton = new JButton("Reset Password");
        resetPwButton.addActionListener(e -> resetSelectedUserPassword());
        buttonBar.add(resetPwButton);

        JButton refreshButton = new JButton("Refresh List");
        refreshButton.addActionListener(e -> refreshUserTable());
        buttonBar.add(refreshButton);

        add(buttonBar, BorderLayout.SOUTH);

        refreshUserTable();
    }

    // ========================================================================
    //  Table Refresh (excludes current Super Admin)
    // ========================================================================

    public void refreshUserTable() {
        tableModel.setRowCount(0);
        Person self = authService.getCurrentUser();
        List<Person> users = authService.getAllUsers();
        for (Person p : users) {
            // Exclude the currently logged-in Super Admin
            if (self != null && p.getId().equals(self.getId())) continue;

            String type, roleLevel;
            if (p instanceof Admin) {
                type = "Admin";
                roleLevel = ((Admin) p).getAdminLevel().getDisplayName();
            } else if (p instanceof Player) {
                type = "Player";
                roleLevel = ((Player) p).getRank().getDisplayName();
            } else {
                type = "?";
                roleLevel = "?";
            }
            // Show masked password — actual reset is done via button
            String maskedPw = p.getPassword() != null && !p.getPassword().isEmpty()
                ? "••••••••" : "(none)";
            tableModel.addRow(new Object[]{p.getId(), p.getName(), type, roleLevel, maskedPw});
        }
    }

    // ========================================================================
    //  Actions
    // ========================================================================

    private void deleteSelectedUser() {
        int row = userTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String targetId = (String) tableModel.getValueAt(row, 0);
        String targetName = (String) tableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete user \"" + targetName + "\" (ID: " + targetId + ")?\nThis cannot be undone.",
            "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        String result = authService.adminDeleteUser(targetId);
        if (result != null) {
            JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "User \"" + targetName + "\" has been deleted.");
            refreshUserTable();
            if (onDataChanged != null) onDataChanged.run();
        }
    }

    private void resetSelectedUserPassword() {
        int row = userTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user first.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String targetId = (String) tableModel.getValueAt(row, 0);
        String targetName = (String) tableModel.getValueAt(row, 1);

        JPanel inputPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        inputPanel.add(new JLabel("New password for " + targetName + " (ID: " + targetId + "):"));
        JPasswordField pwField = new JPasswordField(20);
        inputPanel.add(pwField);

        int ok = JOptionPane.showConfirmDialog(this, inputPanel,
            "Reset Password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        String newPassword = new String(pwField.getPassword());
        String result = authService.adminResetPassword(targetId, newPassword);
        if (result != null) {
            JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Password reset for \"" + targetName + "\".");
            refreshUserTable();
        }
    }
}
