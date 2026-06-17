package model;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents an equipment item that provides stat bonuses to a hero.
 */
public class Equipment implements Identifiable, Persistable, Searchable {
    private String id;
    private String name;
    private EquipmentType type;
    private Map<String, Integer> statBonuses;  // stat name → bonus value
    private int price;

    // --- Constructors ---

    public Equipment(String id, String name, EquipmentType type, int price) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.price = price;
        this.statBonuses = new HashMap<>();
    }

    // --- Getters ---

    @Override
    public String getId() { return id; }

    @Override
    public String getName() { return name; }

    public EquipmentType getType() { return type; }

    public Map<String, Integer> getStatBonuses() { return new HashMap<>(statBonuses); }

    public int getPrice() { return price; }

    // --- Setters ---

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setType(EquipmentType type) { this.type = type; }
    public void setPrice(int price) { this.price = price; }

    // --- Stat bonus helpers ---

    public void addStatBonus(String statName, int bonus) {
        if (statName != null && !statName.trim().isEmpty()) {
            statBonuses.put(statName, bonus);
        }
    }

    public int getStatBonus(String statName) {
        return statBonuses.getOrDefault(statName, 0);
    }

    public void removeStatBonus(String statName) {
        statBonuses.remove(statName);
    }

    // --- Computed ---

    /**
     * Returns the total bonus value across all stats.
     */
    public int getTotalBonusValue() {
        return statBonuses.values().stream().mapToInt(Integer::intValue).sum();
    }

    // --- Searchable ---

    @Override
    public boolean matchesKeyword(String keyword) {
        String kw = keyword.toLowerCase();
        return name.toLowerCase().contains(kw)
            || type.getDisplayName().toLowerCase().contains(kw)
            || id.toLowerCase().contains(kw);
    }

    // --- Persistable ---

    @Override
    public String toCsvRow() {
        // Serialize stat bonuses: key1:val1|key2:val2
        StringBuilder statsStr = new StringBuilder();
        int i = 0;
        for (Map.Entry<String, Integer> entry : statBonuses.entrySet()) {
            if (i > 0) statsStr.append("|");
            statsStr.append(entry.getKey()).append(":").append(entry.getValue());
            i++;
        }

        return String.join(";",
            id, name, type.name(), statsStr.toString(), String.valueOf(price)
        );
    }

    @Override
    public void fromCsvRow(String row) {
        String[] parts = row.split(";", -1);
        if (parts.length < 5) return;

        this.id = parts[0];
        this.name = parts[1];
        this.type = EquipmentType.valueOf(parts[2]);

        this.statBonuses.clear();
        if (!parts[3].isEmpty()) {
            for (String pair : parts[3].split("\\|")) {
                String[] kv = pair.split(":");
                if (kv.length == 2) {
                    try {
                        statBonuses.put(kv[0], Integer.parseInt(kv[1]));
                    } catch (NumberFormatException ignored) {
                        // Skip malformed bonus values
                    }
                }
            }
        }
        this.price = Integer.parseInt(parts[4]);
    }

    @Override
    public String toString() {
        return String.format(
            "Equipment[id=%s, name=%s, type=%s, price=%d, bonuses=%s]",
            id, name, type.getDisplayName(), price, statBonuses
        );
    }
}
