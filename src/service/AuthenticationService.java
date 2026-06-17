package service;

import model.*;

/**
 * Handles login/logout and session management.
 * Uses a simple default-password system for this course project.
 * Admin permission checks are enforced here for access control.
 */
public class AuthenticationService {

    private static final String DEFAULT_PLAYER_PASSWORD = "player123";
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private final GameDataManager dataManager;
    private Person currentUser;

    public AuthenticationService(GameDataManager dataManager) {
        this.dataManager = dataManager;
        this.currentUser = null;
    }

    /**
     * Attempts to log in with the given ID and password.
     * Looks up the ID in both players and admins.
     *
     * @param id       the user ID
     * @param password the password (player123 for players, admin123 for admins)
     * @return true if login succeeded
     */
    public boolean login(String id, String password) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }

        // Try player login
        Player player = dataManager.getPlayerById(id.trim());
        if (player != null && DEFAULT_PLAYER_PASSWORD.equals(password)) {
            currentUser = player;
            return true;
        }

        // Try admin login
        Admin admin = dataManager.getAdminById(id.trim());
        if (admin != null && DEFAULT_ADMIN_PASSWORD.equals(password)) {
            currentUser = admin;
            return true;
        }

        return false;
    }

    /** Logs out the current user. */
    public void logout() {
        currentUser = null;
    }

    /** Returns the currently logged-in user, or null if not logged in. */
    public Person getCurrentUser() {
        return currentUser;
    }

    /** Returns true if someone is currently logged in. */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /** Returns true if the current user is an Admin. */
    public boolean isAdmin() {
        return currentUser instanceof Admin;
    }

    /** Returns true if the current user is a Player. */
    public boolean isPlayer() {
        return currentUser instanceof Player;
    }

    /**
     * Checks whether the current admin user has the given permission.
     * Returns false if not logged in, not an admin, or lacks the permission.
     */
    public boolean hasPermission(AdminPermission permission) {
        if (!isAdmin() || permission == null) {
            return false;
        }
        Admin admin = (Admin) currentUser;
        return admin.hasPermission(permission);
    }

    /**
     * Returns the current user's role display string, or "Guest" if not logged in.
     */
    public String getCurrentRoleDisplay() {
        if (currentUser == null) {
            return "Guest";
        }
        return currentUser.getRole();
    }

    /**
     * Verifies that the current user is an admin with the given permission.
     * Returns an error message if not authorized, or null if authorized.
     */
    public String requirePermission(AdminPermission permission) {
        if (!isLoggedIn()) {
            return "Error: You must be logged in to perform this action.";
        }
        if (!isAdmin()) {
            return "Error: Only administrators can perform this action.";
        }
        if (!hasPermission(permission)) {
            return "Error: You lack the required permission: " + permission.getDisplayName();
        }
        return null; // authorized
    }
}
