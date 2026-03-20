package model.decorators;

import model.Tower;

/**
 * Clase abstracta base para todos los decoradores de Torre.
 * Esta clase implementa el patrón Decorator, permitiendo añadir
 * funcionalidades de forma dinámica a una torre.
 */
public abstract class TowerDecorator implements Tower {

    protected Tower decoratedTower;

    public TowerDecorator(Tower tower) {
        this.decoratedTower = tower;
    }

    @Override
    public String getDescription() {
        return decoratedTower.getDescription();
    }

    @Override
    public int getDamage() {
        return decoratedTower.getDamage();
    }

    @Override
    public int getRange() {
        return decoratedTower.getRange();
    }

    @Override
    public int getAttackSpeed() {
        return decoratedTower.getAttackSpeed();
    }

    @Override
    public int getCost() {
        return decoratedTower.getCost();
    }
}

