package model.decorators;

import model.Tower;

/**
 * Decorador que añade la mejora de "Disparo Rápido" a una torre.
 * Esta mejora aumenta la velocidad de ataque en 2 y el costo en 50.
 */
public class RapidFireDecorator extends TowerDecorator {

    public RapidFireDecorator(Tower tower) {
        super(tower);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + Disparo rápido";
    }

    @Override
    public int getAttackSpeed() {
        return super.getAttackSpeed() + 2;
    }

    @Override
    public int getCost() {
        return super.getCost() + 50;
    }
}

