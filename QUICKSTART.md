# 🚀 Inicio Rápido

## ⚡ 5 Minutos para Empezar

### Opción 1: Linux/Mac (Script Bash)

```bash
# Acceder al directorio
cd /home/sebastian/IdeaProjects/Decorator

# Compilar
./run.sh compile

# Ver ejemplos en consola
./run.sh run

# O iniciar servidor web
./run.sh web
# Accede a http://localhost:8080
```

### Opción 2: Windows (Script Batch)

```cmd
REM Acceder al directorio
cd C:\...\Decorator

REM Compilar
run.bat compile

REM Ver ejemplos en consola
run.bat run

REM O iniciar servidor web
run.bat web
REM Accede a http://localhost:8080
```

### Opción 3: Comandos Manuales

```bash
# Compilar
javac -d bin src/model/*.java src/model/decorators/*.java \
      src/controller/*.java src/server/*.java src/Main.java

# Ejecutar
java -cp bin Main
```

---

## 📂 Estructura

```
Decorator/
├── src/                          # Código fuente
│   ├── model/                    # Interfaces y clases base
│   ├── controller/               # Lógica de aplicación
│   ├── server/                   # Servidor web
│   └── Main.java                 # Punto de entrada
├── bin/                          # Código compilado (se crea automáticamente)
├── README.md                     # Documentación principal
├── GUIA_SERVIDOR_WEB.md          # Guía del servidor web
├── PATRON_DECORATOR_EDUCATIVA.md # Explicación del patrón
├── QUICKSTART.md                 # Este archivo
├── run.sh                        # Script para Linux/Mac
└── run.bat                       # Script para Windows
```

---

## 🎮 Demostración Rápida

### En Consola

```bash
./run.sh run
```

**Salida esperada**: 7 ejemplos demostrando el patrón Decorator

### En Web

```bash
# Edita Main.java y descomenta:
# WebServer.main(new String[]{});

./run.sh compile
./run.sh web
```

Luego abre en tu navegador: **http://localhost:8080**

---

## 🎯 Ejemplos Principales

### Ejemplo 1: Torre Base
```java
Tower tower = new BasicTower();
// Descripción: Torre básica
// Daño: 10, Rango: 5, Velocidad: 1, Costo: 100
```

### Ejemplo 2: Torre Mejorada
```java
Tower tower = new BasicTower();
tower = new RapidFireDecorator(tower);
// Descripción: Torre básica + Disparo rápido
// Velocidad aumenta a 3
// Costo aumenta a 150
```

### Ejemplo 3: Torre Completa
```java
Tower tower = new BasicTower();
tower = new RapidFireDecorator(tower);
tower = new FreezeDecorator(tower);
tower = new ShieldDecorator(tower);
tower = new GoldDecorator(tower);
// 4 mejoras aplicadas dinámicamente
// Costo total: 365
```

---

## 🔧 Mejoras Disponibles

| Mejora | Efecto | Costo |
|--------|--------|-------|
| ⚡ Disparo Rápido | Velocidad +2 | 50 |
| ❄️ Congelación | Rango -1 | 75 |
| 🛡️ Escudo | Defensa | 60 |
| 💰 Oro | Ingresos | 80 |

---

## 📊 Conceptos Clave

### Torre (Tower) - Interfaz
Define qué puede hacer cualquier torre

### Mejora (Decorator) - Patrón
Añade funcionalidades sin modificar la clase original

### Composición
```java
// En lugar de herencia, usamos composición:
tower = new ShieldDecorator(new RapidFireDecorator(tower));
```

---

## 🐛 Solucionar Problemas

| Problema | Solución |
|----------|----------|
| Error de compilación | Verifica que todos los .java estén en src/ |
| Puerto 8080 ocupado | Edita WebServer.java, cambia PORT a otro número |
| Interfaz web no funciona | Descomenta WebServer.main() en Main.java |

---

## 📚 Recursos

- **README.md** - Documentación completa
- **PATRON_DECORATOR_EDUCATIVA.md** - Teoría del patrón
- **GUIA_SERVIDOR_WEB.md** - Guía web detallada
- **Código comentado** - Todos los .java tienen JavaDoc

---

## ✅ Checklist

- [ ] Proyecto compilado sin errores
- [ ] Ejemplos en consola ejecutados
- [ ] Servidor web iniciado (opcional)
- [ ] Interfaz web cargada (opcional)
- [ ] Torres creadas dinámicamente
- [ ] Mejoras funcionan correctamente

---

## 🎓 Próximos Pasos

1. **Entender el código**: Lee las clases con comentarios
2. **Experimenta**: Crea nuevas mejoras
3. **Extiende**: Añade nuevos decoradores
4. **Aprende**: Lee PATRON_DECORATOR_EDUCATIVA.md

---

¡Listo para empezar! 🚀

