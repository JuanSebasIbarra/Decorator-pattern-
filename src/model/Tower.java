package model;

/**
 * Interfaz que define el contrato para una Torre defensiva.
 * Esta es la interfaz base que será implementada por la torre concreta
 * y por todos sus decoradores.
 */
public interface Tower {
    String getDescription();
    
    int getDamage();
    
    int getRange();
    
    int getAttackSpeed();
    
    /**
     * Obtiene el costo total de la torre con todas sus mejoras
     */
    int getCost();
}

