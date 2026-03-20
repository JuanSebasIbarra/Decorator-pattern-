import model.Tower;
import model.BasicTower;
import model.decorators.*;
import controller.TowerController;
import server.WebServer;
import java.io.IOException;

/**
 * Clase principal que demuestra el funcionamiento del patrón Decorator
 * en un sistema de torres defensivas.
 * 
 * El patrón Decorator permite agregar responsabilidades (mejoras) a un objeto
 * de forma dinámica, sin modificar la clase original.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║   🛡️  SISTEMA DE TORRES DEFENSIVAS - PATRÓN DECORATOR   ║");
        System.out.println("╚════════════════════════════════════════════════════════╝\n");

        // ============================================
        // EJEMPLO 1: Torre Base Sin Mejoras
        // ============================================
        System.out.println("📌 EJEMPLO 1: Torre Base Sin Mejoras\n");
        Tower basicTower = new BasicTower();
        System.out.println(TowerController.getTowerStats(basicTower));

        // ============================================
        // EJEMPLO 2: Torre con Una Mejora (Disparo Rápido)
        // ============================================
        System.out.println("\n📌 EJEMPLO 2: Torre con Disparo Rápido\n");
        Tower rapidTower = new RapidFireDecorator(new BasicTower());
        System.out.println(TowerController.getTowerStats(rapidTower));

        // ============================================
        // EJEMPLO 3: Torre con Múltiples Mejoras
        // ============================================
        System.out.println("\n📌 EJEMPLO 3: Torre con Múltiples Mejoras\n");
        Tower advancedTower = new BasicTower();
        advancedTower = new RapidFireDecorator(advancedTower);
        advancedTower = new FreezeDecorator(advancedTower);
        advancedTower = new ShieldDecorator(advancedTower);
        advancedTower = new GoldDecorator(advancedTower);
        System.out.println(TowerController.getTowerStats(advancedTower));

        // ============================================
        // EJEMPLO 4: Simulación de Combate
        // ============================================
        System.out.println("\n📌 EJEMPLO 4: Simulación de Combate\n");
        System.out.println(TowerController.simulateCombat(advancedTower, 5));

        // ============================================
        // EJEMPLO 5: Torre Personalizada 1
        // ============================================
        System.out.println("\n📌 EJEMPLO 5: Torre Personalizada (Rápida y Congeladora)\n");
        Tower customTower1 = new BasicTower();
        customTower1 = new RapidFireDecorator(customTower1);
        customTower1 = new FreezeDecorator(customTower1);
        System.out.println(TowerController.getTowerStats(customTower1));

        // ============================================
        // EJEMPLO 6: Torre Personalizada 2
        // ============================================
        System.out.println("\n📌 EJEMPLO 6: Torre Personalizada (Generadora de Oro)\n");
        Tower customTower2 = new BasicTower();
        customTower2 = new GoldDecorator(customTower2);
        customTower2 = new ShieldDecorator(customTower2);
        System.out.println(TowerController.getTowerStats(customTower2));

        // ============================================
        // EJEMPLO 7: Comparación de Costos
        // ============================================
        System.out.println("\n📌 EJEMPLO 7: Comparación de Costos\n");
        System.out.println("┌─────────────────────────────────────────┐");
        System.out.println("│         COMPARACIÓN DE TORRES            │");
        System.out.println("├─────────────────────────────────────────┤");
        printf("│ Torre Base:              %3d oro           │\n", new BasicTower().getCost());
        printf("│ Torre Rápida:           %3d oro           │\n", 
               new RapidFireDecorator(new BasicTower()).getCost());
        printf("│ Torre Congeladora:      %3d oro           │\n", 
               new FreezeDecorator(new BasicTower()).getCost());
        printf("│ Torre Oro + Escudo:     %3d oro           │\n", 
               new ShieldDecorator(new GoldDecorator(new BasicTower())).getCost());
        printf("│ Torre Máxima (4 mejoras): %3d oro         │\n", advancedTower.getCost());
        System.out.println("└─────────────────────────────────────────┘\n");

        // ============================================
        // Iniciar el Servidor Web
        // ============================================
        System.out.println("\n✅ ¡Demostración completada!\n");
        System.out.println("🌐 Iniciando servidor web...\n");
        
        WebServer.main(new String[]{});
    }

    // Método auxiliar para alineación de impresión
    private static void printf(String format, Object... args) {
        System.out.printf(format, args);
    }
}
