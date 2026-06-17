package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a playable hero character with base stats, a role,
 * and a list of recommended equipment.
 */
public class Hero implements Identifiable, Persistable, Searchable {
    private String id;
    private String name;
    private HeroRole role;
    private HeroStats baseStats;
    private List<Equipment> recommendedEquipment;

    // --- Constructors ---

    public Hero(String id, String name, HeroRole role, HeroStats baseStats) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.baseStats = baseStats;
        this.recommendedEquipment = new ArrayList<>();
    }

    // --- Getters ---

    @Override
    public String getId() { return id; }

    @Override
    public String getName() { return name; }

    public HeroRole getRole() { return role; }

    public HeroStats getBaseStats() { return baseStats; }

    public List<Equipment> getRecommendedEquipment() { return recommendedEquipment; }

    // --- Setters ---

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setRole(HeroRole role) { this.role = role; }
    public void setBaseStats(HeroStats baseStats) { this.baseStats = baseStats; }
    public void setRecommendedEquipment(List<Equipment> recommendedEquipment) {
        this.recommendedEquipment = recommendedEquipment;
    }

    // --- Equipment helpers ---

    public void addRecommendedEquipment(Equipment equipment) {
        if (equipment != null && !recommendedEquipment.contains(equipment)) {
            recommendedEquipment.add(equipment);
        }
    }

    public void removeRecommendedEquipment(Equipment equipment) {
        recommendedEquipment.remove(equipment);
    }

    // --- Computed ---

    /**
     * Returns a summary of the hero's combat power based on base stats.
     */
    public int getCombatPower() {
        HeroStats s = baseStats;
        return (int) (s.getHp() * 1.0
            + s.getAttack() * 2.5
            + s.getDefense() * 2.0
            + s.getAbilityPower() * 2.5
            + s.getAttackSpeed() * 100
            + s.getMoveSpeed() * 0.5);
    }

    // --- Searchable ---

    @Override
    public boolean matchesKeyword(String keyword) {
        String kw = keyword.toLowerCase();
        return name.toLowerCase().contains(kw)
            || role.getDisplayName().toLowerCase().contains(kw)
            || id.toLowerCase().contains(kw);
    }

    // --- Persistable ---

    @Override
    public String toCsvRow() {
        HeroStats s = baseStats;
        String statsCsv = String.format("%d,%d,%d,%d,%.2f,%d",
            s.getHp(), s.getAttack(), s.getDefense(),
            s.getAbilityPower(), s.getAttackSpeed(), s.getMoveSpeed());

        StringBuilder equipIds = new StringBuilder();
        for (int i = 0; i < recommendedEquipment.size(); i++) {
            if (i > 0) equipIds.append("|");
            equipIds.append(recommendedEquipment.get(i).getId());
        }

        return String.join(";",
            id, name, role.name(), statsCsv, equipIds.toString()
        );
    }

    @Override
    public void fromCsvRow(String row) {
        String[] parts = row.split(";", -1);
        if (parts.length < 5) return;

        this.id = parts[0];
        this.name = parts[1];
        this.role = HeroRole.valueOf(parts[2]);

        // Parse stats: hp,attack,defense,ap,aspeed,mspeed
        String[] statsParts = parts[3].split(",");
        if (statsParts.length >= 6) {
            this.baseStats = new HeroStats(
                Integer.parseInt(statsParts[0]),
                Integer.parseInt(statsParts[1]),
                Integer.parseInt(statsParts[2]),
                Integer.parseInt(statsParts[3]),
                Double.parseDouble(statsParts[4]),
                Integer.parseInt(statsParts[5])
            );
        }
        // parts[4] = equipmentIds — object resolution deferred to FileStorageService
    }

    @Override
    public String toString() {
        return String.format(
            "Hero[id=%s, name=%s, role=%s, combatPower=%d, equipment=%d items]",
            id, name, role.getDisplayName(), getCombatPower(), recommendedEquipment.size()
        );
    }
}
