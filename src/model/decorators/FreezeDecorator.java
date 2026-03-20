package model.decorators;

import model.Tower;

/**
 * Decorador que añade la mejora de "Congelación" a una torre.
 * Esta mejora reduce el rango en 1 pero añade un efecto de congelación.
 * Costo: 75 oro adicionales.
 */
public class FreezeDecorator extends TowerDecorator {

    public FreezeDecorator(Tower tower) {
        super(tower);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + Congelación";
    }

    @Override
    public int getRange() {
        // La congelación reduce ligeramente el rango
        return Math.max(1, super.getRange() - 1);
    }

    @Override
    public int getCost() {
        return super.getCost() + 75;
    }
}

