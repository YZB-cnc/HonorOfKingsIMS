package model;

public enum AdminLevel {
    SUPER_ADMIN("Super Admin"),
    MODERATOR("Moderator");

    private final String displayName;

    AdminLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
