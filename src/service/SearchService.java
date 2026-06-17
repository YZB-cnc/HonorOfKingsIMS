package service;

import model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides unified search across all Searchable entity types.
 * Delegates keyword matching to each entity's matchesKeyword() method.
 */
public class SearchService {

    private final GameDataManager dataManager;

    public SearchService(GameDataManager dataManager) {
        this.dataManager = dataManager;
    }

    // ========================================================================
    //  Player Search
    // ========================================================================

    /** Finds a player by exact ID match. Returns null if not found. */
    public Player findPlayerById(String id) {
        return dataManager.getPlayerById(id);
    }

    /**
     * Searches players by keyword. Checks name, rank, preferred role, and ID.
     * Returns an empty list if no matches.
     */
    public List<Player> searchPlayers(String keyword) {
        List<Player> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        for (Player player : dataManager.getAllPlayers()) {
            if (player.matchesKeyword(keyword)) {
                results.add(player);
            }
        }
        return results;
    }

    // ========================================================================
    //  Hero Search
    // ========================================================================

    /** Finds a hero by exact ID match. Returns null if not found. */
    public Hero findHeroById(String id) {
        return dataManager.getHeroById(id);
    }

    /**
     * Searches heroes by keyword. Checks name, role, and ID.
     */
    public List<Hero> searchHeroes(String keyword) {
        List<Hero> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        for (Hero hero : dataManager.getAllHeroes()) {
            if (hero.matchesKeyword(keyword)) {
                results.add(hero);
            }
        }
        return results;
    }

    /**
     * Returns detailed hero info including stats and recommended equipment.
     */
    public String getHeroDetails(String heroId) {
        Hero hero = dataManager.getHeroById(heroId);
        if (hero == null) {
            return "Hero not found: " + heroId;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== Hero Details ===\n");
        sb.append("ID: ").append(hero.getId()).append("\n");
        sb.append("Name: ").append(hero.getName()).append("\n");
        sb.append("Role: ").append(hero.getRole().getDisplayName()).append("\n");
        sb.append("Combat Power: ").append(hero.getCombatPower()).append("\n");
        sb.append("Base Stats: ").append(hero.getBaseStats()).append("\n");
        sb.append("Recommended Equipment (").append(hero.getRecommendedEquipment().size()).append("):\n");
        for (Equipment eq : hero.getRecommendedEquipment()) {
            sb.append("  - ").append(eq.getName())
              .append(" [").append(eq.getType().getDisplayName()).append("]")
              .append(" (").append(eq.getPrice()).append(" gold)\n");
        }
        return sb.toString();
    }

    // ========================================================================
    //  Equipment Search
    // ========================================================================

    /** Finds equipment by exact ID match. Returns null if not found. */
    public Equipment findEquipmentById(String id) {
        return dataManager.getEquipmentById(id);
    }

    /**
     * Searches equipment by keyword. Checks name, type, and ID.
     */
    public List<Equipment> searchEquipment(String keyword) {
        List<Equipment> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        for (Equipment eq : dataManager.getAllEquipment()) {
            if (eq.matchesKeyword(keyword)) {
                results.add(eq);
            }
        }
        return results;
    }

    // ========================================================================
    //  Team Search
    // ========================================================================

    /** Finds a team by exact ID match. Returns null if not found. */
    public Team findTeamById(String id) {
        return dataManager.getTeamById(id);
    }

    /**
     * Searches teams by keyword. Checks name, ID, and member player names.
     */
    public List<Team> searchTeams(String keyword) {
        List<Team> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        for (Team team : dataManager.getAllTeams()) {
            if (team.matchesKeyword(keyword)) {
                results.add(team);
            }
        }
        return results;
    }

    /**
     * Returns a formatted team overview including roster and stats.
     */
    public String getTeamOverview(String teamId) {
        Team team = dataManager.getTeamById(teamId);
        if (team == null) {
            return "Team not found: " + teamId;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== Team Overview ===\n");
        sb.append("ID: ").append(team.getId()).append("\n");
        sb.append("Name: ").append(team.getName()).append("\n");
        sb.append("Created: ").append(team.getCreationDate()).append("\n");
        sb.append("Record: ").append(team.getTotalWins()).append("W / ")
          .append(team.getTotalLosses()).append("L");
        int total = team.getTotalGames();
        if (total > 0) {
            sb.append(" (").append(String.format("%.1f%%", team.getWinRate())).append(")");
        }
        sb.append("\n");
        sb.append("Roster (").append(team.getPlayerCount()).append(" players):\n");
        for (Player p : team.getPlayers()) {
            sb.append("  - ").append(p.getName())
              .append(" [").append(p.getRank().getDisplayName()).append("]")
              .append(" - ").append(p.getPreferredRole().getDisplayName())
              .append(" - WinRate: ").append(String.format("%.1f%%", p.getWinRate()))
              .append("\n");
        }
        return sb.toString();
    }

    /**
     * Returns the list of players belonging to a team.
     */
    public List<Player> getTeamPlayers(String teamId) {
        Team team = dataManager.getTeamById(teamId);
        if (team == null) {
            return new ArrayList<>();
        }
        return team.getPlayers();
    }

    // ========================================================================
    //  Match Search
    // ========================================================================

    /** Finds a match by exact ID match. Returns null if not found. */
    public MatchRecord findMatchById(String id) {
        return dataManager.getMatchById(id);
    }

    /**
     * Returns all match records involving the given player.
     */
    public List<MatchRecord> getPlayerMatchHistory(String playerId) {
        List<MatchRecord> history = new ArrayList<>();
        Player player = dataManager.getPlayerById(playerId);
        if (player == null) {
            return history;
        }
        for (MatchRecord match : dataManager.getAllMatches()) {
            if (match.getPlayerPerformances().containsKey(player)) {
                history.add(match);
            }
        }
        return history;
    }

    /**
     * Returns all match records involving the given team.
     */
    public List<MatchRecord> getTeamMatchHistory(String teamId) {
        List<MatchRecord> history = new ArrayList<>();
        Team team = dataManager.getTeamById(teamId);
        if (team == null) {
            return history;
        }
        for (MatchRecord match : dataManager.getAllMatches()) {
            if (match.getTeamA() == team || match.getTeamB() == team) {
                history.add(match);
            }
        }
        return history;
    }

    /**
     * Returns the GameDataManager for direct access if needed.
     */
    public GameDataManager getDataManager() {
        return dataManager;
    }
}
