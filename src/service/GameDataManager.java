package service;

import model.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Central in-memory registry for all game entities.
 * Uses dual storage: HashMap for O(1) ID lookup, ArrayList for ordered iteration.
 * All mutations go through this class to maintain data integrity.
 */
public class GameDataManager {

    // --- Maps for O(1) ID lookup ---
    private final Map<String, Player> playersById = new HashMap<>();
    private final Map<String, Admin> adminsById = new HashMap<>();
    private final Map<String, Hero> heroesById = new HashMap<>();
    private final Map<String, Equipment> equipmentById = new HashMap<>();
    private final Map<String, Team> teamsById = new HashMap<>();
    private final Map<String, MatchRecord> matchesById = new HashMap<>();

    // --- Lists for ordered iteration ---
    private final List<Player> playersList = new ArrayList<>();
    private final List<Admin> adminsList = new ArrayList<>();
    private final List<Hero> heroesList = new ArrayList<>();
    private final List<Equipment> equipmentList = new ArrayList<>();
    private final List<Team> teamsList = new ArrayList<>();
    private final List<MatchRecord> matchesList = new ArrayList<>();

    private int nextIdCounter = 1;

    // ========================================================================
    //  ID Generation
    // ========================================================================

    /** Generates a unique ID with the given prefix (e.g., "P" → "P001"). */
    public String generateId(String prefix) {
        return prefix + String.format("%03d", nextIdCounter++);
    }

    /** Sets the ID counter (useful after loading existing data to avoid collisions). */
    public void setNextIdCounter(int counter) {
        this.nextIdCounter = Math.max(this.nextIdCounter, counter);
    }

    // ========================================================================
    //  Player CRUD
    // ========================================================================

    public void addPlayer(Player player) {
        if (player == null) return;
        playersById.put(player.getId(), player);
        if (!playersList.contains(player)) {
            playersList.add(player);
        }
    }

    public Player getPlayerById(String id) {
        return playersById.get(id);
    }

    public List<Player> getAllPlayers() {
        return Collections.unmodifiableList(playersList);
    }

    public boolean removePlayer(String id) {
        Player player = playersById.remove(id);
        if (player != null) {
            playersList.remove(player);
            // Remove from team if on one
            if (player.getTeam() != null) {
                player.getTeam().removePlayer(player);
            }
            return true;
        }
        return false;
    }

    public int getPlayerCount() { return playersList.size(); }

    // ========================================================================
    //  Admin CRUD
    // ========================================================================

    public void addAdmin(Admin admin) {
        if (admin == null) return;
        adminsById.put(admin.getId(), admin);
        if (!adminsList.contains(admin)) {
            adminsList.add(admin);
        }
    }

    public Admin getAdminById(String id) {
        return adminsById.get(id);
    }

    public List<Admin> getAllAdmins() {
        return Collections.unmodifiableList(adminsList);
    }

    public boolean removeAdmin(String id) {
        Admin admin = adminsById.remove(id);
        if (admin != null) {
            adminsList.remove(admin);
            return true;
        }
        return false;
    }

    // ========================================================================
    //  Hero CRUD
    // ========================================================================

    public void addHero(Hero hero) {
        if (hero == null) return;
        heroesById.put(hero.getId(), hero);
        if (!heroesList.contains(hero)) {
            heroesList.add(hero);
        }
    }

    public Hero getHeroById(String id) {
        return heroesById.get(id);
    }

    public List<Hero> getAllHeroes() {
        return Collections.unmodifiableList(heroesList);
    }

    public boolean removeHero(String id) {
        Hero hero = heroesById.remove(id);
        if (hero != null) {
            heroesList.remove(hero);
            return true;
        }
        return false;
    }

    public int getHeroCount() { return heroesList.size(); }

    // ========================================================================
    //  Equipment CRUD
    // ========================================================================

    public void addEquipment(Equipment equipment) {
        if (equipment == null) return;
        equipmentById.put(equipment.getId(), equipment);
        if (!equipmentList.contains(equipment)) {
            equipmentList.add(equipment);
        }
    }

    public Equipment getEquipmentById(String id) {
        return equipmentById.get(id);
    }

    public List<Equipment> getAllEquipment() {
        return Collections.unmodifiableList(equipmentList);
    }

    public boolean removeEquipment(String id) {
        Equipment equipment = equipmentById.remove(id);
        if (equipment != null) {
            equipmentList.remove(equipment);
            return true;
        }
        return false;
    }

    public int getEquipmentCount() { return equipmentList.size(); }

    // ========================================================================
    //  Team CRUD
    // ========================================================================

    public void addTeam(Team team) {
        if (team == null) return;
        teamsById.put(team.getId(), team);
        if (!teamsList.contains(team)) {
            teamsList.add(team);
        }
    }

    public Team getTeamById(String id) {
        return teamsById.get(id);
    }

    public List<Team> getAllTeams() {
        return Collections.unmodifiableList(teamsList);
    }

    public boolean removeTeam(String id) {
        Team team = teamsById.remove(id);
        if (team != null) {
            teamsList.remove(team);
            // Release all players as free agents
            for (Player p : new ArrayList<>(team.getPlayers())) {
                team.removePlayer(p);
            }
            return true;
        }
        return false;
    }

    public int getTeamCount() { return teamsList.size(); }

    // ========================================================================
    //  MatchRecord CRUD
    // ========================================================================

    public void addMatch(MatchRecord match) {
        if (match == null) return;
        matchesById.put(match.getId(), match);
        if (!matchesList.contains(match)) {
            matchesList.add(match);
        }
    }

    public MatchRecord getMatchById(String id) {
        return matchesById.get(id);
    }

    public List<MatchRecord> getAllMatches() {
        return Collections.unmodifiableList(matchesList);
    }

    public boolean removeMatch(String id) {
        MatchRecord match = matchesById.remove(id);
        if (match != null) {
            matchesList.remove(match);
            return true;
        }
        return false;
    }

    public int getMatchCount() { return matchesList.size(); }

    // ========================================================================
    //  Bulk Operations
    // ========================================================================

    /** Clears all stored data. */
    public void clearAll() {
        playersById.clear();
        playersList.clear();
        adminsById.clear();
        adminsList.clear();
        heroesById.clear();
        heroesList.clear();
        equipmentById.clear();
        equipmentList.clear();
        teamsById.clear();
        teamsList.clear();
        matchesById.clear();
        matchesList.clear();
    }

    /** Returns true if no data is loaded. */
    public boolean isEmpty() {
        return playersList.isEmpty()
            && adminsList.isEmpty()
            && heroesList.isEmpty()
            && equipmentList.isEmpty()
            && teamsList.isEmpty()
            && matchesList.isEmpty();
    }

    /**
     * Returns a summary of all data counts for debugging.
     */
    public String getDataSummary() {
        return String.format(
            "Data: %d players, %d admins, %d heroes, %d equipment, %d teams, %d matches",
            playersList.size(), adminsList.size(), heroesList.size(),
            equipmentList.size(), teamsList.size(), matchesList.size()
        );
    }
}
