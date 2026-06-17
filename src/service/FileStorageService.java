package service;

import model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Handles CSV file I/O for data persistence (Extra Credit 10.4).
 *
 * File format: one CSV file per entity type, ";" as field delimiter,
 * "|" as list-item delimiter, "," as sub-record delimiter.
 *
 * Loading uses a two-pass strategy:
 *   Pass 1 — parse CSV rows, create entity objects with scalar fields,
 *            store reference IDs in temporary maps, register in GameDataManager.
 *   Pass 2 — resolve all object references using the now-populated manager.
 *   MatchRecord objects are constructed last (they are immutable and need
 *   fully resolved Team/Player references).
 */
public class FileStorageService {

    private final String dataDir;

    private static final String PLAYERS_FILE = "players.csv";
    private static final String ADMINS_FILE = "admins.csv";
    private static final String HEROES_FILE = "heroes.csv";
    private static final String EQUIPMENT_FILE = "equipment.csv";
    private static final String TEAMS_FILE = "teams.csv";
    private static final String MATCHES_FILE = "matches.csv";

    // --- Temporary storage for reference resolution during loading ---
    // playerId -> teamId
    private final Map<String, String> pendingPlayerTeamIds = new HashMap<>();
    // playerId -> [heroId, ...]
    private final Map<String, List<String>> pendingPlayerHeroIds = new HashMap<>();
    // heroId -> [equipmentId, ...]
    private final Map<String, List<String>> pendingHeroEquipIds = new HashMap<>();
    // teamId -> [playerId, ...]
    private final Map<String, List<String>> pendingTeamPlayerIds = new HashMap<>();
    // Parsed match rows awaiting object resolution
    private final List<MatchRow> pendingMatches = new ArrayList<>();

    // ========================================================================
    //  Constructor
    // ========================================================================

    /**
     * @param dataDir path to the directory containing CSV data files
     */
    public FileStorageService(String dataDir) {
        this.dataDir = dataDir;
        ensureDataDirectory();
    }

    /** Uses the default "data/" directory. */
    public FileStorageService() {
        this("data");
    }

    // ========================================================================
    //  Save
    // ========================================================================

    /**
     * Saves all entities from the GameDataManager to CSV files.
     * Each entity type is written to its own file.
     *
     * @param manager the data manager containing all entities
     * @throws IOException if a file write fails
     */
    public void saveAll(GameDataManager manager) throws IOException {
        ensureDataDirectory();
        savePlayers(manager.getAllPlayers());
        saveAdmins(manager.getAllAdmins());
        saveHeroes(manager.getAllHeroes());
        saveEquipment(manager.getAllEquipment());
        saveTeams(manager.getAllTeams());
        saveMatches(manager.getAllMatches());
    }

