package model;

/**
 * Immutable value object representing a hero's base combat stats.
 */
public class HeroStats {
    private final int hp;
    private final int attack;
    private final int defense;
    private final int abilityPower;
    private final double attackSpeed;
    private final int moveSpeed;

    public HeroStats(int hp, int attack, int defense, int abilityPower,
                     double attackSpeed, int moveSpeed) {
        this.hp = hp;
        this.attack = attack;
        this.defense = defense;
        this.abilityPower = abilityPower;
        this.attackSpeed = attackSpeed;
        this.moveSpeed = moveSpeed;
    }

    public int getHp() { return hp; }
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }
    public int getAbilityPower() { return abilityPower; }
    public double getAttackSpeed() { return attackSpeed; }
    public int getMoveSpeed() { return moveSpeed; }

    @Override
    public String toString() {
        return String.format(
            "HeroStats[HP=%d, ATK=%d, DEF=%d, AP=%d, ASPD=%.2f, SPD=%d]",
            hp, attack, defense, abilityPower, attackSpeed, moveSpeed
        );
    }
}
