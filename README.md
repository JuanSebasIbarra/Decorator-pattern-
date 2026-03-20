# 🛡️ Sistema de Torres Defensivas - Patrón Decorator

## 📖 Descripción

Este es un taller completo que implementa el **Patrón de Diseño Decorator** en Java, utilizando un sistema de torres defensivas inspirado en juegos tipo tower defense.

El patrón Decorator permite agregar responsabilidades (mejoras) a un objeto de forma dinámica, sin modificar la clase original, cumpliendo con el principio **Open/Closed** (abierto para extensión, cerrado para modificación).

---

## 🎯 Objetivos Alcanzados

✅ **Implementación del Patrón Decorator**: Sistema completo y funcional  
✅ **Composición dinámica**: Múltiples mejoras combinables  
✅ **Arquitectura modular**: Separación de responsabilidades  
✅ **Backend completo**: Controllers y lógica de negocio  
✅ **Servidor web interactivo**: Interface gráfica en HTML/CSS/JS  
✅ **Ejemplos de uso**: Demostraciones en línea de comandos  

---

## 🏗️ Arquitectura del Proyecto

```
Decorator/
├── src/
│   ├── model/
│   │   ├── Tower.java                    # Interfaz base
│   │   ├── BasicTower.java               # Implementación concreta
│   │   └── decorators/
│   │       ├── TowerDecorator.java       # Clase decoradora abstracta
│   │       ├── RapidFireDecorator.java   # Mejora: Disparo Rápido
│   │       ├── FreezeDecorator.java      # Mejora: Congelación
│   │       ├── ShieldDecorator.java      # Mejora: Escudo
│   │       └── GoldDecorator.java        # Mejora: Generación de Oro
│   ├── controller/
│   │   └── TowerController.java          # Lógica de aplicación
│   ├── server/
│   │   └── WebServer.java                # Servidor HTTP + Frontend
│   └── Main.java                         # Punto de entrada
├── bin/                                  # Bytecode compilado
└── README.md                             # Este archivo

```

---

## 🔑 Conceptos Clave

### 📌 Torre (Tower) - Interfaz

Define el contrato que deben cumplir todos los componentes:

```java
public interface Tower {
    String getDescription();
    int getDamage();
    int getRange();
    int getAttackSpeed();
    int getCost();
}
```

### 📌 Torre Base (BasicTower) - Componente Concreto

```java
public class BasicTower implements Tower {
    // Propiedades base
    // Daño: 10
    // Rango: 5
    // Velocidad: 1
    // Costo: 100
}
```

### 📌 Decorador Abstracto (TowerDecorator)

Proporciona la estructura base para todos los decoradores:

```java
public abstract class TowerDecorator implements Tower {
    protected Tower decoratedTower;
    
    public TowerDecorator(Tower tower) {
        this.decoratedTower = tower;
    }
    
    // Métodos que delegan al objeto decorado
}
```

### 📌 Decoradores Concretos

#### ⚡ Disparo Rápido (RapidFireDecorator)
- Aumenta velocidad de ataque: +2
- Costo adicional: 50 oro

#### ❄️ Congelación (FreezeDecorator)
- Reduce rango: -1
- Costo adicional: 75 oro
- Efecto especial: Congela enemigos

#### 🛡️ Escudo (ShieldDecorator)
- Proporciona defensa
- Costo adicional: 60 oro

#### 💰 Generación de Oro (GoldDecorator)
- Genera ingresos pasivos
- Costo adicional: 80 oro

---

## 🚀 Cómo Usar

### 1️⃣ Compilar el Proyecto

```bash
cd /home/sebastian/IdeaProjects/Decorator
javac -d bin src/model/*.java src/model/decorators/*.java \
      src/controller/*.java src/server/*.java src/Main.java
```

### 2️⃣ Ejecutar Ejemplos en Consola

```bash
java -cp bin Main
```

**Salida esperada**: 7 ejemplos demostrativos del patrón Decorator

### 3️⃣ Ejecutar Servidor Web

Descomenta esta línea en `Main.java`:
```java
WebServer.main(new String[]{});
```

Luego compila y ejecuta:
```bash
java -cp bin Main
```

Accede a: **http://localhost:8080**

---

## 💻 Ejemplo de Uso Programático

```java
// Crear una torre base
Tower tower = new BasicTower();

// Añadir mejoras dinámicamente
tower = new RapidFireDecorator(tower);
tower = new FreezeDecorator(tower);
tower = new ShieldDecorator(tower);
tower = new GoldDecorator(tower);

// Obtener estadísticas
System.out.println("Descripción: " + tower.getDescription());
System.out.println("Daño: " + tower.getDamage());
System.out.println("Rango: " + tower.getRange());
System.out.println("Velocidad: " + tower.getAttackSpeed());
System.out.println("Costo: " + tower.getCost());
```

