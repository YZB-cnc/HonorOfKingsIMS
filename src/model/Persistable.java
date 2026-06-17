package model;

/**
 * Contract for entities that can be serialized to and from a CSV row.
 * Implemented by all entity classes to support File I/O persistence (Extra Credit 10.4).
 */
public interface Persistable {
    /** Serialize this entity to a single CSV row string. */
    String toCsvRow();

    /** Populate this entity's fields from a CSV row string. */
    void fromCsvRow(String row);
}
