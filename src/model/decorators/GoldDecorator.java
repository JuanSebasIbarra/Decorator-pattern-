package model.decorators;

import model.Tower;

/**
 * Decorador que añade la mejora de "Generación de oro" a una torre.
 * Esta mejora no afecta el combate pero genera ingresos pasivos.
 * Costo: 80 oro adicionales.
 */
public class GoldDecorator extends TowerDecorator {

    public GoldDecorator(Tower tower) {
        super(tower);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + Generación de oro";
    }

    @Override
    public int getCost() {
        return super.getCost() + 80;
    }
}

