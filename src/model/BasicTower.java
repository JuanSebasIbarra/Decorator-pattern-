package model;

/**
 * Implementación concreta de la Torre base.
 * Esta es la torre más simple sin mejoras.
 */
public class BasicTower implements Tower {

    @Override
    public String getDescription() {
        return "Torre básica";
    }

    @Override
    public int getDamage() {
        return 10;
    }

    @Override
    public int getRange() {
        return 5;
    }

    @Override
    public int getAttackSpeed() {
        return 1;
    }

    @Override
    public int getCost() {
        return 100;
    }
}

