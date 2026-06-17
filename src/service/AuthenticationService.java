package service;

import model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles login/logout, registration, account management, and session state.
 * Passwords are stored as plaintext on Person objects (course project scope).
 */
public class AuthenticationService {

    private final GameDataManager dataManager;
    private Person currentUser;

    public AuthenticationService(GameDataManager dataManager) {
        this.dataManager = dataManager;
        this.currentUser = null;
    }

    // ========================================================================
    //  Login / Logout
    // ========================================================================

    /**
     * Attempts login by matching ID and password against stored accounts.
     */
    public boolean login(String id, String password) {
        if (id == null || id.trim().isEmpty()) return false;

        Player player = dataManager.getPlayerById(id.trim());
        if (player != null && player.getPassword().equals(password)) {
            currentUser = player;
            return true;
        }

        Admin admin = dataManager.getAdminById(id.trim());
        if (admin != null && admin.getPassword().equals(password)) {
            currentUser = admin;
            return true;
        }

        return false;
    }

    public void logout() { currentUser = null; }

    public Person getCurrentUser() { return currentUser; }

    public boolean isLoggedIn() { return currentUser != null; }

    // ========================================================================
    //  Role Checks
    // ========================================================================

    public boolean isAdmin() { return currentUser instanceof Admin; }

    public boolean isPlayer() { return currentUser instanceof Player; }

    public boolean isSuperAdmin() {
        return isAdmin() && ((Admin) currentUser).getAdminLevel() == AdminLevel.SUPER_ADMIN;
    }

    public String getCurrentRoleDisplay() {
        if (currentUser == null) return "Guest";
        return currentUser.getRole();
    }

    // ========================================================================
    //  Permission Enforcement
    // ========================================================================

    public boolean hasPermission(AdminPermission permission) {
        if (!isAdmin() || permission == null) return false;
        return ((Admin) currentUser).hasPermission(permission);
    }

    public String requirePermission(AdminPermission permission) {
        if (!isLoggedIn()) return "Error: You must be logged in.";
        if (!isAdmin()) return "Error: Only administrators can perform this action.";
        if (!hasPermission(permission))
            return "Error: You lack permission: " + permission.getDisplayName();
        return null;
    }

    // ========================================================================
    //  Registration
    // ========================================================================

    /**
     * Registers a new player account and adds it to the data manager.
     * @return null on success, or an error message string on failure.
     */
    public String registerPlayer(String id, String name, String password,
                                  PlayerRank rank, HeroRole preferredRole) {
        if (id == null || id.trim().isEmpty()) return "Error: ID cannot be empty.";
        if (name == null || name.trim().isEmpty()) return "Error: Name cannot be empty.";
        if (password == null || password.trim().isEmpty()) return "Error: Password cannot be empty.";

        String trimmedId = id.trim();
        if (dataManager.getPlayerById(trimmedId) != null) return "Error: Player ID already exists.";
        if (dataManager.getAdminById(trimmedId) != null) return "Error: ID conflicts with an admin account.";

        Player player = new Player(trimmedId, name.trim(), password, LocalDate.now(), rank, preferredRole);
        dataManager.addPlayer(player);
        System.out.println("[INFO] Registered new player: " + trimmedId + " (" + name.trim() + ")");
        return null;
    }

    /**
     * Registers a new admin account and adds it to the data manager.
     * @return null on success, or an error message string on failure.
     */
    public String registerAdmin(String id, String name, String password, AdminLevel level) {
        if (id == null || id.trim().isEmpty()) return "Error: ID cannot be empty.";
        if (name == null || name.trim().isEmpty()) return "Error: Name cannot be empty.";
        if (password == null || password.trim().isEmpty()) return "Error: Password cannot be empty.";

        String trimmedId = id.trim();
        if (dataManager.getAdminById(trimmedId) != null) return "Error: Admin ID already exists.";
        if (dataManager.getPlayerById(trimmedId) != null) return "Error: ID conflicts with a player account.";

        Admin admin = new Admin(trimmedId, name.trim(), password, LocalDate.now(), level);
        dataManager.addAdmin(admin);
        System.out.println("[INFO] Registered new admin: " + trimmedId + " (" + name.trim() + ")");
        return null;
    }

