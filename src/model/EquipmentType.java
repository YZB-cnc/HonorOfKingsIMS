package model;

public enum EquipmentType {
    ATTACK("Attack"),
    DEFENSE("Defense"),
    MAGIC("Magic"),
    MOVEMENT("Movement"),
    SUPPORT("Support");

    private final String displayName;

    EquipmentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
