import model.*;
import service.*;
import ui.MainFrame;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Enumeration;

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

        // --- Intelligent hero seeding: upgrade old data files automatically ---
        seedMissingHeroes(dataManager, fileService);

        AuthenticationService authService = new AuthenticationService(dataManager);
        SearchService searchService = new SearchService(dataManager);

        // --- Print credentials to console ---
        printCredentials(dataManager);

        // --- Print JDK guidance ---
        printJdkGuidance();

        // --- Launch GUI on EDT ---
        SwingUtilities.invokeLater(() -> {
            // Step 1: Set Look & Feel FIRST (populates UIManager defaults with L&F fonts)
            // Metal L&F respects explicit JButton background/foreground colours
            // (Windows system L&F ignores setBackground on JButton, causing white-on-white)
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}

            // Step 2: Detect OS-level UI scale factor dynamically (no hardcoded sizes)
            // Primary: GraphicsConfiguration.getDefaultTransform().getScaleY() (Java 9+)
            //   reads the OS HiDPI setting directly  (1.0 = 100 %, 1.5 = 150 %, 2.0 = 200 %)
            // Fallback: Toolkit.getScreenResolution() / 96.0  (Java 8)
            //   approximates scale from logical DPI  (96 → 1.0, 144 → 1.5, 192 → 2.0)
            double scaleFactor = detectScaleFactor();
            System.out.println("[INFO] UI scale factor: "
                + String.format("%.2f", scaleFactor));

            // Step 3: Iterate over ALL UIManager defaults and scale every Font
            // proportionally.  Preserves each font's family and style; only size
            // changes.  Catches ~50+ keys: Label.font, Button.font, TextField.font,
            // Table.font, Menu.font, ToolTip.font, OptionPane.font, Panel.font, etc.
            Enumeration<Object> keys = UIManager.getDefaults().keys();
            int replaced = 0;
            while (keys.hasMoreElements()) {
                Object key = keys.nextElement();
                Object value = UIManager.get(key);
                if (value instanceof FontUIResource) {
                    FontUIResource orig = (FontUIResource) value;
                    UIManager.put(key, new FontUIResource(
                        orig.getName(), orig.getStyle(),
                        (int) Math.round(orig.getSize() * scaleFactor)));
                    replaced++;
                } else if (value instanceof Font) {
                    Font orig = (Font) value;
                    UIManager.put(key, new FontUIResource(
                        orig.getName(), orig.getStyle(),
                        (int) Math.round(orig.getSize() * scaleFactor)));
                    replaced++;
                }
            }
            System.out.println("[INFO] Scaled " + replaced
                + " font entries in UIManager defaults.");

            MainFrame frame = new MainFrame(authService, searchService,
                dataManager, fileService);
            frame.setVisible(true);
        });
    }

    // ========================================================================
    //  Demo Data (used when no CSV files exist)
    // ========================================================================

    private static void loadDemoData(GameDataManager dm) {
        // ====================================================================
        //  Equipment (10 items)
        // ====================================================================
        Equipment e1 = new Equipment("EQ001", "Infinity Blade", EquipmentType.ATTACK, 3000);
        e1.addStatBonus("Attack", 110); e1.addStatBonus("CritChance", 25);
        dm.addEquipment(e1);

        Equipment e2 = new Equipment("EQ002", "Guardian Armor", EquipmentType.DEFENSE, 2200);
        e2.addStatBonus("Defense", 250); e2.addStatBonus("HP", 800);
        dm.addEquipment(e2);

        Equipment e3 = new Equipment("EQ003", "Arcane Staff", EquipmentType.MAGIC, 2800);
        e3.addStatBonus("AbilityPower", 180); e3.addStatBonus("Cooldown", 10);
        dm.addEquipment(e3);

        Equipment e4 = new Equipment("EQ004", "Swift Boots", EquipmentType.MOVEMENT, 1000);
        e4.addStatBonus("MoveSpeed", 60); e4.addStatBonus("AttackSpeed", 25);
        dm.addEquipment(e4);

        Equipment e5 = new Equipment("EQ005", "Oracle Pendulum", EquipmentType.SUPPORT, 2100);
        e5.addStatBonus("HP", 500); e5.addStatBonus("Cooldown", 15);
        dm.addEquipment(e5);

        Equipment e6 = new Equipment("EQ006", "Shadow Dagger", EquipmentType.ATTACK, 2500);
        e6.addStatBonus("Attack", 80); e6.addStatBonus("CritChance", 20);
        e6.addStatBonus("AttackSpeed", 15);
        dm.addEquipment(e6);

        Equipment e7 = new Equipment("EQ007", "Frost Staff", EquipmentType.MAGIC, 2600);
        e7.addStatBonus("AbilityPower", 150); e7.addStatBonus("Slow", 30);
        e7.addStatBonus("HP", 300);
        dm.addEquipment(e7);

        Equipment e8 = new Equipment("EQ008", "Titan Plate", EquipmentType.DEFENSE, 2800);
        e8.addStatBonus("HP", 1200); e8.addStatBonus("Defense", 180);
        dm.addEquipment(e8);

        Equipment e9 = new Equipment("EQ009", "Wind Chaser", EquipmentType.MOVEMENT, 1200);
        e9.addStatBonus("MoveSpeed", 80); e9.addStatBonus("AttackSpeed", 30);
        dm.addEquipment(e9);

        Equipment e10 = new Equipment("EQ010", "Holy Grail", EquipmentType.SUPPORT, 2300);
        e10.addStatBonus("HP", 600); e10.addStatBonus("Heal", 25);
        e10.addStatBonus("Cooldown", 10);
        dm.addEquipment(e10);

        // ====================================================================
        //  Heroes — 45 real Honor of Kings heroes across all 6 roles
        //  Stats: HP / ATK / DEF / AP / ASPD / SPD
        // ====================================================================

        // --- TANKS (7) ---
        Hero h003 = mkHero(dm, "H003", "Xiang Yu", HeroRole.TANK,
            5000, 90, 220, 0, 0.55, 340, e2, e8);
        Hero h007 = mkHero(dm, "H007", "Lian Po", HeroRole.TANK,
            5200, 85, 240, 0, 0.50, 335, e2, e5);
        Hero h008 = mkHero(dm, "H008", "Bai Qi", HeroRole.TANK,
            4800, 95, 210, 0, 0.58, 345, e8, e5);
        Hero h009 = mkHero(dm, "H009", "Zhang Fei", HeroRole.TANK,
            5500, 80, 250, 0, 0.48, 330, e2, e8);
        Hero h010 = mkHero(dm, "H010", "Niu Mo", HeroRole.TANK,
            5100, 88, 230, 0, 0.52, 338, e5, e8);
        Hero h011 = mkHero(dm, "H011", "Liu Bang", HeroRole.TANK,
            4600, 92, 200, 0, 0.60, 350, e2, e10);
        Hero h012 = mkHero(dm, "H012", "Zhuang Zhou", HeroRole.TANK,
            4700, 78, 215, 40, 0.56, 342, e8, e10);

        // --- WARRIORS (8) ---
        Hero h006 = mkHero(dm, "H006", "Guan Yu", HeroRole.WARRIOR,
            4000, 140, 140, 0, 0.70, 420, e1, e2);
        Hero h013 = mkHero(dm, "H013", "Lu Bu", HeroRole.WARRIOR,
            4200, 150, 135, 0, 0.65, 380, e1, e8);
        Hero h014 = mkHero(dm, "H014", "Zhao Yun", HeroRole.WARRIOR,
            3800, 145, 130, 0, 0.72, 400, e1, e6);
        Hero h015 = mkHero(dm, "H015", "Dian Wei", HeroRole.WARRIOR,
            4400, 135, 145, 0, 0.62, 370, e2, e8);
        Hero h016 = mkHero(dm, "H016", "Kai", HeroRole.WARRIOR,
            4100, 155, 125, 0, 0.68, 385, e1, e6);
        Hero h017 = mkHero(dm, "H017", "Cao Cao", HeroRole.WARRIOR,
            3900, 142, 132, 0, 0.75, 395, e1, e4);
        Hero h018 = mkHero(dm, "H018", "Hua Mulan", HeroRole.WARRIOR,
            3700, 148, 120, 0, 0.78, 410, e6, e9);
        Hero h019 = mkHero(dm, "H019", "Li Xin", HeroRole.WARRIOR,
            4000, 138, 138, 0, 0.70, 390, e1, e2);

        // --- ASSASSINS (8) ---
        Hero h001 = mkHero(dm, "H001", "Li Bai", HeroRole.ASSASSIN,
            3200, 170, 90, 0, 0.85, 390, e1, e4);
        Hero h020 = mkHero(dm, "H020", "A Ke", HeroRole.ASSASSIN,
            3100, 175, 80, 0, 0.90, 400, e6, e9);
        Hero h021 = mkHero(dm, "H021", "Han Xin", HeroRole.ASSASSIN,
            3300, 165, 85, 0, 0.88, 420, e1, e4);
        Hero h022 = mkHero(dm, "H022", "Lan", HeroRole.ASSASSIN,
            3400, 160, 88, 0, 0.82, 410, e1, e6);
        Hero h023 = mkHero(dm, "H023", "Pei Qinhu", HeroRole.ASSASSIN,
            3250, 168, 82, 0, 0.86, 395, e6, e9);
        Hero h024 = mkHero(dm, "H024", "Yuan Ge", HeroRole.ASSASSIN,
            3150, 172, 78, 0, 0.92, 405, e1, e4);
        Hero h025 = mkHero(dm, "H025", "Sima Yi", HeroRole.ASSASSIN,
            3280, 158, 86, 50, 0.84, 388, e6, e3);
        Hero h026 = mkHero(dm, "H026", "Jing Ke", HeroRole.ASSASSIN,
            3050, 180, 75, 0, 0.95, 415, e1, e9);

        // --- MAGES (8) ---
        Hero h002 = mkHero(dm, "H002", "Diao Chan", HeroRole.MAGE,
            2800, 50, 70, 200, 0.65, 360, e3, e5);
        Hero h027 = mkHero(dm, "H027", "Wang Zhaojun", HeroRole.MAGE,
            2700, 45, 65, 210, 0.62, 355, e3, e7);
        Hero h028 = mkHero(dm, "H028", "Xiao Qiao", HeroRole.MAGE,
            2650, 48, 60, 215, 0.68, 365, e7, e3);
        Hero h029 = mkHero(dm, "H029", "Angela", HeroRole.MAGE,
            2600, 42, 58, 230, 0.60, 350, e3, e10);
        Hero h030 = mkHero(dm, "H030", "Mo Zi", HeroRole.MAGE,
            2900, 55, 75, 185, 0.58, 345, e3, e5);
        Hero h031 = mkHero(dm, "H031", "Zhang Liang", HeroRole.MAGE,
            2750, 46, 68, 205, 0.64, 358, e7, e10);
        Hero h032 = mkHero(dm, "H032", "Gan Jiang Mo Ye", HeroRole.MAGE,
            2680, 52, 62, 220, 0.66, 362, e3, e7);
        Hero h033 = mkHero(dm, "H033", "Zhou Yu", HeroRole.MAGE,
            2720, 49, 64, 208, 0.63, 356, e7, e3);

        // --- MARKSMEN (7) ---
        Hero h004 = mkHero(dm, "H004", "Hou Yi", HeroRole.MARKSMAN,
            3000, 160, 60, 0, 0.95, 370, e1, e4);
        Hero h034 = mkHero(dm, "H034", "Lu Ban", HeroRole.MARKSMAN,
            2900, 155, 55, 0, 1.05, 365, e1, e6);
        Hero h035 = mkHero(dm, "H035", "Marco Polo", HeroRole.MARKSMAN,
            3100, 150, 58, 0, 0.98, 380, e6, e9);
        Hero h036 = mkHero(dm, "H036", "Sun Shangxiang", HeroRole.MARKSMAN,
            2950, 158, 52, 0, 1.02, 375, e1, e9);
        Hero h037 = mkHero(dm, "H037", "Gongsun Li", HeroRole.MARKSMAN,
            2850, 162, 48, 0, 1.08, 385, e1, e4);
        Hero h038 = mkHero(dm, "H038", "Meng Ya", HeroRole.MARKSMAN,
            3050, 148, 62, 0, 0.92, 368, e6, e4);
        Hero h039 = mkHero(dm, "H039", "Yu Ji", HeroRole.MARKSMAN,
            2980, 153, 56, 0, 0.96, 372, e1, e6);

        // --- SUPPORTS (7) ---
        Hero h005 = mkHero(dm, "H005", "Cai Wenji", HeroRole.SUPPORT,
            2900, 40, 80, 150, 0.60, 380, e5, e2);
        Hero h040 = mkHero(dm, "H040", "Ming Shiyin", HeroRole.SUPPORT,
            2800, 38, 75, 160, 0.58, 375, e10, e5);
        Hero h041 = mkHero(dm, "H041", "Yao", HeroRole.SUPPORT,
            2700, 35, 70, 170, 0.62, 385, e5, e10);
        Hero h042 = mkHero(dm, "H042", "Gui Guzi", HeroRole.SUPPORT,
            2850, 42, 78, 145, 0.56, 370, e10, e2);
        Hero h043 = mkHero(dm, "H043", "Sun Bin", HeroRole.SUPPORT,
            2750, 36, 72, 165, 0.64, 390, e5, e9);
        Hero h044 = mkHero(dm, "H044", "Liu Shan", HeroRole.SUPPORT,
            2950, 44, 85, 130, 0.54, 360, e2, e5);
        Hero h045 = mkHero(dm, "H045", "Tai Yi Zhen Ren", HeroRole.SUPPORT,
            2820, 39, 76, 155, 0.59, 378, e10, e7);

        // --- Players ---
        Player p1 = new Player("P001", "DragonSlayer", "player123", LocalDate.of(2025, 1, 15),
            PlayerRank.DIAMOND, HeroRole.ASSASSIN);
        p1.setWinCount(85); p1.setLoseCount(40);
        p1.addHero(h001);
        p1.addHero(h006);
        dm.addPlayer(p1);

        Player p2 = new Player("P002", "MoonGoddess", "player123", LocalDate.of(2025, 2, 20),
            PlayerRank.PLATINUM, HeroRole.MAGE);
        p2.setWinCount(60); p2.setLoseCount(35);
        p2.addHero(h002);
        p2.addHero(h005);
        dm.addPlayer(p2);

        Player p3 = new Player("P003", "IronWall", "player123", LocalDate.of(2025, 3, 10),
            PlayerRank.GOLD, HeroRole.TANK);
        p3.setWinCount(30); p3.setLoseCount(28);
        p3.addHero(h003);
        dm.addPlayer(p3);

        Player p4 = new Player("P004", "StarArrow", "player123", LocalDate.of(2025, 1, 8),
            PlayerRank.MASTER, HeroRole.MARKSMAN);
        p4.setWinCount(120); p4.setLoseCount(45);
        p4.addHero(h004);
        p4.addHero(h001);
        dm.addPlayer(p4);

        Player p5 = new Player("P005", "HealingDew", "player123", LocalDate.of(2025, 4, 5),
            PlayerRank.SILVER, HeroRole.SUPPORT);
        p5.setWinCount(15); p5.setLoseCount(22);
        p5.addHero(h005);
        dm.addPlayer(p5);

        Player p6 = new Player("P006", "ShadowStrike", "player123", LocalDate.of(2025, 2, 14),
            PlayerRank.DIAMOND, HeroRole.ASSASSIN);
        p6.setWinCount(72); p6.setLoseCount(33);
        p6.addHero(h001);
        dm.addPlayer(p6);

        Player p7 = new Player("P007", "WarHorse", "player123", LocalDate.of(2025, 3, 22),
            PlayerRank.GOLD, HeroRole.WARRIOR);
        p7.setWinCount(42); p7.setLoseCount(38);
        p7.addHero(h006);
        dm.addPlayer(p7);

        Player p8 = new Player("P008", "PhoenixFire", "player123", LocalDate.of(2025, 5, 1),
            PlayerRank.BRONZE, HeroRole.MAGE);
        p8.setWinCount(8); p8.setLoseCount(18);
        p8.addHero(h002);
        dm.addPlayer(p8);

        // --- Teams ---
        Team t1 = new Team("T001", "AG Super Play", "Coach Li", "Asia", LocalDate.of(2025, 1, 20));
        t1.setTotalWins(45); t1.setTotalLosses(12);
        t1.addPlayer(p1);  // DragonSlayer (Diamond, Assassin)
        t1.addPlayer(p4);  // StarArrow (Master, Marksman)
        t1.addPlayer(p6);  // ShadowStrike (Diamond, Assassin)
        dm.addTeam(t1);

        Team t2 = new Team("T002", "eStarPro", "Coach Zhang", "Europe", LocalDate.of(2025, 2, 28));
        t2.setTotalWins(28); t2.setTotalLosses(20);
        t2.addPlayer(p2);  // MoonGoddess (Platinum, Mage)
        t2.addPlayer(p3);  // IronWall (Gold, Tank)
        t2.addPlayer(p7);  // WarHorse (Gold, Warrior)
        dm.addTeam(t2);

        Team t3 = new Team("T003", "Wolves", "Coach Wang", "Americas", LocalDate.of(2025, 5, 10));
        t3.setTotalWins(5); t3.setTotalLosses(8);
        t3.addPlayer(p5);  // HealingDew (Silver, Support)
        t3.addPlayer(p8);  // PhoenixFire (Bronze, Mage)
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
        Admin a1 = new Admin("A001", "AdminMaster", "admin123", LocalDate.of(2025, 1, 1),
            AdminLevel.SUPER_ADMIN);
        dm.addAdmin(a1);

        Admin a2 = new Admin("A002", "ModHelper", "admin123", LocalDate.of(2025, 2, 1),
            AdminLevel.MODERATOR);
        a2.addPermission(AdminPermission.MANAGE_PLAYERS);
        a2.addPermission(AdminPermission.MANAGE_TEAMS);
        a2.addPermission(AdminPermission.VIEW_LOGS);
        dm.addAdmin(a2);
    }

    // ========================================================================
    //  Credential Printer
    // ========================================================================

    // ========================================================================
    //  Dynamic Scale Factor Detection
    // ========================================================================

    /**
     * Detects the OS-level UI scale factor without any hardcoded sizes.
     * Java 9+: uses GraphicsConfiguration.getDefaultTransform().getScaleY()
     *   which reads the OS HiDPI setting directly (1.0 / 1.25 / 1.5 / 2.0).
     * Java 8: falls back to Toolkit.getScreenResolution() / 96.0.
     */
    private static double detectScaleFactor() {
        // Primary: Java 9+ HiDPI API via reflection (compiles safely on Java 8)
        try {
            GraphicsConfiguration gc = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getDefaultScreenDevice()
                .getDefaultConfiguration();
            Method getTransform = gc.getClass().getMethod("getDefaultTransform");
            Object transform = getTransform.invoke(gc);
            Method getScaleY = transform.getClass().getMethod("getScaleY");
            double scale = (Double) getScaleY.invoke(transform);
            System.out.println("[INFO] Scale source: GraphicsConfiguration.getDefaultTransform().getScaleY()");
            return scale;
        } catch (Exception e) {
            // Fallback: Java 8 — approximate via screen DPI
            int dpi = Toolkit.getDefaultToolkit().getScreenResolution();
            double scale = dpi / 96.0;
            System.out.println("[INFO] Scale source: Toolkit.getScreenResolution() = "
                + dpi + " DPI  (scale = " + String.format("%.2f", scale) + ")");
            return scale;
        }
    }

    // ========================================================================
    //  JDK Guidance Printer
    // ========================================================================

    private static void printJdkGuidance() {
        String javaHome = System.getProperty("java.home");
        String javaVersion = System.getProperty("java.version");
        System.out.println();
        System.out.println("=== JDK INFORMATION =====================");
        System.out.println("Current JDK: " + javaVersion + "  (" + javaHome + ")");
        System.out.println();
        if (javaVersion.startsWith("1.8")) {
            System.out.println("WARNING: Java 8 detected.  Font scaling uses the");
            System.out.println("fallback DPI method which is less accurate on HiDPI.");
            System.out.println();
        }
        System.out.println("To compile & run with a higher JDK (recommended):");
        System.out.println();
        System.out.println("  # PowerShell — find JDK 17+ installations:");
        System.out.println("  Get-ChildItem -Path \"C:\\Program Files\\Java\" -Directory");
        System.out.println("  Get-ChildItem -Path \"C:\\Program Files\\Eclipse Adoptium\" -Directory");
        System.out.println();
        System.out.println("  # Or search the whole system (slower):");
        System.out.println("  Get-Command javac -All | Select-Object Source");
        System.out.println();
        System.out.println("  # Once you know the path, e.g. C:\\Program Files\\Java\\jdk-17.0.9:");
        System.out.println("  $JDK = \"C:\\Program Files\\Java\\jdk-17.0.9\"");
        System.out.println("  & \"$JDK\\bin\\javac\" -encoding UTF-8 -d bin -sourcepath src src/Main.java");
        System.out.println("  & \"$JDK\\bin\\java\" -cp bin Main");
        System.out.println();
        System.out.println("  # Or set JAVA_HOME for the session:");
        System.out.println("  $env:JAVA_HOME = \"C:\\Program Files\\Java\\jdk-17.0.9\"");
        System.out.println("  & \"$env:JAVA_HOME\\bin\\javac\" -encoding UTF-8 -d bin -sourcepath src src/Main.java");
        System.out.println("  & \"$env:JAVA_HOME\\bin\\java\" -cp bin Main");
        System.out.println("=========================================");
        System.out.println();
    }

    // ========================================================================
    //  Intelligent Hero Seeding
    // ========================================================================

    /**
     * After loading data from CSV (or demo), checks the hero count.
     * If fewer than 40 heroes are present, automatically injects the full
     * 45-hero Honor of Kings roster and overwrites the CSV files.
     *
     * This provides transparent data migration — users upgrading from an
     * older version with only 6 heroes get the full roster automatically.
     */
    private static void seedMissingHeroes(GameDataManager dm, FileStorageService fs) {
        int count = dm.getHeroCount();
        if (count >= 40) {
            System.out.println("[INFO] Hero count: " + count + " — no seeding needed.");
            return;
        }

        System.out.println("[INFO] Hero count: " + count + " (< 40). Seeding missing heroes...");

        // Ensure base equipment exists (heroes reference these)
        ensureEquipment(dm, "EQ001", "Infinity Blade", EquipmentType.ATTACK, 3000,
            new String[]{"Attack", "CritChance"}, new int[]{110, 25});
        ensureEquipment(dm, "EQ002", "Guardian Armor", EquipmentType.DEFENSE, 2200,
            new String[]{"Defense", "HP"}, new int[]{250, 800});
        ensureEquipment(dm, "EQ003", "Arcane Staff", EquipmentType.MAGIC, 2800,
            new String[]{"AbilityPower", "Cooldown"}, new int[]{180, 10});
        ensureEquipment(dm, "EQ004", "Swift Boots", EquipmentType.MOVEMENT, 1000,
            new String[]{"MoveSpeed", "AttackSpeed"}, new int[]{60, 25});
        ensureEquipment(dm, "EQ005", "Oracle Pendulum", EquipmentType.SUPPORT, 2100,
            new String[]{"HP", "Cooldown"}, new int[]{500, 15});
        ensureEquipment(dm, "EQ006", "Shadow Dagger", EquipmentType.ATTACK, 2500,
            new String[]{"Attack", "CritChance", "AttackSpeed"}, new int[]{80, 20, 15});
        ensureEquipment(dm, "EQ007", "Frost Staff", EquipmentType.MAGIC, 2600,
            new String[]{"AbilityPower", "Slow", "HP"}, new int[]{150, 30, 300});
        ensureEquipment(dm, "EQ008", "Titan Plate", EquipmentType.DEFENSE, 2800,
            new String[]{"HP", "Defense"}, new int[]{1200, 180});
        ensureEquipment(dm, "EQ009", "Wind Chaser", EquipmentType.MOVEMENT, 1200,
            new String[]{"MoveSpeed", "AttackSpeed"}, new int[]{80, 30});
        ensureEquipment(dm, "EQ010", "Holy Grail", EquipmentType.SUPPORT, 2300,
            new String[]{"HP", "Heal", "Cooldown"}, new int[]{600, 25, 10});

        Equipment e1 = dm.getEquipmentById("EQ001"), e2 = dm.getEquipmentById("EQ002"),
                  e3 = dm.getEquipmentById("EQ003"), e4 = dm.getEquipmentById("EQ004"),
                  e5 = dm.getEquipmentById("EQ005"), e6 = dm.getEquipmentById("EQ006"),
                  e7 = dm.getEquipmentById("EQ007"), e8 = dm.getEquipmentById("EQ008"),
                  e9 = dm.getEquipmentById("EQ009"), e10 = dm.getEquipmentById("EQ010");

        int added = 0;

        // Tanks (7)
        added += seedHero(dm, "H003", "Xiang Yu", HeroRole.TANK, 5000, 90, 220, 0, 0.55, 340, e2, e8);
        added += seedHero(dm, "H007", "Lian Po", HeroRole.TANK, 5200, 85, 240, 0, 0.50, 335, e2, e5);
        added += seedHero(dm, "H008", "Bai Qi", HeroRole.TANK, 4800, 95, 210, 0, 0.58, 345, e8, e5);
        added += seedHero(dm, "H009", "Zhang Fei", HeroRole.TANK, 5500, 80, 250, 0, 0.48, 330, e2, e8);
        added += seedHero(dm, "H010", "Niu Mo", HeroRole.TANK, 5100, 88, 230, 0, 0.52, 338, e5, e8);
        added += seedHero(dm, "H011", "Liu Bang", HeroRole.TANK, 4600, 92, 200, 0, 0.60, 350, e2, e10);
        added += seedHero(dm, "H012", "Zhuang Zhou", HeroRole.TANK, 4700, 78, 215, 40, 0.56, 342, e8, e10);

        // Warriors (8)
        added += seedHero(dm, "H006", "Guan Yu", HeroRole.WARRIOR, 4000, 140, 140, 0, 0.70, 420, e1, e2);
        added += seedHero(dm, "H013", "Lu Bu", HeroRole.WARRIOR, 4200, 150, 135, 0, 0.65, 380, e1, e8);
        added += seedHero(dm, "H014", "Zhao Yun", HeroRole.WARRIOR, 3800, 145, 130, 0, 0.72, 400, e1, e6);
        added += seedHero(dm, "H015", "Dian Wei", HeroRole.WARRIOR, 4400, 135, 145, 0, 0.62, 370, e2, e8);
        added += seedHero(dm, "H016", "Kai", HeroRole.WARRIOR, 4100, 155, 125, 0, 0.68, 385, e1, e6);
        added += seedHero(dm, "H017", "Cao Cao", HeroRole.WARRIOR, 3900, 142, 132, 0, 0.75, 395, e1, e4);
        added += seedHero(dm, "H018", "Hua Mulan", HeroRole.WARRIOR, 3700, 148, 120, 0, 0.78, 410, e6, e9);
        added += seedHero(dm, "H019", "Li Xin", HeroRole.WARRIOR, 4000, 138, 138, 0, 0.70, 390, e1, e2);

        // Assassins (8)
        added += seedHero(dm, "H001", "Li Bai", HeroRole.ASSASSIN, 3200, 170, 90, 0, 0.85, 390, e1, e4);
        added += seedHero(dm, "H020", "A Ke", HeroRole.ASSASSIN, 3100, 175, 80, 0, 0.90, 400, e6, e9);
        added += seedHero(dm, "H021", "Han Xin", HeroRole.ASSASSIN, 3300, 165, 85, 0, 0.88, 420, e1, e4);
        added += seedHero(dm, "H022", "Lan", HeroRole.ASSASSIN, 3400, 160, 88, 0, 0.82, 410, e1, e6);
        added += seedHero(dm, "H023", "Pei Qinhu", HeroRole.ASSASSIN, 3250, 168, 82, 0, 0.86, 395, e6, e9);
        added += seedHero(dm, "H024", "Yuan Ge", HeroRole.ASSASSIN, 3150, 172, 78, 0, 0.92, 405, e1, e4);
        added += seedHero(dm, "H025", "Sima Yi", HeroRole.ASSASSIN, 3280, 158, 86, 50, 0.84, 388, e6, e3);
        added += seedHero(dm, "H026", "Jing Ke", HeroRole.ASSASSIN, 3050, 180, 75, 0, 0.95, 415, e1, e9);

        // Mages (8)
        added += seedHero(dm, "H002", "Diao Chan", HeroRole.MAGE, 2800, 50, 70, 200, 0.65, 360, e3, e5);
        added += seedHero(dm, "H027", "Wang Zhaojun", HeroRole.MAGE, 2700, 45, 65, 210, 0.62, 355, e3, e7);
        added += seedHero(dm, "H028", "Xiao Qiao", HeroRole.MAGE, 2650, 48, 60, 215, 0.68, 365, e7, e3);
        added += seedHero(dm, "H029", "Angela", HeroRole.MAGE, 2600, 42, 58, 230, 0.60, 350, e3, e10);
        added += seedHero(dm, "H030", "Mo Zi", HeroRole.MAGE, 2900, 55, 75, 185, 0.58, 345, e3, e5);
        added += seedHero(dm, "H031", "Zhang Liang", HeroRole.MAGE, 2750, 46, 68, 205, 0.64, 358, e7, e10);
        added += seedHero(dm, "H032", "Gan Jiang Mo Ye", HeroRole.MAGE, 2680, 52, 62, 220, 0.66, 362, e3, e7);
        added += seedHero(dm, "H033", "Zhou Yu", HeroRole.MAGE, 2720, 49, 64, 208, 0.63, 356, e7, e3);

        // Marksmen (7)
        added += seedHero(dm, "H004", "Hou Yi", HeroRole.MARKSMAN, 3000, 160, 60, 0, 0.95, 370, e1, e4);
        added += seedHero(dm, "H034", "Lu Ban", HeroRole.MARKSMAN, 2900, 155, 55, 0, 1.05, 365, e1, e6);
        added += seedHero(dm, "H035", "Marco Polo", HeroRole.MARKSMAN, 3100, 150, 58, 0, 0.98, 380, e6, e9);
        added += seedHero(dm, "H036", "Sun Shangxiang", HeroRole.MARKSMAN, 2950, 158, 52, 0, 1.02, 375, e1, e9);
        added += seedHero(dm, "H037", "Gongsun Li", HeroRole.MARKSMAN, 2850, 162, 48, 0, 1.08, 385, e1, e4);
        added += seedHero(dm, "H038", "Meng Ya", HeroRole.MARKSMAN, 3050, 148, 62, 0, 0.92, 368, e6, e4);
        added += seedHero(dm, "H039", "Yu Ji", HeroRole.MARKSMAN, 2980, 153, 56, 0, 0.96, 372, e1, e6);

        // Supports (7)
        added += seedHero(dm, "H005", "Cai Wenji", HeroRole.SUPPORT, 2900, 40, 80, 150, 0.60, 380, e5, e2);
        added += seedHero(dm, "H040", "Ming Shiyin", HeroRole.SUPPORT, 2800, 38, 75, 160, 0.58, 375, e10, e5);
        added += seedHero(dm, "H041", "Yao", HeroRole.SUPPORT, 2700, 35, 70, 170, 0.62, 385, e5, e10);
        added += seedHero(dm, "H042", "Gui Guzi", HeroRole.SUPPORT, 2850, 42, 78, 145, 0.56, 370, e10, e2);
        added += seedHero(dm, "H043", "Sun Bin", HeroRole.SUPPORT, 2750, 36, 72, 165, 0.64, 390, e5, e9);
        added += seedHero(dm, "H044", "Liu Shan", HeroRole.SUPPORT, 2950, 44, 85, 130, 0.54, 360, e2, e5);
        added += seedHero(dm, "H045", "Tai Yi Zhen Ren", HeroRole.SUPPORT, 2820, 39, 76, 155, 0.59, 378, e10, e7);

        System.out.println("[INFO] Seeded " + added + " new heroes. Total: " + dm.getHeroCount());

        // Persist the upgrade immediately
        try {
            fs.saveAll(dm);
            System.out.println("[INFO] Upgraded hero data saved to disk.");
        } catch (IOException e) {
            System.err.println("[WARN] Could not save upgraded hero data: " + e.getMessage());
        }
    }

    /** Adds a single hero if it doesn't already exist. Returns 1 if added, 0 if skipped. */
    private static int seedHero(GameDataManager dm, String id, String name, HeroRole role,
            int hp, int atk, int def, int ap, double aspd, int spd,
            Equipment... equipment) {
        if (dm.getHeroById(id) != null) return 0;
        Hero h = new Hero(id, name, role, new HeroStats(hp, atk, def, ap, aspd, spd));
        for (Equipment e : equipment) h.addRecommendedEquipment(e);
        dm.addHero(h);
        return 1;
    }

    /** Adds an equipment item if it doesn't already exist. */
    private static void ensureEquipment(GameDataManager dm, String id, String name,
            EquipmentType type, int price, String[] statNames, int[] statValues) {
        if (dm.getEquipmentById(id) != null) return;
        Equipment eq = new Equipment(id, name, type, price);
        for (int i = 0; i < statNames.length; i++) eq.addStatBonus(statNames[i], statValues[i]);
        dm.addEquipment(eq);
    }

    // ========================================================================
    //  Hero Factory Helper  (used by loadDemoData)
    // ========================================================================

    private static Hero mkHero(GameDataManager dm, String id, String name, HeroRole role,
            int hp, int atk, int def, int ap, double aspd, int spd,
            Equipment... equipment) {
        Hero h = new Hero(id, name, role,
            new HeroStats(hp, atk, def, ap, aspd, spd));
        for (Equipment e : equipment) h.addRecommendedEquipment(e);
        dm.addHero(h);
        return h;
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
