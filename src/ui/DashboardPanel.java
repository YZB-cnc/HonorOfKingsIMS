package ui;

import service.*;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Comparator;
import java.util.List;

/**
 * Main dashboard panel with tabbed sections for Player Lookup,
 * Team Overview, Hero Browser, and Leaderboard.
 */
public class DashboardPanel extends JPanel {

    private final AuthenticationService authService;
    private final SearchService searchService;
    private final GameDataManager dataManager;
    private final FileStorageService fileService;
    private final Runnable onLogout;

    private JTabbedPane tabbedPane;
    private UserManagementPanel userManagementPanel;

    // --- Player Lookup components ---
    private JTextField playerSearchField;
    private JTable playerTable;
    private DefaultTableModel playerTableModel;
    private JTextArea playerDetailArea;

    // --- Team Overview components ---
    private JTextField teamSearchField;
    private JTextArea teamDetailArea;

    // --- Hero Browser components ---
    private JTextField heroSearchField;
    private JTable heroTable;
    private DefaultTableModel heroTableModel;
    private JTextArea heroDetailArea;

    // --- Leaderboard components ---
    private JTable leaderboardTable;
    private DefaultTableModel leaderboardTableModel;

    // --- Top bar components ---
    private JLabel userLabel;  // updated dynamically after login