    private void savePlayers(List<Player> players) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Player p : players) {
            lines.add(p.toCsvRow());
        }
        writeFile(PLAYERS_FILE, lines);
    }

    private void saveAdmins(List<Admin> admins) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Admin a : admins) {
            lines.add(a.toCsvRow());
        }
        writeFile(ADMINS_FILE, lines);
    }

    private void saveHeroes(List<Hero> heroes) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Hero h : heroes) {
            lines.add(h.toCsvRow());
        }
        writeFile(HEROES_FILE, lines);
    }

    private void saveEquipment(List<Equipment> equipment) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Equipment e : equipment) {
            lines.add(e.toCsvRow());
        }
        writeFile(EQUIPMENT_FILE, lines);
    }

    private void saveTeams(List<Team> teams) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Team t : teams) {
            lines.add(t.toCsvRow());
        }
        writeFile(TEAMS_FILE, lines);
    }

    private void saveMatches(List<MatchRecord> matches) throws IOException {
        List<String> lines = new ArrayList<>();
        for (MatchRecord m : matches) {
            lines.add(m.toCsvRow());
        }
        writeFile(MATCHES_FILE, lines);
    }

    // ========================================================================
    //  Load
    // ========================================================================

    /**
     * Loads all entities from CSV files into the given GameDataManager.
     * Existing data in the manager is cleared first.
     *
     * Handles missing files gracefully (no data loaded for that type).
     * Handles malformed rows by skipping them with a warning to stderr.
     *
     * @param manager the data manager to populate (will be cleared first)
     * @throws IOException if a critical file read error occurs
     */
    public void loadAll(GameDataManager manager) throws IOException {
        manager.clearAll();
        clearPendingData();
        ensureDataDirectory();

        // --- Pass 1: Parse CSV and create entities with scalar fields ---
        loadEquipmentPass1(manager);
        loadHeroesPass1(manager);
        loadAdminsPass1(manager);
        loadPlayersPass1(manager);
        loadTeamsPass1(manager);
        loadMatchesPass1();        // store raw data, can't construct yet

        // --- Pass 2: Resolve object references ---
        resolveHeroEquipment(manager);
        resolvePlayerHeroes(manager);
        resolveTeamPlayers(manager);
        resolveMatches(manager);

        // Update ID counter to avoid collisions with future additions
        updateIdCounter(manager);

        clearPendingData();
    }

    // ========================================================================
    //  Pass 1: Parse CSV and create entities
    // ========================================================================

    private void loadEquipmentPass1(GameDataManager manager) {
        List<String> lines = readFileSafe(EQUIPMENT_FILE);
        for (String line : lines) {
            try {
                Equipment eq = parseEquipment(line);
                manager.addEquipment(eq);
            } catch (Exception e) {
                System.err.println("[WARN] Skipping malformed equipment row: " + line);
            }
        }
    }

    private void loadHeroesPass1(GameDataManager manager) {
        List<String> lines = readFileSafe(HEROES_FILE);
        for (String line : lines) {
            try {
                String[] parts = line.split(";", -1);
                if (parts.length < 5) continue;

                String id = parts[0];
                String name = parts[1];
                HeroRole role = HeroRole.valueOf(parts[2]);
                HeroStats stats = parseHeroStats(parts[3]);
                Hero hero = new Hero(id, name, role, stats);

                // Store equipment IDs for pass 2
                List<String> equipIds = new ArrayList<>();
                if (!parts[4].isEmpty()) {
                    equipIds.addAll(Arrays.asList(parts[4].split("\\|")));
                }
                pendingHeroEquipIds.put(id, equipIds);

                manager.addHero(hero);
            } catch (Exception e) {
                System.err.println("[WARN] Skipping malformed hero row: " + line);
            }
        }
    }

    private void loadAdminsPass1(GameDataManager manager) {
        List<String> lines = readFileSafe(ADMINS_FILE);
        for (String line : lines) {
            try {
                String[] parts = line.split(";", -1);
                if (parts.length < 6) continue;

                String id = parts[0];
                String name = parts[1];
                LocalDate registerDate = LocalDate.parse(parts[2]);
                String password = parts[3];
                AdminLevel level = AdminLevel.valueOf(parts[4]);
                Admin admin = new Admin(id, name, password, registerDate, level);

                // Parse permissions
                if (!parts[5].isEmpty()) {
                    for (String permName : parts[5].split("\\|")) {
                        try {
                            admin.addPermission(AdminPermission.valueOf(permName.trim()));
                        } catch (IllegalArgumentException ignored) {}
                    }
                }

                manager.addAdmin(admin);
            } catch (Exception e) {
                System.err.println("[WARN] Skipping malformed admin row: " + line);
            }
        }
    }

    private void loadPlayersPass1(GameDataManager manager) {
        List<String> lines = readFileSafe(PLAYERS_FILE);
        for (String line : lines) {
            try {
                String[] parts = line.split(";", -1);
                if (parts.length < 10) continue;

                String id = parts[0];
                String name = parts[1];
                LocalDate registerDate = LocalDate.parse(parts[2]);
                String password = parts[3];
                PlayerRank rank = PlayerRank.valueOf(parts[4]);
                int winCount = Integer.parseInt(parts[5]);
                int loseCount = Integer.parseInt(parts[6]);
                HeroRole preferredRole = HeroRole.valueOf(parts[7]);

                Player player = new Player(id, name, password, registerDate, rank, preferredRole);
                player.setWinCount(winCount);
                player.setLoseCount(loseCount);

                // Store reference IDs for pass 2
                if (!parts[8].isEmpty()) {
                    pendingPlayerTeamIds.put(id, parts[8]);
                }
                List<String> heroIds = new ArrayList<>();
                if (!parts[9].isEmpty()) {
                    heroIds.addAll(Arrays.asList(parts[9].split("\\|")));
                }
                pendingPlayerHeroIds.put(id, heroIds);

                manager.addPlayer(player);
            } catch (Exception e) {
                System.err.println("[WARN] Skipping malformed player row: " + line);
            }
        }
    }

    private void loadTeamsPass1(GameDataManager manager) {
        List<String> lines = readFileSafe(TEAMS_FILE);
        for (String line : lines) {
            try {
                String[] parts = line.split(";", -1);
                if (parts.length < 8) continue;

                String id = parts[0];
                String name = parts[1];
                String coach = parts[2];
                String region = parts[3];
                LocalDate creationDate = LocalDate.parse(parts[4]);
                int totalWins = Integer.parseInt(parts[6]);
                int totalLosses = Integer.parseInt(parts[7]);

                Team team = new Team(id, name, coach, region, creationDate);
                team.setTotalWins(totalWins);
                team.setTotalLosses(totalLosses);

                // Store player IDs for pass 2
                List<String> playerIds = new ArrayList<>();
                if (!parts[5].isEmpty()) {
                    playerIds.addAll(Arrays.asList(parts[5].split("\\|")));
                }
                pendingTeamPlayerIds.put(id, playerIds);

                manager.addTeam(team);
            } catch (Exception e) {
                System.err.println("[WARN] Skipping malformed team row: " + line);
            }
        }
    }

    private void loadMatchesPass1() {
        List<String> lines = readFileSafe(MATCHES_FILE);
        for (String line : lines) {
            try {
                String[] parts = line.split(";", -1);
                if (parts.length < 8) continue;

                MatchRow row = new MatchRow();
                row.id = parts[0];
                row.date = LocalDate.parse(parts[1]);
                row.teamAId = parts[2];
                row.teamBId = parts[3];
                row.winnerId = parts[4].isEmpty() ? null : parts[4];
                row.duration = Integer.parseInt(parts[5]);
                row.mvpId = parts[6].isEmpty() ? null : parts[6];

                // Parse performances: playerId:k,d,a,gold,dmg|...
                if (!parts[7].isEmpty()) {
                    for (String perfEntry : parts[7].split("\\|")) {
                        String[] kv = perfEntry.split(":");
                        if (kv.length == 2) {
                            String[] statsParts = kv[1].split(",");
                            if (statsParts.length >= 5) {
                                PerfData pd = new PerfData();
                                pd.playerId = kv[0];
                                pd.stats = new MatchPlayerStats(
                                    Integer.parseInt(statsParts[0]),
                                    Integer.parseInt(statsParts[1]),
                                    Integer.parseInt(statsParts[2]),
                                    Integer.parseInt(statsParts[3]),
                                    Integer.parseInt(statsParts[4])
                                );
                                row.performances.add(pd);
                            }
                        }
                    }
                }
                pendingMatches.add(row);
            } catch (Exception e) {
                System.err.println("[WARN] Skipping malformed match row: " + line);
            }
        }
    }

    // ========================================================================
    //  Pass 2: Resolve object references
    // ========================================================================

    private void resolveHeroEquipment(GameDataManager manager) {
        for (Map.Entry<String, List<String>> entry : pendingHeroEquipIds.entrySet()) {
            Hero hero = manager.getHeroById(entry.getKey());
            if (hero == null) continue;
            for (String equipId : entry.getValue()) {
                Equipment eq = manager.getEquipmentById(equipId);
                if (eq != null) {
                    hero.addRecommendedEquipment(eq);
                }
            }
        }
    }

    private void resolvePlayerHeroes(GameDataManager manager) {
        for (Map.Entry<String, List<String>> entry : pendingPlayerHeroIds.entrySet()) {
            Player player = manager.getPlayerById(entry.getKey());
            if (player == null) continue;
            for (String heroId : entry.getValue()) {
                Hero hero = manager.getHeroById(heroId);
                if (hero != null) {
                    player.addHero(hero);
                }
            }
        }
    }

    private void resolveTeamPlayers(GameDataManager manager) {
        // Resolve team -> players (Team.addPlayer handles bidirectional update)
        for (Map.Entry<String, List<String>> entry : pendingTeamPlayerIds.entrySet()) {
            Team team = manager.getTeamById(entry.getKey());
            if (team == null) continue;
            for (String playerId : entry.getValue()) {
                Player player = manager.getPlayerById(playerId);
                if (player != null) {
                    team.addPlayer(player);
                }
            }
        }
        // Resolve player -> team for players whose team was set above
        // (Team.addPlayer already sets player.team, so this is redundant
        //  for those, but handles players whose teamId was stored but
        //  the team didn't have them in its playerIds list)
        for (Map.Entry<String, String> entry : pendingPlayerTeamIds.entrySet()) {
            Player player = manager.getPlayerById(entry.getKey());
            if (player == null || player.getTeam() != null) continue;
            Team team = manager.getTeamById(entry.getValue());
            if (team != null) {
                team.addPlayer(player);
            }
        }
    }

    private void resolveMatches(GameDataManager manager) {
        for (MatchRow row : pendingMatches) {
            try {
                Team teamA = manager.getTeamById(row.teamAId);
                Team teamB = manager.getTeamById(row.teamBId);
                Team winner = row.winnerId != null ? manager.getTeamById(row.winnerId) : null;
                Player mvp = row.mvpId != null ? manager.getPlayerById(row.mvpId) : null;

                if (teamA == null || teamB == null) {
                    System.err.println("[WARN] Skipping match " + row.id
                        + ": referenced team(s) not found");
                    continue;
                }

                MatchRecord match = new MatchRecord(row.id, row.date,
                    teamA, teamB, winner, row.duration, mvp);

                for (PerfData pd : row.performances) {
                    Player p = manager.getPlayerById(pd.playerId);
                    if (p != null) {
                        match.addPerformance(p, pd.stats);
                    }
                }

                manager.addMatch(match);
            } catch (Exception e) {
                System.err.println("[WARN] Skipping malformed match row id=" + row.id
                    + ": " + e.getMessage());
            }
        }
    }

    // ========================================================================
    //  CSV Parsing Helpers
    // ========================================================================

    private Equipment parseEquipment(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length < 5) {
            throw new IllegalArgumentException("Expected 5 fields, got " + parts.length);
        }
        Equipment eq = new Equipment(parts[0], parts[1],
            EquipmentType.valueOf(parts[2]), Integer.parseInt(parts[4]));

        if (!parts[3].isEmpty()) {
            for (String pair : parts[3].split("\\|")) {
                String[] kv = pair.split(":");
                if (kv.length == 2) {
                    eq.addStatBonus(kv[0], Integer.parseInt(kv[1]));
                }
            }
        }
        return eq;
    }

    private HeroStats parseHeroStats(String csv) {
        String[] s = csv.split(",");
        if (s.length < 6) {
            throw new IllegalArgumentException("Expected 6 stat fields");
        }
        return new HeroStats(
            Integer.parseInt(s[0]),
            Integer.parseInt(s[1]),
            Integer.parseInt(s[2]),
            Integer.parseInt(s[3]),
            Double.parseDouble(s[4]),
            Integer.parseInt(s[5])
        );
    }

    // ========================================================================
    //  File I/O Helpers
    // ========================================================================

    private void writeFile(String filename, List<String> lines) throws IOException {
        Path path = Paths.get(dataDir, filename);
        Files.write(path, lines, StandardCharsets.UTF_8,
            StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private List<String> readFileSafe(String filename) {
        Path path = Paths.get(dataDir, filename);
        if (!Files.exists(path)) {
            return Collections.emptyList();
        }
        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[WARN] Could not read " + path + ": " + e.getMessage());
            return Collections.emptyList();
        }
    }

    private void ensureDataDirectory() {
        try {
            Files.createDirectories(Paths.get(dataDir));
        } catch (IOException e) {
            System.err.println("[ERROR] Could not create data directory: " + dataDir);
        }
    }

    private void clearPendingData() {
        pendingPlayerTeamIds.clear();
        pendingPlayerHeroIds.clear();
        pendingHeroEquipIds.clear();
        pendingTeamPlayerIds.clear();
        pendingMatches.clear();
    }

    private void updateIdCounter(GameDataManager manager) {
        int maxId = 0;
        for (Player p : manager.getAllPlayers()) {
            maxId = Math.max(maxId, extractNumericSuffix(p.getId()));
        }
        for (Admin a : manager.getAllAdmins()) {
            maxId = Math.max(maxId, extractNumericSuffix(a.getId()));
        }
        for (Hero h : manager.getAllHeroes()) {
            maxId = Math.max(maxId, extractNumericSuffix(h.getId()));
        }
        for (Equipment e : manager.getAllEquipment()) {
            maxId = Math.max(maxId, extractNumericSuffix(e.getId()));
        }
        for (Team t : manager.getAllTeams()) {
            maxId = Math.max(maxId, extractNumericSuffix(t.getId()));
        }
        for (MatchRecord m : manager.getAllMatches()) {
            maxId = Math.max(maxId, extractNumericSuffix(m.getId()));
        }
        manager.setNextIdCounter(maxId + 1);
    }

    private int extractNumericSuffix(String id) {
        if (id == null) return 0;
        StringBuilder num = new StringBuilder();
        for (int i = id.length() - 1; i >= 0; i--) {
            char c = id.charAt(i);
            if (Character.isDigit(c)) {
                num.insert(0, c);
            } else {
                break;
            }
        }
        return num.length() > 0 ? Integer.parseInt(num.toString()) : 0;
    }

    /**
     * Checks whether all expected data files exist.
     */
    public boolean dataFilesExist() {
        // Require ALL data files to exist AND be non-empty;
        // partial corruption (e.g. empty teams.csv) triggers regeneration.
        String[] files = {PLAYERS_FILE, ADMINS_FILE, HEROES_FILE,
                          EQUIPMENT_FILE, TEAMS_FILE, MATCHES_FILE};
        for (String f : files) {
            Path p = Paths.get(dataDir, f);
            if (!Files.exists(p)) return false;
            try {
                if (Files.size(p) == 0) return false;
            } catch (IOException e) { return false; }
        }
        return true;
    }

    // ========================================================================
    //  Inner classes for match loading
    // ========================================================================

    private static class MatchRow {
        String id;
        LocalDate date;
        String teamAId;
        String teamBId;
        String winnerId;
        int duration;
        String mvpId;
        List<PerfData> performances = new ArrayList<>();
    }

    private static class PerfData {
        String playerId;
        MatchPlayerStats stats;
    }
}
