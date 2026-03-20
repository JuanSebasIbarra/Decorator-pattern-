package model.decorators;

import model.Tower;

/**
 * Decorador que añade la mejora de "Escudo" a una torre.
 * Esta mejora proporciona defensa pero no afecta los parámetros de combate.
 * Costo: 60 oro adicionales.
 */
public class ShieldDecorator extends TowerDecorator {

    public ShieldDecorator(Tower tower) {
        super(tower);
    }

    @Override
    public String getDescription() {
        return super.getDescription() + " + Escudo";
    }

    @Override
    public int getCost() {
        return super.getCost() + 60;
    }
}

