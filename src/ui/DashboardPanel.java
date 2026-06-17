package ui;

import service.*;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Main dashboard panel with tabbed sections for Player Lookup,
 * Team Overview, Hero Browser, and Leaderboard.
 * Admin users see Add/Edit/Delete buttons for Player and Team CRUD.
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
    private JButton addPlayerBtn, editPlayerBtn, deletePlayerBtn;

    // --- Team Overview components ---
    private JTextField teamSearchField;
    private JTable teamListTable;
    private DefaultTableModel teamListTableModel;
    private JTable teamMemberTable;
    private DefaultTableModel teamMemberTableModel;
    private JTextArea teamDetailArea;
    private JButton addTeamBtn, editTeamBtn, deleteTeamBtn;
    private Team selectedTeam;

    // --- Hero Browser components ---
    private JTextField heroSearchField;
    private JTable heroTable;
    private DefaultTableModel heroTableModel;
    private JTextArea heroDetailArea;

    // --- Leaderboard components ---
    private JTable leaderboardTable;
    private DefaultTableModel leaderboardTableModel;

    // --- Top bar components ---
    private JLabel userLabel;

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
        add(createTopBar(), BorderLayout.NORTH);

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

        userLabel = new JLabel();
        updateUserInfo();
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        userLabel.setForeground(Color.WHITE);
        bar.add(userLabel, BorderLayout.WEST);

        JLabel summaryLabel = new JLabel(dataManager.getDataSummary(), SwingConstants.CENTER);
        summaryLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        summaryLabel.setForeground(new Color(200, 210, 230));
        bar.add(summaryLabel, BorderLayout.CENTER);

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
            (JFrame) SwingUtilities.getWindowAncestor(this), authService, () -> {
                updateUserInfo();
                saveData();
                if (!authService.isLoggedIn()) onLogout.run();
            });
        dialog.setVisible(true);
        updateUserInfo();
        refreshAll();
    }

    // ========================================================================
    //  Tab 1: Player Lookup  (with Admin CRUD)
    // ========================================================================

    private JPanel createPlayerLookupTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top bar: search + admin buttons
        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.add(new JLabel("Search:"));
        playerSearchField = new JTextField(20);
        searchBar.add(playerSearchField);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> refreshPlayerTable());
        searchBar.add(searchBtn);
        JButton showAllBtn = new JButton("Show All");
        showAllBtn.addActionListener(e -> { playerSearchField.setText(""); refreshPlayerTable(); });
        searchBar.add(showAllBtn);
        topBar.add(searchBar, BorderLayout.WEST);

        JPanel adminBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        addPlayerBtn = new JButton("Add Player");
        addPlayerBtn.addActionListener(e -> addPlayerDialog());
        adminBar.add(addPlayerBtn);
        editPlayerBtn = new JButton("Edit Player");
        editPlayerBtn.addActionListener(e -> editPlayerDialog());
        adminBar.add(editPlayerBtn);
        deletePlayerBtn = new JButton("Delete Player");
        deletePlayerBtn.setForeground(Color.RED);
        deletePlayerBtn.addActionListener(e -> deletePlayerDialog());
        adminBar.add(deletePlayerBtn);
        topBar.add(adminBar, BorderLayout.EAST);

        updateAdminButtons();
        panel.add(topBar, BorderLayout.NORTH);

        // Table + detail split
        String[] cols = {"ID", "Name", "Rank", "W/L", "Win Rate", "Team"};
        playerTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        playerTable = new JTable(playerTableModel);
        playerTable.setRowHeight(24);
        playerTable.getSelectionModel().addListSelectionListener(
            e -> { if (!e.getValueIsAdjusting()) showPlayerDetail(); });
        JScrollPane tableScroll = new JScrollPane(playerTable);

        playerDetailArea = new JTextArea();
        playerDetailArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        playerDetailArea.setEditable(false);
        playerDetailArea.setBorder(new TitledBorder("Player Details"));
        JScrollPane detailScroll = new JScrollPane(playerDetailArea);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, detailScroll);
        split.setResizeWeight(0.6);
        split.setDividerLocation(300);
        panel.add(split, BorderLayout.CENTER);

        return panel;
    }

    private void updateAdminButtons() {
        boolean admin = authService.isAdmin();
        addPlayerBtn.setVisible(admin);
        editPlayerBtn.setVisible(admin);
        deletePlayerBtn.setVisible(admin);
    }

    // --- Player CRUD dialogs ---

    private void addPlayerDialog() {
        JTextField idF = new JTextField(15), nameF = new JTextField(15);
        JPasswordField pwF = new JPasswordField(15);
        JComboBox<PlayerRank> rankC = new JComboBox<>(PlayerRank.values());
        JComboBox<HeroRole> roleC = new JComboBox<>(HeroRole.values());

        JPanel p = new JPanel(new GridLayout(5, 2, 6, 6));
        p.add(new JLabel("ID:"));          p.add(idF);
        p.add(new JLabel("Username:"));    p.add(nameF);
        p.add(new JLabel("Password:"));    p.add(pwF);
        p.add(new JLabel("Rank:"));         p.add(rankC);
        p.add(new JLabel("Preferred Role:")); p.add(roleC);

        if (JOptionPane.showConfirmDialog(this, p, "Add Player",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        String result = authService.registerPlayer(idF.getText().trim(), nameF.getText().trim(),
            new String(pwF.getPassword()), (PlayerRank) rankC.getSelectedItem(),
            (HeroRole) roleC.getSelectedItem());
        if (result != null) {
            JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            saveData(); refreshPlayerTable();
        }
    }

    private void editPlayerDialog() {
        int row = playerTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a player first."); return; }
        Player pl = dataManager.getPlayerById((String) playerTableModel.getValueAt(row, 0));
        if (pl == null) return;

        JTextField nameF = new JTextField(pl.getName(), 15);
        JComboBox<PlayerRank> rankC = new JComboBox<>(PlayerRank.values());
        rankC.setSelectedItem(pl.getRank());
        JComboBox<HeroRole> roleC = new JComboBox<>(HeroRole.values());
        roleC.setSelectedItem(pl.getPreferredRole());

        JPanel p = new JPanel(new GridLayout(3, 2, 6, 6));
        p.add(new JLabel("Username:"));    p.add(nameF);
        p.add(new JLabel("Rank:"));         p.add(rankC);
        p.add(new JLabel("Preferred Role:")); p.add(roleC);

        if (JOptionPane.showConfirmDialog(this, p, "Edit Player " + pl.getId(),
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        pl.setName(nameF.getText().trim());
        pl.setRank((PlayerRank) rankC.getSelectedItem());
        pl.setPreferredRole((HeroRole) roleC.getSelectedItem());
        saveData(); refreshPlayerTable(); showPlayerDetail();
    }

    private void deletePlayerDialog() {
        int row = playerTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a player first."); return; }
        String id = (String) playerTableModel.getValueAt(row, 0);
        Player pl = dataManager.getPlayerById(id);
        if (pl == null) return;

        if (JOptionPane.showConfirmDialog(this,
                "Delete player \"" + pl.getName() + "\" (" + id + ")?\nThis cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;

        dataManager.removePlayer(id);
        saveData(); refreshPlayerTable();
        playerDetailArea.setText("");
    }

    // --- Player table ---

    private void refreshPlayerTable() {
        String kw = playerSearchField.getText().trim();
        playerTableModel.setRowCount(0);
        List<Player> results = kw.isEmpty() ? dataManager.getAllPlayers()
            : searchService.searchPlayers(kw);
        for (Player p : results) {
            playerTableModel.addRow(new Object[]{p.getId(), p.getName(),
                p.getRank().getDisplayName(), p.getWinCount() + "/" + p.getLoseCount(),
                String.format("%.1f%%", p.getWinRate()),
                p.isFreeAgent() ? "Free Agent" : p.getTeam().getName()});
        }
        if (playerTable.getRowCount() > 0) playerTable.setRowSelectionInterval(0, 0);
    }

    private void showPlayerDetail() {
        int row = playerTable.getSelectedRow();
        if (row < 0) { playerDetailArea.setText(""); return; }
        Player p = dataManager.getPlayerById((String) playerTableModel.getValueAt(row, 0));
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
        if (p.getTotalGames() > 0)
            sb.append(" (").append(String.format("%.1f%%", p.getWinRate())).append(")");
        sb.append("\nTeam: ").append(p.isFreeAgent() ? "Free Agent" : p.getTeam().getName()).append("\n");
        sb.append("Hero Pool (").append(p.getHeroPool().size()).append("): ");
        for (int i = 0; i < p.getHeroPool().size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(p.getHeroPool().get(i).getName());
        }
        sb.append("\n");
        List<MatchRecord> hist = searchService.getPlayerMatchHistory(p.getId());
        sb.append("Match History (").append(hist.size()).append("):\n");
        int n = 0;
        for (MatchRecord m : hist) {
            if (n++ >= 10) { sb.append("  ... and ").append(hist.size() - 10).append(" more\n"); break; }
            sb.append("  ").append(m.getDate()).append(" | ")
              .append(m.getTeamA().getName()).append(" vs ").append(m.getTeamB().getName());
            if (m.getMvp() != null && m.getMvp().getId().equals(p.getId())) sb.append(" ★MVP");
            sb.append("\n");
        }
        playerDetailArea.setText(sb.toString());
        playerDetailArea.setCaretPosition(0);
    }

    // ========================================================================
    //  Tab 2: Team Overview  (JSplitPane overhaul + Admin CRUD)
    // ========================================================================

    private JPanel createTeamOverviewTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout(8, 0));
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.add(new JLabel("Search:"));
        teamSearchField = new JTextField(20);
        searchBar.add(teamSearchField);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> refreshTeamList());
        searchBar.add(searchBtn);
        JButton showAllBtn = new JButton("Show All");
        showAllBtn.addActionListener(e -> { teamSearchField.setText(""); refreshTeamList(); });
        searchBar.add(showAllBtn);
        topBar.add(searchBar, BorderLayout.WEST);

        JPanel adminBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        addTeamBtn = new JButton("Add Team");
        addTeamBtn.addActionListener(e -> addTeamDialog());
        adminBar.add(addTeamBtn);
        editTeamBtn = new JButton("Edit Team");
        editTeamBtn.addActionListener(e -> editTeamDialog());
        adminBar.add(editTeamBtn);
        deleteTeamBtn = new JButton("Delete Team");
        deleteTeamBtn.setForeground(Color.RED);
        deleteTeamBtn.addActionListener(e -> deleteTeamDialog());
        adminBar.add(deleteTeamBtn);
        topBar.add(adminBar, BorderLayout.EAST);

        panel.add(topBar, BorderLayout.NORTH);

        // Left: team list table
        String[] teamCols = {"ID", "Name", "W/L", "Win Rate"};
        teamListTableModel = new DefaultTableModel(teamCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        teamListTable = new JTable(teamListTableModel);
        teamListTable.setRowHeight(24);
        teamListTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        teamListTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        teamListTable.getSelectionModel().addListSelectionListener(
            e -> { if (!e.getValueIsAdjusting()) onTeamSelected(); });
        JScrollPane leftScroll = new JScrollPane(teamListTable);
        leftScroll.setPreferredSize(new Dimension(300, 300));

        // Right: team info + member table in a VERTICAL split pane (draggable divider)
        teamDetailArea = new JTextArea();
        teamDetailArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        teamDetailArea.setEditable(false);
        JScrollPane infoScroll = new JScrollPane(teamDetailArea);
        infoScroll.setBorder(new TitledBorder("Team Info"));

        String[] memberCols = {"ID", "Name", "Rank", "Win Rate", "Role"};
        teamMemberTableModel = new DefaultTableModel(memberCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        teamMemberTable = new JTable(teamMemberTableModel);
        teamMemberTable.setRowHeight(24);
        JScrollPane memberScroll = new JScrollPane(teamMemberTable);
        memberScroll.setBorder(new TitledBorder("Roster"));

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            infoScroll, memberScroll);
        rightSplit.setResizeWeight(0.35);
        rightSplit.setDividerLocation(200);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
            leftScroll, rightSplit);
        split.setResizeWeight(0.35);
        split.setDividerLocation(300);
        panel.add(split, BorderLayout.CENTER);

        refreshTeamList();
        return panel;
    }

    private void refreshTeamList() {
        String kw = teamSearchField.getText().trim();
        teamListTableModel.setRowCount(0);
        List<Team> results = kw.isEmpty() ? dataManager.getAllTeams()
            : searchService.searchTeams(kw);
        for (Team t : results) {
            teamListTableModel.addRow(new Object[]{t.getId(), t.getName(),
                t.getTotalWins() + "/" + t.getTotalLosses(),
                String.format("%.1f%%", t.getWinRate())});
        }
        if (teamListTable.getRowCount() > 0) teamListTable.setRowSelectionInterval(0, 0);
    }

    private void onTeamSelected() {
        int row = teamListTable.getSelectedRow();
        if (row < 0) { teamDetailArea.setText(""); teamMemberTableModel.setRowCount(0); return; }
        selectedTeam = dataManager.getTeamById((String) teamListTableModel.getValueAt(row, 0));
        if (selectedTeam == null) return;
        Team t = selectedTeam;
        StringBuilder sb = new StringBuilder();
        sb.append("Team: ").append(t.getName()).append("  [ID: ").append(t.getId()).append("]\n");
        sb.append("Coach: ").append(t.getCoach().isEmpty() ? "(none)" : t.getCoach()).append("\n");
        sb.append("Region: ").append(t.getRegion().isEmpty() ? "(none)" : t.getRegion()).append("\n");
        sb.append("Created: ").append(t.getCreationDate()).append("\n");
        sb.append("Record: ").append(t.getTotalWins()).append("W / ")
          .append(t.getTotalLosses()).append("L");
        if (t.getTotalGames() > 0)
            sb.append(" (").append(String.format("%.1f%%", t.getWinRate())).append(")");
        sb.append("\nPlayers: ").append(t.getPlayerCount());
        teamDetailArea.setText(sb.toString());

        teamMemberTableModel.setRowCount(0);
        for (Player p : t.getPlayers()) {
            teamMemberTableModel.addRow(new Object[]{p.getId(), p.getName(),
                p.getRank().getDisplayName(), String.format("%.1f%%", p.getWinRate()),
                p.getPreferredRole().getDisplayName()});
        }
    }

    // --- Team CRUD dialogs (full fields + roster management) ---

    private void addTeamDialog() {
        JTextField idF = new JTextField(20), nameF = new JTextField(20);
        JTextField coachF = new JTextField(20), regionF = new JTextField(20);
        JTextField winsF = new JTextField("0", 5), lossesF = new JTextField("0", 5);

        JPanel form = new JPanel(new GridLayout(6, 2, 6, 6));
        form.add(new JLabel("ID:"));       form.add(idF);
        form.add(new JLabel("Name:"));     form.add(nameF);
        form.add(new JLabel("Coach:"));    form.add(coachF);
        form.add(new JLabel("Region:"));   form.add(regionF);
        form.add(new JLabel("Wins:"));     form.add(winsF);
        form.add(new JLabel("Losses:"));   form.add(lossesF);

        // Roster picker — all players shown with checkboxes
        List<Player> allPlayers = dataManager.getAllPlayers();
        List<JCheckBox> checkBoxes = new ArrayList<>();
        JPanel rosterPanel = new JPanel();
        rosterPanel.setLayout(new BoxLayout(rosterPanel, BoxLayout.Y_AXIS));
        JScrollPane rosterScroll = new JScrollPane(rosterPanel);
        rosterScroll.setPreferredSize(new Dimension(350, 150));
        rosterScroll.setBorder(new TitledBorder("Select Roster"));
        for (Player pl : allPlayers) {
            JCheckBox cb = new JCheckBox(pl.getId() + " - " + pl.getName()
                + " [" + pl.getRank().getDisplayName() + "]");
            checkBoxes.add(cb);
            rosterPanel.add(cb);
        }

        JPanel mainPanel = new JPanel(new BorderLayout(8, 8));
        mainPanel.add(form, BorderLayout.NORTH);
        mainPanel.add(rosterScroll, BorderLayout.CENTER);

        if (JOptionPane.showConfirmDialog(this, mainPanel, "Add Team",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        String id = idF.getText().trim();
        String name = nameF.getText().trim();
        if (id.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID and Name cannot be empty."); return;
        }
        if (dataManager.getTeamById(id) != null) {
            JOptionPane.showMessageDialog(this, "Team ID already exists."); return;
        }

        Team team = new Team(id, name, coachF.getText().trim(), regionF.getText().trim(),
            LocalDate.now());
        try { team.setTotalWins(Integer.parseInt(winsF.getText().trim())); } catch (NumberFormatException ignored) {}
        try { team.setTotalLosses(Integer.parseInt(lossesF.getText().trim())); } catch (NumberFormatException ignored) {}
        dataManager.addTeam(team);

        // Apply roster selections: add checked players to the team
        for (int i = 0; i < checkBoxes.size(); i++) {
            if (checkBoxes.get(i).isSelected()) {
                team.addPlayer(allPlayers.get(i));  // handles bidirectional update
            }
        }
        saveData(); refreshTeamList();
    }

    private void editTeamDialog() {
        if (selectedTeam == null) {
            JOptionPane.showMessageDialog(this, "Select a team first."); return;
        }
        Team t = selectedTeam;
        JTextField nameF = new JTextField(t.getName(), 20);
        JTextField coachF = new JTextField(t.getCoach(), 20);
        JTextField regionF = new JTextField(t.getRegion(), 20);
        JTextField winsF = new JTextField(String.valueOf(t.getTotalWins()), 5);
        JTextField lossesF = new JTextField(String.valueOf(t.getTotalLosses()), 5);

        JPanel form = new JPanel(new GridLayout(5, 2, 6, 6));
        form.add(new JLabel("Name:"));     form.add(nameF);
        form.add(new JLabel("Coach:"));    form.add(coachF);
        form.add(new JLabel("Region:"));   form.add(regionF);
        form.add(new JLabel("Wins:"));     form.add(winsF);
        form.add(new JLabel("Losses:"));   form.add(lossesF);

        // Roster picker — pre-check current team members
        List<Player> allPlayers = dataManager.getAllPlayers();
        List<JCheckBox> checkBoxes = new ArrayList<>();
        JPanel rosterPanel = new JPanel();
        rosterPanel.setLayout(new BoxLayout(rosterPanel, BoxLayout.Y_AXIS));
        JScrollPane rosterScroll = new JScrollPane(rosterPanel);
        rosterScroll.setPreferredSize(new Dimension(350, 150));
        rosterScroll.setBorder(new TitledBorder("Edit Roster"));
        for (Player pl : allPlayers) {
            boolean inTeam = t.getPlayers().contains(pl);
            JCheckBox cb = new JCheckBox(pl.getId() + " - " + pl.getName()
                + " [" + pl.getRank().getDisplayName() + "]", inTeam);
            checkBoxes.add(cb);
            rosterPanel.add(cb);
        }

        JPanel mainPanel = new JPanel(new BorderLayout(8, 8));
        mainPanel.add(form, BorderLayout.NORTH);
        mainPanel.add(rosterScroll, BorderLayout.CENTER);

        if (JOptionPane.showConfirmDialog(this, mainPanel, "Edit Team " + t.getId(),
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;

        t.setName(nameF.getText().trim());
        t.setCoach(coachF.getText().trim());
        t.setRegion(regionF.getText().trim());
        try { t.setTotalWins(Integer.parseInt(winsF.getText().trim())); } catch (NumberFormatException ignored) {}
        try { t.setTotalLosses(Integer.parseInt(lossesF.getText().trim())); } catch (NumberFormatException ignored) {}

        // Reconcile roster: add newly checked players, remove unchecked ones
        for (int i = 0; i < checkBoxes.size(); i++) {
            Player pl = allPlayers.get(i);
            boolean checked = checkBoxes.get(i).isSelected();
            boolean inTeam = t.getPlayers().contains(pl);
            if (checked && !inTeam) {
                t.addPlayer(pl);
            } else if (!checked && inTeam) {
                t.removePlayer(pl);
            }
        }
        saveData(); onTeamSelected(); refreshTeamList();
    }

    private void deleteTeamDialog() {
        if (selectedTeam == null) {
            JOptionPane.showMessageDialog(this, "Select a team first."); return;
        }
        Team t = selectedTeam;
        if (JOptionPane.showConfirmDialog(this,
                "Delete team \"" + t.getName() + "\" (" + t.getId() + ")?\n"
                + "Players will become free agents.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) return;

        dataManager.removeTeam(t.getId());
        selectedTeam = null;
        teamDetailArea.setText("");
        teamMemberTableModel.setRowCount(0);
        saveData(); refreshTeamList();
    }

    // ========================================================================
    //  Tab 3: Hero Browser
    // ========================================================================

    private JPanel createHeroBrowserTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchBar.add(new JLabel("Hero Search:"));
        heroSearchField = new JTextField(20);
        searchBar.add(heroSearchField);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> refreshHeroTable());
        searchBar.add(searchBtn);
        JButton showAllBtn = new JButton("Show All");
        showAllBtn.addActionListener(e -> { heroSearchField.setText(""); refreshHeroTable(); });
        searchBar.add(showAllBtn);
        panel.add(searchBar, BorderLayout.NORTH);

        String[] cols = {"ID", "Name", "Role", "Combat Power", "Equipment"};
        heroTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        heroTable = new JTable(heroTableModel);
        heroTable.setRowHeight(24);
        heroTable.getSelectionModel().addListSelectionListener(
            e -> { if (!e.getValueIsAdjusting()) showHeroDetail(); });
        JScrollPane tableScroll = new JScrollPane(heroTable);

        heroDetailArea = new JTextArea();
        heroDetailArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        heroDetailArea.setEditable(false);
        heroDetailArea.setBorder(new TitledBorder("Hero Details"));
        JScrollPane detailScroll = new JScrollPane(heroDetailArea);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, detailScroll);
        split.setResizeWeight(0.6);
        split.setDividerLocation(300);
        panel.add(split, BorderLayout.CENTER);

        return panel;
    }

    private void refreshHeroTable() {
        String kw = heroSearchField.getText().trim();
        heroTableModel.setRowCount(0);
        List<Hero> results = kw.isEmpty() ? dataManager.getAllHeroes()
            : searchService.searchHeroes(kw);
        for (Hero h : results) {
            heroTableModel.addRow(new Object[]{h.getId(), h.getName(),
                h.getRole().getDisplayName(), h.getCombatPower(),
                h.getRecommendedEquipment().size() + " items"});
        }
        if (heroTable.getRowCount() > 0) heroTable.setRowSelectionInterval(0, 0);
    }

    private void showHeroDetail() {
        int row = heroTable.getSelectedRow();
        if (row < 0) { heroDetailArea.setText(""); return; }
        Hero h = dataManager.getHeroById((String) heroTableModel.getValueAt(row, 0));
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

        JLabel headerLabel = new JLabel("Player Rankings — by Tier & Win Rate", SwingConstants.CENTER);
        Font baseFont = UIManager.getFont("Label.font");
        headerLabel.setFont(baseFont.deriveFont(Font.BOLD, baseFont.getSize() + 4f));
        headerLabel.setForeground(new Color(30, 60, 120));
        panel.add(headerLabel, BorderLayout.NORTH);

        String[] cols = {"#", "ID", "Name", "Rank", "Win Rate", "Games", "Team"};
        leaderboardTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        leaderboardTable = new JTable(leaderboardTableModel);
        leaderboardTable.setRowHeight(24);
        leaderboardTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        leaderboardTable.getColumnModel().getColumn(1).setPreferredWidth(60);
        leaderboardTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        leaderboardTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        leaderboardTable.getColumnModel().getColumn(4).setPreferredWidth(80);
        leaderboardTable.getColumnModel().getColumn(5).setPreferredWidth(60);
        leaderboardTable.getColumnModel().getColumn(6).setPreferredWidth(150);
        JScrollPane scroll = new JScrollPane(leaderboardTable);

        JButton refreshBtn = new JButton("Refresh Leaderboard");
        refreshBtn.addActionListener(e -> refreshLeaderboard());
        JPanel btnBar = new JPanel(); btnBar.add(refreshBtn);
        JPanel bottom = new JPanel(new BorderLayout()); bottom.add(btnBar, BorderLayout.NORTH);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshLeaderboard() {
        leaderboardTableModel.setRowCount(0);
        List<Player> sorted = new ArrayList<>(dataManager.getAllPlayers());
        sorted.sort(Comparator
            .comparingInt((Player p) -> p.getRank().getTier()).reversed()
            .thenComparingDouble(p -> -p.getWinRate()));
        int rank = 0;
        for (Player p : sorted) {
            rank++;
            leaderboardTableModel.addRow(new Object[]{rank, p.getId(), p.getName(),
                p.getRank().getDisplayName(), String.format("%.1f%%", p.getWinRate()),
                p.getTotalGames(), p.isFreeAgent() ? "Free Agent" : p.getTeam().getName()});
        }
    }

    // ========================================================================
    //  Helpers
    // ========================================================================

    private void saveData() {
        try { fileService.saveAll(dataManager); }
        catch (IOException ex) { System.err.println("[ERROR] Save failed: " + ex.getMessage()); }
    }

    private void updateUserInfo() {
        if (userLabel == null) return;
        Person user = authService.getCurrentUser();
        if (user != null)
            userLabel.setText("Logged in: " + user.getName() + " (" + user.getRole() + ")");
        else userLabel.setText("Logged in: Unknown");
    }

    // ========================================================================
    //  Public Methods
    // ========================================================================

    public void refreshAll() {
        updateUserInfo();
        updateAdminButtons();
        refreshPlayerTable();
        refreshTeamList();
        if (selectedTeam != null) onTeamSelected();
        refreshHeroTable();
        refreshLeaderboard();
        if (userManagementPanel != null) userManagementPanel.refreshUserTable();
    }

    public void addAccountManagementTab() {
        if (tabbedPane.indexOfTab("Account Management") >= 0) return;
        userManagementPanel = new UserManagementPanel(authService, dataManager, this::refreshAll);
        tabbedPane.addTab("Account Management", userManagementPanel);
        tabbedPane.setSelectedComponent(userManagementPanel);
        tabbedPane.revalidate();
        tabbedPane.repaint();
    }

    public void removeAccountManagementTab() {
        int idx = tabbedPane.indexOfTab("Account Management");
        if (idx >= 0) { tabbedPane.removeTabAt(idx); userManagementPanel = null;
            tabbedPane.revalidate(); tabbedPane.repaint(); }
    }
}
