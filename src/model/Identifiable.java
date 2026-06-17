package model;

/**
 * Contract for all entities that have a unique identifier and display name.
 * Implemented by Person, Hero, Equipment, Team, and MatchRecord.
 */
public interface Identifiable {
    String getId();
    String getName();
}
