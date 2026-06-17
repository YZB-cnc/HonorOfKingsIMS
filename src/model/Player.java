package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a game player with competitive stats, rank, team affiliation,
 * and a pool of heroes they are proficient with.
 */
public class Player extends Person implements Persistable, Searchable {
    private PlayerRank rank;
    private int winCount;
    private int loseCount;
    private HeroRole preferredRole;
    private Team team;                // nullable — free agent if null
    private List<Hero> heroPool;      // heroes the player is proficient with

    // --- Constructors ---

    public Player(String id, String name, String password, LocalDate registerDate,
                  PlayerRank rank, HeroRole preferredRole) {
        super(id, name, password, registerDate);
        this.rank = rank;
        this.preferredRole = preferredRole;
        this.winCount = 0;
        this.loseCount = 0;
        this.team = null;
        this.heroPool = new ArrayList<>();
    }

    // --- Getters ---

    public PlayerRank getRank() { return rank; }
    public int getWinCount() { return winCount; }
    public int getLoseCount() { return loseCount; }
    public HeroRole getPreferredRole() { return preferredRole; }
    public Team getTeam() { return team; }
    public List<Hero> getHeroPool() { return heroPool; }

    // --- Setters ---

    public void setRank(PlayerRank rank) { this.rank = rank; }
    public void setWinCount(int winCount) { this.winCount = winCount; }
    public void setLoseCount(int loseCount) { this.loseCount = loseCount; }
    public void setPreferredRole(HeroRole preferredRole) { this.preferredRole = preferredRole; }
    public void setTeam(Team team) { this.team = team; }
    public void setHeroPool(List<Hero> heroPool) { this.heroPool = heroPool; }

    // --- Computed ---

    public int getTotalGames() { return winCount + loseCount; }

    public double getWinRate() {
        int total = getTotalGames();
        return total == 0 ? 0.0 : (double) winCount / total * 100.0;
    }

    public boolean isFreeAgent() { return team == null; }

    // --- Hero pool helpers ---

    public void addHero(Hero hero) {
        if (hero != null && !heroPool.contains(hero)) {
            heroPool.add(hero);
        }
    }

    public void removeHero(Hero hero) {
        heroPool.remove(hero);
    }

    // --- Abstract method implementations ---

    @Override
    public String getRole() {
        return "Player - " + rank.getDisplayName();
    }

    @Override
    public String getDashboardInfo() {
        return String.format("%s | Rank: %s | W/L: %d/%d | WinRate: %.1f%% | Team: %s",
            getName(), rank.getDisplayName(), winCount, loseCount,
            getWinRate(), isFreeAgent() ? "Free Agent" : team.getName());
    }

    // --- Searchable ---

    @Override
    public boolean matchesKeyword(String keyword) {
        String kw = keyword.toLowerCase();
        return getName().toLowerCase().contains(kw)
            || rank.getDisplayName().toLowerCase().contains(kw)
            || preferredRole.getDisplayName().toLowerCase().contains(kw)
            || getId().toLowerCase().contains(kw);
    }

    // --- Persistable ---

    @Override
    public String toCsvRow() {
        // Build hero pool IDs separated by "|"
        StringBuilder heroIds = new StringBuilder();
        for (int i = 0; i < heroPool.size(); i++) {
            if (i > 0) heroIds.append("|");
            heroIds.append(heroPool.get(i).getId());
        }

        return String.join(";",
            getId(),
            getName(),
            getRegisterDate().toString(),
            getPassword(),
            rank.name(),
            String.valueOf(winCount),
            String.valueOf(loseCount),
            preferredRole.name(),
            team != null ? team.getId() : "",
            heroIds.toString()
        );
    }

    @Override
    public void fromCsvRow(String row) {
        String[] parts = row.split(";", -1);
        if (parts.length < 10) return;

        setId(parts[0]);
        setName(parts[1]);
        setRegisterDate(LocalDate.parse(parts[2]));
        setPassword(parts[3]);
        this.rank = PlayerRank.valueOf(parts[4]);
        this.winCount = Integer.parseInt(parts[5]);
        this.loseCount = Integer.parseInt(parts[6]);
        this.preferredRole = HeroRole.valueOf(parts[7]);
        // parts[8] = teamId — object resolution deferred to FileStorageService
        // parts[9] = heroPoolIds — object resolution deferred to FileStorageService
    }

    @Override
    public String toString() {
        return String.format(
            "Player[id=%s, name=%s, rank=%s, preferredRole=%s, W/L=%d/%d, winRate=%.1f%%, team=%s, heroPool=%d heroes]",
            getId(), getName(), rank.getDisplayName(), preferredRole.getDisplayName(),
            winCount, loseCount, getWinRate(),
            isFreeAgent() ? "Free Agent" : team.getName(),
            heroPool.size()
        );
    }
}
