package model;

/**
 * Immutable value object representing a player's performance in a single match.
 */
public class MatchPlayerStats {
    private final int kills;
    private final int deaths;
    private final int assists;
    private final int goldEarned;
    private final int damageDealt;

    public MatchPlayerStats(int kills, int deaths, int assists,
                            int goldEarned, int damageDealt) {
        this.kills = kills;
        this.deaths = deaths;
        this.assists = assists;
        this.goldEarned = goldEarned;
        this.damageDealt = damageDealt;
    }

    public int getKills() { return kills; }
    public int getDeaths() { return deaths; }
    public int getAssists() { return assists; }
    public int getGoldEarned() { return goldEarned; }
    public int getDamageDealt() { return damageDealt; }

    /**
     * Returns the Kill/Death/Assist ratio as a formatted string.
     */
    public String getKDARatio() {
        double kda = deaths == 0
            ? (kills + assists)
            : (double) (kills + assists) / deaths;
        return String.format("%d/%d/%d (%.2f)", kills, deaths, assists, kda);
    }

    @Override
    public String toString() {
        return String.format(
            "MatchPlayerStats[K=%d, D=%d, A=%d, Gold=%d, DMG=%d]",
            kills, deaths, assists, goldEarned, damageDealt
        );
    }
}
