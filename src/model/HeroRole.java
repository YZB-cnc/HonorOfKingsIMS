package model;

public enum HeroRole {
    TANK("Tank"),
    WARRIOR("Warrior"),
    ASSASSIN("Assassin"),
    MAGE("Mage"),
    MARKSMAN("Marksman"),
    SUPPORT("Support");

    private final String displayName;

    HeroRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