    public DashboardPanel(AuthenticationService authService,
                          SearchService searchService,
                          GameDataManager dataManager,
                          FileStorageService fileService,
                          Runnable onLogout) {
        this.authService = authService;
        this.searchService = searchService;
        this.dataManager = dataManager;
        this.fileService = fileService;
        this.onLogout = onLogout;

        setLayout(new BorderLayout());

        // --- Top bar ---
        add(createTopBar(), BorderLayout.NORTH);

        // --- Tabbed content ---
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.PLAIN, 14));

        tabbedPane.addTab("Player Lookup", createPlayerLookupTab());
        tabbedPane.addTab("Team Overview", createTeamOverviewTab());
        tabbedPane.addTab("Hero Browser", createHeroBrowserTab());
        tabbedPane.addTab("Leaderboard", createLeaderboardTab());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ========================================================================
    //  Top Bar
    // ========================================================================

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(30, 60, 120));
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));

        // User info (left) — field is updated after login via updateUserInfo()
        userLabel = new JLabel();
        updateUserInfo();
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        userLabel.setForeground(Color.WHITE);
        bar.add(userLabel, BorderLayout.WEST);

        // Data summary (center)
        JLabel summaryLabel = new JLabel(dataManager.getDataSummary(), SwingConstants.CENTER);
        summaryLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        summaryLabel.setForeground(new Color(200, 210, 230));
        bar.add(summaryLabel, BorderLayout.CENTER);

        // Right-side buttons: Profile + Logout
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        JButton profileButton = new JButton("Profile");
        profileButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        profileButton.setBackground(new Color(50, 140, 80));
        profileButton.setForeground(Color.WHITE);
        profileButton.setFocusPainted(false);
        profileButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        profileButton.addActionListener(e -> openProfileDialog());
        rightPanel.add(profileButton);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        logoutButton.setBackground(new Color(200, 60, 60));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> onLogout.run());
        rightPanel.add(logoutButton);

        bar.add(rightPanel, BorderLayout.EAST);

        return bar;
    }

    private void openProfileDialog() {
        ProfileDialog dialog = new ProfileDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            authService,
            () -> {
                // Called after username change or account deletion
                updateUserInfo();
                try {
                    fileService.saveAll(dataManager);
                } catch (java.io.IOException ex) {
                    System.err.println("[WARN] Save failed: " + ex.getMessage());
                }
                if (!authService.isLoggedIn()) {
                    onLogout.run();  // account was deleted — force logout
                }
            });
        dialog.setVisible(true);
        // Refresh after dialog closes (changes may have been made)
        updateUserInfo();
        refreshAll();
    }

    // ========================================================================
    //  Tab 1: Player Lookup
    // ========================================================================

    private JPanel createPlayerLookupTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top: search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.add(new JLabel("Search:"));
        playerSearchField = new JTextField(20);
        playerSearchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchBar.add(playerSearchField);

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> refreshPlayerTable());
        searchBar.add(searchButton);

        JButton showAllButton = new JButton("Show All");
        showAllButton.addActionListener(e -> {
            playerSearchField.setText("");
            refreshPlayerTable();
        });
        searchBar.add(showAllButton);

        panel.add(searchBar, BorderLayout.NORTH);

        // Center: table + detail split pane
        String[] columns = {"ID", "Name", "Rank", "W/L", "Win Rate", "Team"};
        playerTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        playerTable = new JTable(playerTableModel);
        playerTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        playerTable.setRowHeight(24);
        playerTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        playerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showPlayerDetail();
        });
        JScrollPane tableScroll = new JScrollPane(playerTable);

        playerDetailArea = new JTextArea();
        playerDetailArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        playerDetailArea.setEditable(false);
        playerDetailArea.setBorder(new TitledBorder("Player Details"));
        JScrollPane detailScroll = new JScrollPane(playerDetailArea);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            tableScroll, detailScroll);
        splitPane.setResizeWeight(0.6);
        splitPane.setDividerLocation(300);

        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private void refreshPlayerTable() {
        String keyword = playerSearchField.getText().trim();
        playerTableModel.setRowCount(0);

        List<Player> results = keyword.isEmpty()
            ? dataManager.getAllPlayers()
            : searchService.searchPlayers(keyword);

        for (Player p : results) {
            playerTableModel.addRow(new Object[]{
                p.getId(),
                p.getName(),
                p.getRank().getDisplayName(),
                p.getWinCount() + "/" + p.getLoseCount(),
                String.format("%.1f%%", p.getWinRate()),
                p.isFreeAgent() ? "Free Agent" : p.getTeam().getName()
            });
        }
        if (playerTable.getRowCount() > 0) {
            playerTable.setRowSelectionInterval(0, 0);
        }
    }

    private void showPlayerDetail() {
        int row = playerTable.getSelectedRow();
        if (row < 0) {
            playerDetailArea.setText("");
            return;
        }
        String playerId = (String) playerTableModel.getValueAt(row, 0);
        Player p = dataManager.getPlayerById(playerId);
        if (p == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(p.getId()).append("\n");
        sb.append("Name: ").append(p.getName()).append("\n");
        sb.append("Rank: ").append(p.getRank().getDisplayName())
          .append(" (Tier ").append(p.getRank().getTier()).append(")\n");
        sb.append("Registered: ").append(p.getRegisterDate()).append("\n");
        sb.append("Preferred Role: ").append(p.getPreferredRole().getDisplayName()).append("\n");
        sb.append("Record: ").append(p.getWinCount()).append("W / ")
          .append(p.getLoseCount()).append("L");
        if (p.getTotalGames() > 0) {
            sb.append(" (").append(String.format("%.1f%%", p.getWinRate())).append(")");
        }
        sb.append("\n");
        sb.append("Team: ").append(p.isFreeAgent() ? "Free Agent" : p.getTeam().getName()).append("\n");
        sb.append("Hero Pool (").append(p.getHeroPool().size()).append("): ");
        for (int i = 0; i < p.getHeroPool().size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(p.getHeroPool().get(i).getName());
        }
        sb.append("\n");

        // Match history
        List<MatchRecord> history = searchService.getPlayerMatchHistory(p.getId());
        sb.append("Match History (").append(history.size()).append(" matches):\n");
        int count = 0;
        for (MatchRecord m : history) {
            if (count++ >= 10) { sb.append("  ... and ").append(history.size() - 10).append(" more\n"); break; }
            sb.append("  ").append(m.getDate()).append(" | ")
              .append(m.getTeamA().getName()).append(" vs ").append(m.getTeamB().getName());
            if (m.getMvp() != null && m.getMvp().getId().equals(p.getId())) {
                sb.append(" ★MVP");
            }
            sb.append("\n");
        }

        playerDetailArea.setText(sb.toString());
        playerDetailArea.setCaretPosition(0);
    }

    // ========================================================================
    //  Tab 2: Team Overview
    // ========================================================================

    private JPanel createTeamOverviewTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.add(new JLabel("Team Search:"));
        teamSearchField = new JTextField(20);
        teamSearchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchBar.add(teamSearchField);

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> refreshTeamDetail());
        searchBar.add(searchButton);

        JButton showAllButton = new JButton("Show All Teams");
        showAllButton.addActionListener(e -> {
            teamSearchField.setText("");
            refreshTeamDetail();
        });
        searchBar.add(showAllButton);

        panel.add(searchBar, BorderLayout.NORTH);

        // Detail area
        teamDetailArea = new JTextArea();
        teamDetailArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        teamDetailArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(teamDetailArea);
        panel.add(scroll, BorderLayout.CENTER);

        // Initial load
        StringBuilder sb = new StringBuilder();
        for (Team t : dataManager.getAllTeams()) {
            sb.append(formatTeamDetail(t)).append("\n");
        }
        teamDetailArea.setText(sb.toString());
        teamDetailArea.setCaretPosition(0);

        return panel;
    }

    private void refreshTeamDetail() {
        String keyword = teamSearchField.getText().trim();
        StringBuilder sb = new StringBuilder();

        if (keyword.isEmpty()) {
            for (Team t : dataManager.getAllTeams()) {
                sb.append(formatTeamDetail(t)).append("\n");
            }
        } else {
            List<Team> results = searchService.searchTeams(keyword);
            if (results.isEmpty()) {
                sb.append("No teams found matching \"").append(keyword).append("\".\n");
            } else {
                for (Team t : results) {
                    sb.append(formatTeamDetail(t)).append("\n");
                }
            }
        }

        teamDetailArea.setText(sb.toString());
        teamDetailArea.setCaretPosition(0);
    }

    private String formatTeamDetail(Team t) {
        StringBuilder sb = new StringBuilder();
        sb.append("══════════════════════════════════════════════\n");
        sb.append("Team: ").append(t.getName()).append("  [ID: ").append(t.getId()).append("]\n");
        sb.append("Created: ").append(t.getCreationDate()).append("\n");
        sb.append("Record: ").append(t.getTotalWins()).append("W / ")
          .append(t.getTotalLosses()).append("L");
        if (t.getTotalGames() > 0) {
            sb.append(" (").append(String.format("%.1f%%", t.getWinRate())).append(")");
        }
        sb.append("\n");
        sb.append("Roster (").append(t.getPlayerCount()).append(" players):\n");
        for (Player p : t.getPlayers()) {
            sb.append(String.format("  %-4s %-15s %-10s %-8s %s\n",
                p.getId(), p.getName(), p.getRank().getDisplayName(),
                String.format("%.0f%%", p.getWinRate()),
                p.getPreferredRole().getDisplayName()));
        }
        return sb.toString();
    }

    // ========================================================================
    //  Tab 3: Hero Browser
    // ========================================================================

    private JPanel createHeroBrowserTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.add(new JLabel("Hero Search:"));
        heroSearchField = new JTextField(20);
        heroSearchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        searchBar.add(heroSearchField);

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> refreshHeroTable());
        searchBar.add(searchButton);

        JButton showAllButton = new JButton("Show All");
        showAllButton.addActionListener(e -> {
            heroSearchField.setText("");
            refreshHeroTable();
        });
        searchBar.add(showAllButton);

        panel.add(searchBar, BorderLayout.NORTH);

        // Table + detail
        String[] columns = {"ID", "Name", "Role", "Combat Power", "Equipment"};
        heroTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        heroTable = new JTable(heroTableModel);
        heroTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        heroTable.setRowHeight(24);
        heroTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        heroTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showHeroDetail();
        });
        JScrollPane tableScroll = new JScrollPane(heroTable);

        heroDetailArea = new JTextArea();
        heroDetailArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        heroDetailArea.setEditable(false);
        heroDetailArea.setBorder(new TitledBorder("Hero Details"));
        JScrollPane detailScroll = new JScrollPane(heroDetailArea);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            tableScroll, detailScroll);
        splitPane.setResizeWeight(0.6);
        splitPane.setDividerLocation(300);

        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private void refreshHeroTable() {
        String keyword = heroSearchField.getText().trim();
        heroTableModel.setRowCount(0);

        List<Hero> results = keyword.isEmpty()
            ? dataManager.getAllHeroes()
            : searchService.searchHeroes(keyword);

        for (Hero h : results) {
            heroTableModel.addRow(new Object[]{
                h.getId(),
                h.getName(),
                h.getRole().getDisplayName(),
                h.getCombatPower(),
                h.getRecommendedEquipment().size() + " items"
            });
        }
        if (heroTable.getRowCount() > 0) {
            heroTable.setRowSelectionInterval(0, 0);
        }
    }

    private void showHeroDetail() {
        int row = heroTable.getSelectedRow();
        if (row < 0) {
            heroDetailArea.setText("");
            return;
        }
        String heroId = (String) heroTableModel.getValueAt(row, 0);
        Hero h = dataManager.getHeroById(heroId);
        if (h == null) return;

        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(h.getId()).append("\n");
        sb.append("Name: ").append(h.getName()).append("\n");
        sb.append("Role: ").append(h.getRole().getDisplayName()).append("\n");
        sb.append("Combat Power: ").append(h.getCombatPower()).append("\n");
        sb.append("Base Stats:\n");
        HeroStats s = h.getBaseStats();
        sb.append(String.format("  HP: %d  |  ATK: %d  |  DEF: %d\n", s.getHp(), s.getAttack(), s.getDefense()));
        sb.append(String.format("  AP: %d  |  ASPD: %.2f  |  SPD: %d\n", s.getAbilityPower(), s.getAttackSpeed(), s.getMoveSpeed()));
        sb.append("\nRecommended Equipment (").append(h.getRecommendedEquipment().size()).append("):\n");
        for (Equipment eq : h.getRecommendedEquipment()) {
            sb.append(String.format("  %-18s [%s] %d gold | Bonuses: %s\n",
                eq.getName(), eq.getType().getDisplayName(), eq.getPrice(), eq.getStatBonuses()));
        }

        heroDetailArea.setText(sb.toString());
        heroDetailArea.setCaretPosition(0);
    }

    // ========================================================================
    //  Tab 4: Leaderboard
    // ========================================================================

    private JPanel createLeaderboardTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Header
        JLabel headerLabel = new JLabel("Player Rankings — by Tier & Win Rate",
            SwingConstants.CENTER);
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        headerLabel.setForeground(new Color(30, 60, 120));
        panel.add(headerLabel, BorderLayout.NORTH);

        // Table
        String[] columns = {"#", "ID", "Name", "Rank", "Win Rate", "Games", "Team"};
        leaderboardTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        leaderboardTable = new JTable(leaderboardTableModel);
        leaderboardTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        leaderboardTable.setRowHeight(24);
        leaderboardTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        // Set column widths
        leaderboardTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        leaderboardTable.getColumnModel().getColumn(1).setPreferredWidth(60);
        leaderboardTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        leaderboardTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        leaderboardTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        leaderboardTable.getColumnModel().getColumn(5).setPreferredWidth(60);
        leaderboardTable.getColumnModel().getColumn(6).setPreferredWidth(150);

        JScrollPane scroll = new JScrollPane(leaderboardTable);

        // Refresh button
        JButton refreshButton = new JButton("Refresh Leaderboard");
        refreshButton.addActionListener(e -> refreshLeaderboard());
        JPanel buttonBar = new JPanel();
        buttonBar.add(refreshButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(buttonBar, BorderLayout.NORTH);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshLeaderboard() {
        leaderboardTableModel.setRowCount(0);

        // Sort: by tier descending, then by win rate descending
        List<Player> sorted = dataManager.getAllPlayers();
        sorted.sort(Comparator
            .comparingInt((Player p) -> p.getRank().getTier()).reversed()
            .thenComparingDouble(p -> -p.getWinRate()));

        int rank = 0;
        for (Player p : sorted) {
            rank++;
            leaderboardTableModel.addRow(new Object[]{
                rank,
                p.getId(),
                p.getName(),
                p.getRank().getDisplayName(),
                String.format("%.1f%%", p.getWinRate()),
                p.getTotalGames(),
                p.isFreeAgent() ? "Free Agent" : p.getTeam().getName()
            });
        }
    }

    // ========================================================================
    //  Public Methods
    // ========================================================================

    /** Updates the top-bar user label with the current logged-in user. */
    private void updateUserInfo() {
        if (userLabel == null) return;
        Person user = authService.getCurrentUser();
        if (user != null) {
            userLabel.setText("Logged in: " + user.getName() + " (" + user.getRole() + ")");
        } else {
            userLabel.setText("Logged in: Unknown");
        }
    }

    /** Refreshes all tabs to reflect current data. */
    public void refreshAll() {
        updateUserInfo();
        refreshPlayerTable();
        refreshLeaderboard();
        refreshHeroTable();
        // Team detail updates on search
        StringBuilder sb = new StringBuilder();
        for (Team t : dataManager.getAllTeams()) {
            sb.append(formatTeamDetail(t)).append("\n");
        }
        teamDetailArea.setText(sb.toString());
        teamDetailArea.setCaretPosition(0);

        // Dynamically manage User Management tab based on login state
        // (constructor runs before login, so we must add/remove here)
        updateUserManagementTab();
    }

    /**
     * Adds or removes the User Management tab depending on whether the
     * currently logged-in user is a Super Admin.  Called from refreshAll()
     * so it re-evaluates after every login / logout.
     */
    private void updateUserManagementTab() {
        int tabIndex = tabbedPane.indexOfTab("User Mgmt");
        boolean tabExists = tabIndex >= 0;

        if (authService.isSuperAdmin()) {
            if (!tabExists) {
                userManagementPanel = new UserManagementPanel(authService,
                    dataManager, this::refreshAll);
                // Insert before the last tab (Leaderboard) so it appears
                // between Leaderboard and any future tabs
                tabbedPane.insertTab("User Mgmt", null, userManagementPanel,
                    null, tabbedPane.getTabCount());
                tabbedPane.setSelectedComponent(userManagementPanel);
            } else {
                userManagementPanel.refreshUserTable();
            }
        } else {
            if (tabExists) {
                tabbedPane.removeTabAt(tabIndex);
                userManagementPanel = null;
            }
        }
    }
}
