package model;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a completed match between two teams.
 * Immutable after construction — once a match is recorded, its core fields cannot change.
 * Player performance stats can be added incrementally after construction.
 */
public class MatchRecord implements Identifiable, Persistable {
    private final String id;
    private final LocalDate date;
    private final Team teamA;
    private final Team teamB;
    private final Team winner;
    private final int duration;               // in seconds
    private final Player mvp;
    private final Map<Player, MatchPlayerStats> playerPerformances;

    // --- Constructor ---

    public MatchRecord(String id, LocalDate date, Team teamA, Team teamB,
                       Team winner, int duration, Player mvp) {
        if (teamA == null || teamB == null) {
            throw new IllegalArgumentException("Both teams must be non-null.");
        }
        this.id = id;
        this.date = date;
        this.teamA = teamA;
        this.teamB = teamB;
        this.winner = winner;
        this.duration = duration;
        this.mvp = mvp;
        this.playerPerformances = new HashMap<>();
    }

    // --- Getters (no setters — immutable) ---

    @Override
    public String getId() { return id; }

    @Override
    public String getName() {
        return teamA.getName() + " vs " + teamB.getName() + " (" + date + ")";
    }

    public LocalDate getDate() { return date; }
    public Team getTeamA() { return teamA; }
    public Team getTeamB() { return teamB; }
    public Team getWinner() { return winner; }
    public int getDuration() { return duration; }
    public Player getMvp() { return mvp; }

    public Map<Player, MatchPlayerStats> getPlayerPerformances() {
        return new HashMap<>(playerPerformances);
    }

    // --- Performance management (only mutable aspect) ---

    public void addPerformance(Player player, MatchPlayerStats stats) {
        if (player != null && stats != null) {
            playerPerformances.put(player, stats);
        }
    }

    public MatchPlayerStats getPerformance(Player player) {
        return playerPerformances.get(player);
    }

    // --- Computed ---

    public Team getLoser() {
        if (winner == null) return null;
        return winner == teamA ? teamB : teamA;
    }

    public boolean isDraw() {
        return winner == null;
    }

    /**
     * Returns the total kills across all players in the match.
     */
    public int getTotalKills() {
        return playerPerformances.values().stream()
            .mapToInt(MatchPlayerStats::getKills)
            .sum();
    }

    // --- Persistable ---

    @Override
    public String toCsvRow() {
        // Serialize performances: playerId:k,d,a,gold,dmg|...
        StringBuilder perfStr = new StringBuilder();
        int i = 0;
        for (Map.Entry<Player, MatchPlayerStats> entry : playerPerformances.entrySet()) {
            if (i > 0) perfStr.append("|");
            MatchPlayerStats s = entry.getValue();
            perfStr.append(entry.getKey().getId()).append(":")
                .append(s.getKills()).append(",")
                .append(s.getDeaths()).append(",")
                .append(s.getAssists()).append(",")
                .append(s.getGoldEarned()).append(",")
                .append(s.getDamageDealt());
            i++;
        }

        return String.join(";",
            id,
            date.toString(),
            teamA.getId(),
            teamB.getId(),
            winner != null ? winner.getId() : "",
            String.valueOf(duration),
            mvp != null ? mvp.getId() : "",
            perfStr.toString()
        );
    }

    @Override
    public void fromCsvRow(String row) {
        // MatchRecord is immutable for core fields, so fromCsvRow only
        // partially populates for reconstruction via a factory or FileStorageService.
        // For now, this parses scalar data and performance data.
        String[] parts = row.split(";", -1);
        if (parts.length < 8) return;

        // Core fields cannot be set due to immutability (final).
        // This method is a placeholder — full reconstruction is done by FileStorageService.
        // Parsing logic for performances:
        if (!parts[7].isEmpty()) {
            for (String perfEntry : parts[7].split("\\|")) {
                String[] kv = perfEntry.split(":");
                if (kv.length == 2) {
                    String[] statsParts = kv[1].split(",");
                    if (statsParts.length >= 5) {
                        try {
                            MatchPlayerStats stats = new MatchPlayerStats(
                                Integer.parseInt(statsParts[0]),
                                Integer.parseInt(statsParts[1]),
                                Integer.parseInt(statsParts[2]),
                                Integer.parseInt(statsParts[3]),
                                Integer.parseInt(statsParts[4])
                            );
                            // Note: player object resolution deferred.
                            // The stats are parsed but player lookup requires GameDataManager.
                        } catch (NumberFormatException ignored) {
                            // Skip malformed stats
                        }
                    }
                }
            }
        }
    }

    @Override
    public String toString() {
        return String.format(
            "MatchRecord[id=%s, %s vs %s, winner=%s, mvp=%s, duration=%ds, performances=%d]",
            id,
            teamA.getName(),
            teamB.getName(),
            winner != null ? winner.getName() : "Draw",
            mvp != null ? mvp.getName() : "N/A",
            duration,
            playerPerformances.size()
        );
    }
}