**Salida**:
```
Descripción: Torre básica + Disparo rápido + Congelación + Escudo + Generación de oro
Daño: 10
Rango: 4
Velocidad: 3
Costo: 365
```

---

## 🌐 Interface Web

La aplicación incluye una interface web moderna con:

### ✨ Características

- **📊 Panel de Estadísticas**: Visualización en tiempo real de propiedades de la torre
- **🔧 Mejoras Dinámicas**: Botones para agregar cada mejora
- **⚔️ Simulador de Combate**: Simula múltiples ataques
- **🎨 Diseño Responsivo**: Funciona en móviles y escritorio
- **🔄 Reinicio de Torre**: Vuelve a la configuración inicial

### 🖼️ Endpoints API

| Endpoint | Método | Descripción |
|----------|--------|-------------|
| `/` | GET | Página principal |
| `/api/stats` | GET | Obtiene estadísticas actuales |
| `/api/upgrade?type=X` | GET | Añade mejora de tipo X |
| `/api/reset` | GET | Reinicia la torre |
| `/api/simulate?attacks=N` | GET | Simula N ataques |

---

## 📊 Ejemplo de Estadísticas

### Torre Base
```
Descripción: Torre básica
Daño: 10
Rango: 5
Velocidad de Ataque: 1
Costo Total: 100 oro
```

### Torre con Todas las Mejoras
```
Descripción: Torre básica + Disparo rápido + Congelación + Escudo + Generación de oro
Daño: 10
Rango: 4
Velocidad de Ataque: 3
Costo Total: 365 oro
```

---

## ✅ Buenas Prácticas Implementadas

1. **Principio Open/Closed**: Las clases están abiertas para extensión pero cerradas para modificación
2. **Composición sobre Herencia**: Uso de decoradores en lugar de subclases
3. **Separación de Responsabilidades**: Cada clase tiene una responsabilidad única
4. **Nomenclatura Clara**: Nombres descriptivos en inglés (backend)
5. **Documentación**: Comentarios JavaDoc en todas las clases
6. **Modularidad**: Fácil de extender con nuevas mejoras

---

## 🔄 Patrones de Diseño Utilizados

### 🎭 Patrón Decorator
- **Componente**: `Tower` (interfaz)
- **Componente Concreto**: `BasicTower`
- **Decorador**: `TowerDecorator` (abstracto)
- **Decoradores Concretos**: `RapidFireDecorator`, `FreezeDecorator`, etc.

### 🏗️ Patrón MVC
- **Model**: `Tower`, `BasicTower`, Decoradores
- **View**: `WebServer` (HTML/CSS/JS)
- **Controller**: `TowerController`

---

## 🧪 Casos de Uso Demostrados

1. **Torre básica simple** (0 mejoras)
2. **Torre con 1 mejora** (Disparo Rápido)
3. **Torre con múltiples mejoras** (4 mejoras)
4. **Simulación de combate** (5 ataques)
5. **Torres personalizadas** (Diferentes combinaciones)
6. **Comparación de costos** (Tabla de precios)

---

## 🚀 Posibles Extensiones

```
✨ Nuevas Mejoras
   - Daño Explosivo
   - Visión Nocturna
   - Doble Disparo
   
📊 Sistema de Enemigos
   - Enemigo base
   - Enemigos especiales
   - Cálculo de daño dinámico
   
🎮 Gameplay
   - Simulación de oleadas
   - Gestión de recursos
   - Sistema de puntuación

🔐 Persistencia
   - Base de datos
   - Guardado de torres favoritas
   - Historial de combates

📱 Interfaz Avanzada
   - Gráficos animados
   - Vista 3D
   - Efectos de sonido
```

---

## 📝 Conclusión

Este proyecto demuestra cómo el **Patrón Decorator** permite crear sistemas flexibles y escalables donde los objetos pueden adquirir dinámicamente nuevas funcionalidades sin modificar el código existente.

**Ventajas principales:**
- ✅ Fácil de extender con nuevas mejoras
- ✅ Composición flexible
- ✅ Cumple con principios SOLID
- ✅ Código limpio y mantenible

---

## 📞 Información

**Proyecto**: Sistema de Torres Defensivas - Patrón Decorator  
**Lenguaje**: Java  
**Versión**: 1.0  
**Autor**: Taller de Patrones de Diseño  
**Año**: 2026

---

## 📜 Licencia

Este proyecto es de código abierto y está disponible para fines educativos.

---

¡Gracias por usar este sistema de torres defensivas! 🛡️⚔️

