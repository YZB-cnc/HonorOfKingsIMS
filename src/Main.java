import model.*;
import service.*;
import ui.MainFrame;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Application entry point.
 * Initializes services, loads persisted data (or creates demo data),
 * and launches the Swing GUI on the Event Dispatch Thread.
 */
public class Main {

    private static final String DATA_DIR = "data";

    public static void main(String[] args) {
        // --- Initialize services ---
        GameDataManager dataManager = new GameDataManager();
        FileStorageService fileService = new FileStorageService(DATA_DIR);

        // --- Load persisted data ---
        try {
            if (fileService.dataFilesExist()) {
                fileService.loadAll(dataManager);
                System.out.println("[INFO] Data loaded. " + dataManager.getDataSummary());
            } else {
                System.out.println("[INFO] No data files found. Loading demo dataset...");
                loadDemoData(dataManager);
                fileService.saveAll(dataManager);
                System.out.println("[INFO] Demo data saved. " + dataManager.getDataSummary());
            }
        } catch (IOException e) {
            System.err.println("[WARN] Could not load/save data: " + e.getMessage());
            System.out.println("[INFO] Loading demo dataset in memory only...");
            loadDemoData(dataManager);
        }

        AuthenticationService authService = new AuthenticationService(dataManager);
        SearchService searchService = new SearchService(dataManager);

        // --- Print credentials to console ---
        printCredentials(dataManager);

        // --- Launch GUI on EDT ---
        SwingUtilities.invokeLater(() -> {
            // Global font scaling for high-DPI displays
            Font defaultFont = new Font("SansSerif", Font.PLAIN, 16);
            Font monoFont = new Font("Monospaced", Font.PLAIN, 14);
            UIManager.put("Button.font", defaultFont);
            UIManager.put("Label.font", defaultFont);
            UIManager.put("TextField.font", defaultFont);
            UIManager.put("PasswordField.font", defaultFont);
            UIManager.put("Table.font", new Font("SansSerif", Font.PLAIN, 14));
            UIManager.put("TableHeader.font", new Font("SansSerif", Font.BOLD, 14));
            UIManager.put("TabbedPane.font", new Font("SansSerif", Font.PLAIN, 15));
            UIManager.put("TextArea.font", monoFont);
            UIManager.put("TitledBorder.font", new Font("SansSerif", Font.BOLD, 14));
            UIManager.put("ComboBox.font", defaultFont);

            // Use cross-platform Metal L&F — respects explicit JButton background/foreground
            // (Windows system L&F ignores setBackground on JButton, causing white-on-white)
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}

            MainFrame frame = new MainFrame(authService, searchService,
                dataManager, fileService);
            frame.setVisible(true);
        });
    }

    // ========================================================================
    //  Demo Data (used when no CSV files exist)
    // ========================================================================

    private static void loadDemoData(GameDataManager dm) {
        // --- Equipment ---
        Equipment e1 = new Equipment("EQ001", "Infinity Blade", EquipmentType.ATTACK, 3000);
        e1.addStatBonus("Attack", 110);
        e1.addStatBonus("CritChance", 25);
        dm.addEquipment(e1);

        Equipment e2 = new Equipment("EQ002", "Guardian Armor", EquipmentType.DEFENSE, 2200);
        e2.addStatBonus("Defense", 250);
        e2.addStatBonus("HP", 800);
        dm.addEquipment(e2);

        Equipment e3 = new Equipment("EQ003", "Arcane Staff", EquipmentType.MAGIC, 2800);
        e3.addStatBonus("AbilityPower", 180);
        e3.addStatBonus("Cooldown", 10);
        dm.addEquipment(e3);

        Equipment e4 = new Equipment("EQ004", "Swift Boots", EquipmentType.MOVEMENT, 1000);
        e4.addStatBonus("MoveSpeed", 60);
        e4.addStatBonus("AttackSpeed", 25);
        dm.addEquipment(e4);

        Equipment e5 = new Equipment("EQ005", "Oracle Pendulum", EquipmentType.SUPPORT, 2100);
        e5.addStatBonus("HP", 500);
        e5.addStatBonus("Cooldown", 15);
        dm.addEquipment(e5);

        // --- Heroes ---
        Hero h1 = new Hero("H001", "Li Bai", HeroRole.ASSASSIN,
            new HeroStats(3200, 170, 90, 0, 0.85, 390));
        h1.addRecommendedEquipment(e1);
        h1.addRecommendedEquipment(e4);
        dm.addHero(h1);

        Hero h2 = new Hero("H002", "Diao Chan", HeroRole.MAGE,
            new HeroStats(2800, 50, 70, 200, 0.65, 360));
        h2.addRecommendedEquipment(e3);
        h2.addRecommendedEquipment(e5);
        dm.addHero(h2);

        Hero h3 = new Hero("H003", "Xiang Yu", HeroRole.TANK,
            new HeroStats(5000, 90, 220, 0, 0.55, 340));
        h3.addRecommendedEquipment(e2);
        h3.addRecommendedEquipment(e5);
        dm.addHero(h3);

        Hero h4 = new Hero("H004", "Hou Yi", HeroRole.MARKSMAN,
            new HeroStats(3000, 160, 60, 0, 0.95, 370));
        h4.addRecommendedEquipment(e1);
        h4.addRecommendedEquipment(e4);
        dm.addHero(h4);

        Hero h5 = new Hero("H005", "Cai Wenji", HeroRole.SUPPORT,
            new HeroStats(2900, 40, 80, 150, 0.60, 380));
        h5.addRecommendedEquipment(e5);
        h5.addRecommendedEquipment(e2);
        dm.addHero(h5);

        Hero h6 = new Hero("H006", "Guan Yu", HeroRole.WARRIOR,
            new HeroStats(4000, 140, 140, 0, 0.70, 420));
        h6.addRecommendedEquipment(e1);
        h6.addRecommendedEquipment(e2);
        dm.addHero(h6);

        // --- Players ---
        Player p1 = new Player("P001", "DragonSlayer", LocalDate.of(2025, 1, 15),
            PlayerRank.DIAMOND, HeroRole.ASSASSIN);
        p1.setWinCount(85); p1.setLoseCount(40);
        p1.addHero(h1);
        p1.addHero(h6);
        dm.addPlayer(p1);

        Player p2 = new Player("P002", "MoonGoddess", LocalDate.of(2025, 2, 20),
            PlayerRank.PLATINUM, HeroRole.MAGE);
        p2.setWinCount(60); p2.setLoseCount(35);
        p2.addHero(h2);
        p2.addHero(h5);
        dm.addPlayer(p2);

        Player p3 = new Player("P003", "IronWall", LocalDate.of(2025, 3, 10),
            PlayerRank.GOLD, HeroRole.TANK);
        p3.setWinCount(30); p3.setLoseCount(28);
        p3.addHero(h3);
        dm.addPlayer(p3);

        Player p4 = new Player("P004", "StarArrow", LocalDate.of(2025, 1, 8),
            PlayerRank.MASTER, HeroRole.MARKSMAN);
        p4.setWinCount(120); p4.setLoseCount(45);
        p4.addHero(h4);
        p4.addHero(h1);
        dm.addPlayer(p4);

        Player p5 = new Player("P005", "HealingDew", LocalDate.of(2025, 4, 5),
            PlayerRank.SILVER, HeroRole.SUPPORT);
        p5.setWinCount(15); p5.setLoseCount(22);
        p5.addHero(h5);
        dm.addPlayer(p5);

        Player p6 = new Player("P006", "ShadowStrike", LocalDate.of(2025, 2, 14),
            PlayerRank.DIAMOND, HeroRole.ASSASSIN);
        p6.setWinCount(72); p6.setLoseCount(33);
        p6.addHero(h1);
        dm.addPlayer(p6);

        Player p7 = new Player("P007", "WarHorse", LocalDate.of(2025, 3, 22),
            PlayerRank.GOLD, HeroRole.WARRIOR);
        p7.setWinCount(42); p7.setLoseCount(38);
        p7.addHero(h6);
        dm.addPlayer(p7);

        Player p8 = new Player("P008", "PhoenixFire", LocalDate.of(2025, 5, 1),
            PlayerRank.BRONZE, HeroRole.MAGE);
        p8.setWinCount(8); p8.setLoseCount(18);
        p8.addHero(h2);
        dm.addPlayer(p8);

        // --- Teams ---
        Team t1 = new Team("T001", "Dragon Warriors", LocalDate.of(2025, 1, 20));
        t1.setTotalWins(45); t1.setTotalLosses(12);
        t1.addPlayer(p1);
        t1.addPlayer(p4);
        t1.addPlayer(p6);
        dm.addTeam(t1);

        Team t2 = new Team("T002", "Mystic Legends", LocalDate.of(2025, 2, 28));
        t2.setTotalWins(28); t2.setTotalLosses(20);
        t2.addPlayer(p2);
        t2.addPlayer(p3);
        t2.addPlayer(p7);
        dm.addTeam(t2);

        Team t3 = new Team("T003", "Phoenix Rising", LocalDate.of(2025, 5, 10));
        t3.setTotalWins(5); t3.setTotalLosses(8);
        t3.addPlayer(p5);
        t3.addPlayer(p8);
        dm.addTeam(t3);

        // --- Match Records ---
        MatchRecord m1 = new MatchRecord("M001", LocalDate.of(2025, 6, 1),
            t1, t2, t1, 1420, p1);
        m1.addPerformance(p1, new MatchPlayerStats(12, 3, 8, 14500, 28000));
        m1.addPerformance(p4, new MatchPlayerStats(8, 2, 10, 13200, 22000));
        m1.addPerformance(p2, new MatchPlayerStats(5, 7, 6, 9800, 15000));
        dm.addMatch(m1);

        MatchRecord m2 = new MatchRecord("M002", LocalDate.of(2025, 6, 5),
            t1, t3, t1, 980, p4);
        m2.addPerformance(p4, new MatchPlayerStats(15, 1, 5, 16000, 35000));
        m2.addPerformance(p5, new MatchPlayerStats(2, 8, 12, 7200, 8000));
        dm.addMatch(m2);

        MatchRecord m3 = new MatchRecord("M003", LocalDate.of(2025, 6, 8),
            t2, t3, t2, 1350, p7);
        m3.addPerformance(p7, new MatchPlayerStats(10, 4, 7, 12800, 24000));
        m3.addPerformance(p3, new MatchPlayerStats(3, 5, 14, 8500, 11000));
        dm.addMatch(m3);

        MatchRecord m4 = new MatchRecord("M004", LocalDate.of(2025, 6, 12),
            t1, t2, null, 1800, null);  // draw
        m4.addPerformance(p1, new MatchPlayerStats(9, 9, 10, 14000, 26000));
        m4.addPerformance(p2, new MatchPlayerStats(10, 8, 8, 15000, 27000));
        dm.addMatch(m4);

        // --- Admins ---
        Admin a1 = new Admin("A001", "AdminMaster", LocalDate.of(2025, 1, 1),
            AdminLevel.SUPER_ADMIN);
        dm.addAdmin(a1);

        Admin a2 = new Admin("A002", "ModHelper", LocalDate.of(2025, 2, 1),
            AdminLevel.MODERATOR);
        a2.addPermission(AdminPermission.MANAGE_PLAYERS);
        a2.addPermission(AdminPermission.MANAGE_TEAMS);
        a2.addPermission(AdminPermission.VIEW_LOGS);
        dm.addAdmin(a2);
    }

    // ========================================================================
    //  Credential Printer
    // ========================================================================

    private static void printCredentials(GameDataManager dm) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║         LOGIN CREDENTIALS               ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  Admin accounts  (password: admin123)   ║");
        for (Admin a : dm.getAllAdmins()) {
            System.out.printf("║    ID: %-4s  Name: %-15s  [%s]%n",
                a.getId(), a.getName(), a.getAdminLevel().getDisplayName());
        }
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  Player accounts (password: player123)  ║");
        for (Player p : dm.getAllPlayers()) {
            System.out.printf("║    ID: %-4s  Name: %-15s  [%s]%n",
                p.getId(), p.getName(), p.getRank().getDisplayName());
        }
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println();
    }
}
