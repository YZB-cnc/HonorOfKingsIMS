package ui;

import service.*;
import model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

/**
 * Top-level application frame for the Honor of Kings IMS.
 * Uses CardLayout to switch between LoginPanel and DashboardPanel.
 * Handles data persistence on window close.
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout;
    private final JPanel mainPanel;
    private final LoginPanel loginPanel;
    private final DashboardPanel dashboardPanel;

    private final AuthenticationService authService;
    private final SearchService searchService;
    private final GameDataManager dataManager;
    private final FileStorageService fileService;

    public MainFrame(AuthenticationService authService,
                     SearchService searchService,
                     GameDataManager dataManager,
                     FileStorageService fileService) {
        this.authService = authService;
        this.searchService = searchService;
        this.dataManager = dataManager;
        this.fileService = fileService;

        setTitle("Honor of Kings IMS");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(960, 680);
        setMinimumSize(new Dimension(800, 550));

        // Card layout for login / dashboard switching
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        loginPanel = new LoginPanel(authService, dataManager, fileService,
            this::onLoginSuccess);
        dashboardPanel = new DashboardPanel(authService, searchService,
            dataManager, fileService, this::onLogout);

        mainPanel.add(loginPanel, "login");
        mainPanel.add(dashboardPanel, "dashboard");

        add(mainPanel);
        setLocationRelativeTo(null);

        // Save data on close
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                onWindowClose();
            }
        });
    }

    /** Switch to dashboard after successful login. */
    private void onLoginSuccess() {
        cardLayout.show(mainPanel, "dashboard");
        // Super Admin gets a 5th tab for managing login accounts
        if (authService.isSuperAdmin()) {
            dashboardPanel.addAccountManagementTab();
        }
        dashboardPanel.refreshAll();
        setTitle("Honor of Kings IMS - " + authService.getCurrentRoleDisplay());
    }

    /** Switch back to login after logout. */
    private void onLogout() {
        dashboardPanel.removeAccountManagementTab();
        authService.logout();
        cardLayout.show(mainPanel, "login");
        loginPanel.clearFields();
        setTitle("Honor of Kings IMS");
    }

    /** Save data and dispose on window close. */
    private void onWindowClose() {
        try {
            fileService.saveAll(dataManager);
            System.out.println("[INFO] Data saved successfully. " + dataManager.getDataSummary());
        } catch (IOException ex) {
            System.err.println("[ERROR] Failed to save data: " + ex.getMessage());
            int choice = JOptionPane.showConfirmDialog(this,
                "Failed to save data. Exit anyway?",
                "Save Error",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
    }

    /** Programmatic logout (for external callers). */
    public void logout() {
        onLogout();
    }
}
