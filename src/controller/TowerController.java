package controller;

import model.Tower;
import model.BasicTower;
import model.decorators.*;

/**
 * Controlador que gestiona la creación y mejora de torres.
 * Proporciona métodos para construir torres dinámicamente y obtener información.
 */
public class TowerController {

    /**
     * Crea una torre base simple
     */
    public static Tower createBasicTower() {
        return new BasicTower();
    }

    /**
     * Añade una mejora específica a una torre
     */
    public static Tower addUpgrade(Tower tower, String upgradeType) {
        switch (upgradeType.toLowerCase()) {
            case "rapid":
            case "rapidfire":
                return new RapidFireDecorator(tower);
            case "freeze":
                return new FreezeDecorator(tower);
            case "shield":
                return new ShieldDecorator(tower);
            case "gold":
                return new GoldDecorator(tower);
            default:
                return tower;
        }
    }

    /**
     * Obtiene información detallada de una torre
     */
    public static String getTowerStats(Tower tower) {
        StringBuilder stats = new StringBuilder();
        stats.append("=== ESTADÍSTICAS DE LA TORRE ===\n");
        stats.append("Descripción: ").append(tower.getDescription()).append("\n");
        stats.append("Daño: ").append(tower.getDamage()).append("\n");
        stats.append("Rango: ").append(tower.getRange()).append("\n");
        stats.append("Velocidad de Ataque: ").append(tower.getAttackSpeed()).append("\n");
        stats.append("Costo Total: ").append(tower.getCost()).append(" oro\n");
        return stats.toString();
    }

    /**
     * Simula varios ataques de la torre
     */
    public static String simulateCombat(Tower tower, int attackCount) {
        StringBuilder combat = new StringBuilder();
        combat.append("=== SIMULACIÓN DE COMBATE ===\n");
        combat.append("Torre: ").append(tower.getDescription()).append("\n");
        combat.append("Realizando ").append(attackCount).append(" ataques...\n\n");

        int totalDamage = 0;
        for (int i = 1; i <= attackCount; i++) {
            totalDamage += tower.getDamage();
            combat.append("Ataque ").append(i).append(": +").append(tower.getDamage())
                    .append(" daño (Total: ").append(totalDamage).append(")\n");
        }

        combat.append("\nDaño total: ").append(totalDamage).append("\n");
        return combat.toString();
    }
}

