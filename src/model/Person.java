package model;

import java.time.LocalDate;

/**
 * Abstract base class for all people in the system.
 * Implements Identifiable to provide a common identity contract.
 */
public abstract class Person implements Identifiable {
    private String id;
    private String name;
    private String password;
    private LocalDate registerDate;

    public Person(String id, String name, String password, LocalDate registerDate) {
        this.id = id;
        this.name = name;
        this.password = password;
        this.registerDate = registerDate;
    }

    // --- Getters ---
    @Override
    public String getId() { return id; }

    @Override
    public String getName() { return name; }

    public String getPassword() { return password; }

    public LocalDate getRegisterDate() { return registerDate; }

    // --- Setters ---
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPassword(String password) { this.password = password; }
    public void setRegisterDate(LocalDate registerDate) { this.registerDate = registerDate; }

    // --- Abstract methods ---
    /**
     * Returns the role of this person (e.g., "Player - Diamond", "Admin - Super").
     */
    public abstract String getRole();

    /**
     * Returns a summary string for dashboard display.
     */
    public abstract String getDashboardInfo();

    @Override
    public String toString() {
        return String.format("%s[id=%s, name=%s, registered=%s]",
            getClass().getSimpleName(), id, name, registerDate);
    }
}
