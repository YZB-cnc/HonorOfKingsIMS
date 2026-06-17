package model;

public enum PlayerRank {
    BRONZE("Bronze", 1),
    SILVER("Silver", 2),
    GOLD("Gold", 3),
    PLATINUM("Platinum", 4),
    DIAMOND("Diamond", 5),
    MASTER("Master", 6),
    GRANDMASTER("Grandmaster", 7);

    private final String displayName;
    private final int tier;

    PlayerRank(String displayName, int tier) {
        this.displayName = displayName;
        this.tier = tier;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getTier() {
        return tier;
    }
}
