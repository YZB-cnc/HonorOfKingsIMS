package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a competitive team that aggregates players.
 * A player can belong to at most one team at a time (Aggregation relationship).
 */
public class Team implements Identifiable, Persistable, Searchable {
    private String id;
    private String name;
    private String coach;
    private String region;
    private LocalDate creationDate;
    private List<Player> players;
    private int totalWins;
    private int totalLosses;

    // --- Constructors ---

    public Team(String id, String name, String coach, String region, LocalDate creationDate) {
        this.id = id;
        this.name = name;
        this.coach = (coach != null) ? coach : "";
        this.region = (region != null) ? region : "";
        this.creationDate = creationDate;
        this.players = new ArrayList<>();
        this.totalWins = 0;
        this.totalLosses = 0;
    }

    /** Backward-compatible constructor for minimal creation. */
    public Team(String id, String name, LocalDate creationDate) {
        this(id, name, "", "", creationDate);
    }

    // --- Getters ---

    @Override
    public String getId() { return id; }

    @Override
    public String getName() { return name; }

    public String getCoach() { return coach; }

    public String getRegion() { return region; }

    public LocalDate getCreationDate() { return creationDate; }

    public List<Player> getPlayers() { return new ArrayList<>(players); }

    public int getTotalWins() { return totalWins; }

    public int getTotalLosses() { return totalLosses; }

    // --- Setters ---

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCoach(String coach) { this.coach = (coach != null) ? coach : ""; }
    public void setRegion(String region) { this.region = (region != null) ? region : ""; }
    public void setCreationDate(LocalDate creationDate) { this.creationDate = creationDate; }
    public void setTotalWins(int totalWins) { this.totalWins = totalWins; }
    public void setTotalLosses(int totalLosses) { this.totalLosses = totalLosses; }

    // --- Player management ---

    /**
     * Adds a player to this team. If the player is already on another team,
     * they are removed from that team first. Sets the player's team reference to this.
     */
    public void addPlayer(Player player) {
        if (player == null || players.contains(player)) return;

        // Remove from previous team if any
        if (player.getTeam() != null && player.getTeam() != this) {
            player.getTeam().removePlayer(player);
        }

        players.add(player);
        player.setTeam(this);
    }

    /**
     * Removes a player from this team and sets them as a free agent.
     */
    public void removePlayer(Player player) {
        if (player != null && players.remove(player)) {
            player.setTeam(null);
        }
    }

    public int getPlayerCount() {
        return players.size();
    }

    // --- Computed ---

    public int getTotalGames() { return totalWins + totalLosses; }

    public double getWinRate() {
        int total = getTotalGames();
        return total == 0 ? 0.0 : (double) totalWins / total * 100.0;
    }

    // --- Searchable ---

    @Override
    public boolean matchesKeyword(String keyword) {
        String kw = keyword.toLowerCase();
        if (name.toLowerCase().contains(kw) || id.toLowerCase().contains(kw)) {
            return true;
        }
        // Also search by player names in the team
        for (Player p : players) {
            if (p.getName().toLowerCase().contains(kw)) {
                return true;
            }
        }
        return false;
    }

    // --- Persistable ---

    @Override
    public String toCsvRow() {
        StringBuilder playerIds = new StringBuilder();
        for (int i = 0; i < players.size(); i++) {
            if (i > 0) playerIds.append("|");
            playerIds.append(players.get(i).getId());
        }

        return String.join(";",
            id, name, coach, region, creationDate.toString(),
            playerIds.toString(),
            String.valueOf(totalWins),
            String.valueOf(totalLosses)
        );
    }

    @Override
    public void fromCsvRow(String row) {
        String[] parts = row.split(";", -1);
        if (parts.length < 8) return;

        this.id = parts[0];
        this.name = parts[1];
        this.coach = parts[2];
        this.region = parts[3];
        this.creationDate = LocalDate.parse(parts[4]);
        // parts[5] = playerIds — object resolution deferred to FileStorageService
        this.totalWins = Integer.parseInt(parts[6]);
        this.totalLosses = Integer.parseInt(parts[7]);
    }

    @Override
    public String toString() {
        return String.format(
            "Team[id=%s, name=%s, created=%s, players=%d, W/L=%d/%d, winRate=%.1f%%]",
            id, name, creationDate, players.size(), totalWins, totalLosses, getWinRate()
        );
    }
}
