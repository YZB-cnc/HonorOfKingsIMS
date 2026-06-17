package model;

/**
 * Contract for entities that support keyword-based search.
 * Implemented by Player, Hero, Equipment, and Team.
 */
public interface Searchable {
    /**
     * Tests whether this entity matches the given keyword.
     * Matching should check fields like name, role, type, and rank.
     *
     * @param keyword the search keyword (case-insensitive)
     * @return true if this entity matches
     */
    boolean matchesKeyword(String keyword);
}