    // ========================================================================
    //  Account Self-Management
    // ========================================================================

    /**
     * Changes the current user's password after verifying the old password.
     * @return null on success, or an error message string on failure.
     */
    public String changePassword(String oldPassword, String newPassword) {
        if (currentUser == null) return "Error: Not logged in.";
        if (oldPassword == null || !currentUser.getPassword().equals(oldPassword))
            return "Error: Current password is incorrect.";
        if (newPassword == null || newPassword.trim().isEmpty())
            return "Error: New password cannot be empty.";

        currentUser.setPassword(newPassword.trim());
        System.out.println("[INFO] Password changed for: " + currentUser.getId());
        return null;
    }

    /**
     * Changes the current user's display name.
     * @return null on success, or an error message string on failure.
     */
    public String changeUsername(String newName) {
        if (currentUser == null) return "Error: Not logged in.";
        if (newName == null || newName.trim().isEmpty())
            return "Error: Name cannot be empty.";

        String oldName = currentUser.getName();
        currentUser.setName(newName.trim());
        System.out.println("[INFO] Username changed: " + oldName + " -> " + newName.trim());
        return null;
    }

    /**
     * Deletes the current user's own account and logs out.
     * @return null on success, or an error message string on failure.
     */
    public String deleteOwnAccount() {
        if (currentUser == null) return "Error: Not logged in.";

        String deletedId = currentUser.getId();
        if (currentUser instanceof Player) {
            dataManager.removePlayer(deletedId);
        } else {
            dataManager.removeAdmin(deletedId);
        }
        System.out.println("[INFO] Account deleted: " + deletedId);
        currentUser = null;
        return null;
    }

    // ========================================================================
    //  Super Admin: User Management
    // ========================================================================

    /**
     * Returns all registered users (Players + Admins) for admin management view.
     */
    public List<Person> getAllUsers() {
        List<Person> all = new ArrayList<>();
        all.addAll(dataManager.getAllPlayers());
        all.addAll(dataManager.getAllAdmins());
        return all;
    }

    /**
     * Super Admin deletes any user by ID. Cannot delete self.
     * @return null on success, or an error message string on failure.
     */
    public String adminDeleteUser(String targetId) {
        if (!isSuperAdmin()) return "Error: Only Super Admins can manage users.";
        if (targetId == null) return "Error: No user ID provided.";
        if (currentUser.getId().equals(targetId))
            return "Error: You cannot delete your own account.";

        Player p = dataManager.getPlayerById(targetId);
        if (p != null) {
            dataManager.removePlayer(targetId);
            System.out.println("[INFO] Super Admin deleted player: " + targetId);
            return null;
        }

        Admin a = dataManager.getAdminById(targetId);
        if (a != null) {
            dataManager.removeAdmin(targetId);
            System.out.println("[INFO] Super Admin deleted admin: " + targetId);
            return null;
        }

        return "Error: User not found: " + targetId;
    }

    /**
     * Super Admin resets a user's password.
     * @return null on success, or an error message string on failure.
     */
    public String adminResetPassword(String targetId, String newPassword) {
        if (!isSuperAdmin()) return "Error: Only Super Admins can manage users.";
        if (targetId == null) return "Error: No user ID provided.";
        if (newPassword == null || newPassword.trim().isEmpty())
            return "Error: New password cannot be empty.";

        Player p = dataManager.getPlayerById(targetId);
        if (p != null) {
            p.setPassword(newPassword.trim());
            System.out.println("[INFO] Super Admin reset password for player: " + targetId);
            return null;
        }

        Admin a = dataManager.getAdminById(targetId);
        if (a != null) {
            a.setPassword(newPassword.trim());
            System.out.println("[INFO] Super Admin reset password for admin: " + targetId);
            return null;
        }

        return "Error: User not found: " + targetId;
    }
}
