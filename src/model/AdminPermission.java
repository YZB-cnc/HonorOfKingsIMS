package model;

public enum AdminPermission {
    MANAGE_PLAYERS("Manage Players"),
    MANAGE_HEROES("Manage Heroes"),
    MANAGE_EQUIPMENT("Manage Equipment"),
    MANAGE_TEAMS("Manage Teams"),
    MANAGE_MATCHES("Manage Matches"),
    VIEW_LOGS("View Logs");

    private final String displayName;

    AdminPermission(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
