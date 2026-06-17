package model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a system administrator with a permission set.
 * Permissions are checked by AuthenticationService for access control.
 */
public class Admin extends Person implements Persistable {
    private AdminLevel adminLevel;
    private Set<AdminPermission> permissions;

    // --- Constructors ---

    public Admin(String id, String name, String password, LocalDate registerDate, AdminLevel adminLevel) {
        super(id, name, password, registerDate);
        this.adminLevel = adminLevel;
        this.permissions = new HashSet<>();
        // Super admins get all permissions by default
        if (adminLevel == AdminLevel.SUPER_ADMIN) {
            for (AdminPermission perm : AdminPermission.values()) {
                this.permissions.add(perm);
            }
        }
    }

    // --- Getters ---

    public AdminLevel getAdminLevel() { return adminLevel; }
    public Set<AdminPermission> getPermissions() { return new HashSet<>(permissions); }

    // --- Setters ---

    public void setAdminLevel(AdminLevel adminLevel) { this.adminLevel = adminLevel; }

    // --- Permission helpers ---

    public boolean hasPermission(AdminPermission permission) {
        return permissions.contains(permission);
    }

    public void addPermission(AdminPermission permission) {
        if (permission != null) {
            permissions.add(permission);
        }
    }

    public void removePermission(AdminPermission permission) {
        permissions.remove(permission);
    }

    public boolean isSuperAdmin() {
        return adminLevel == AdminLevel.SUPER_ADMIN;
    }

    // --- Abstract method implementations ---

    @Override
    public String getRole() {
        return "Admin - " + adminLevel.getDisplayName();
    }

    @Override
    public String getDashboardInfo() {
        return String.format("%s | %s | Permissions: %d",
            getName(), adminLevel.getDisplayName(), permissions.size());
    }

    // --- Persistable ---

    @Override
    public String toCsvRow() {
        StringBuilder permIds = new StringBuilder();
        int i = 0;
        for (AdminPermission perm : permissions) {
            if (i > 0) permIds.append("|");
            permIds.append(perm.name());
            i++;
        }

        return String.join(";",
            getId(),
            getName(),
            getRegisterDate().toString(),
            getPassword(),
            adminLevel.name(),
            permIds.toString()
        );
    }

    @Override
    public void fromCsvRow(String row) {
        String[] parts = row.split(";", -1);
        if (parts.length < 6) return;

        setId(parts[0]);
        setName(parts[1]);
        setRegisterDate(LocalDate.parse(parts[2]));
        setPassword(parts[3]);
        this.adminLevel = AdminLevel.valueOf(parts[4]);

        this.permissions.clear();
        if (!parts[5].isEmpty()) {
            for (String permName : parts[5].split("\\|")) {
                try {
                    permissions.add(AdminPermission.valueOf(permName.trim()));
                } catch (IllegalArgumentException ignored) {
                    // Skip unknown permission names
                }
            }
        }
    }

    @Override
    public String toString() {
        return String.format(
            "Admin[id=%s, name=%s, level=%s, permissions=%s]",
            getId(), getName(), adminLevel.getDisplayName(), permissions
        );
    }
}
