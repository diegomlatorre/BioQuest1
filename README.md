# BioQuest: Descubriendo la fauna de Colombia

Juego educativo interactivo desarrollado en **Java 21 + JavaFX** con estética *pixel-art*, diseñado para aprender sobre la biodiversidad colombiana, sus cinco regiones naturales y el estado de conservación de las especies según la **Lista Roja de la UICN**.

---

## Características principales

- **25 especies de la fauna colombiana** distribuidas en **5 niveles progresivos** (amanecer, mañana, mediodía, atardecer y tormenta sobre el mapa de Colombia).
- **Mapa interactivo de Colombia**: selección por **Drag & Drop** (arrastrar y soltar) o clic directo sobre las 5 regiones naturales (*Caribe, Pacífica, Andina, Orinoquía y Amazónica*).
- **Mecánica progresiva por nivel**:
  - **Niveles 1, 2 y 3**: clasificación por **hábitat / región natural**.
  - **Nivel 4**: clasificación por **nivel de amenaza UICN** (*Preocupación menor, Casi amenazado, Vulnerable, En peligro, En peligro crítico*).
  - **Nivel 5 (Tormenta Final)**: clasificación simultánea de **hábitat + nivel de amenaza**.
- **Sistema de vidas y puntaje**:
  - **3 corazones** por partida (cada fallo resta 1 vida; al llegar a 0 ocurre *Game Over*). Al completar con éxito un nivel se restauran las vidas nuevamente.
  - **Puntaje por rapidez**: `100` puntos base por acierto + hasta `100` puntos de bonificación si se responde antes de `30` segundos.
- **Retroalimentación educativa**: al acertar, el animal aparece animado en su región del mapa junto con un dato real de conservación de la especie.
- **Álbum de Cartas Coleccionables (Guía de Fauna)**: las 25 especies comienzan bloqueadas como siluetas misteriosas y se desbloquean al acertarlas en partida (progreso persistente en `~/.bioquest/coleccion.properties`). Cada carta incluye rareza según UICN, sprite animado, nombre científico, descripción ecológica ampliada, distribución en Colombia, biología/dieta, amenazas y fuentes verificables (UICN, Instituto Humboldt, SiB Colombia, Parques Nacionales Naturales, WCS Colombia, Omacha y ProAves).
- **Animaciones y música ambiental**: sprites pixel-art animados, nubes dinámicas por clima/hora y música de fondo con control global de silencio.

---

## Arquitectura del proyecto

El proyecto separa estrictamente la lógica de negocio de la interfaz gráfica JavaFX:

```text
BioQuest/
├── pom.xml
├── src/main/java/
│   ├── module-info.java
│   ├── modelo/                          # Entidades y catálogo de dominio
│   │   ├── Animal.java
│   │   ├── CatalogoAnimales.java
│   │   ├── Habitat.java
│   │   └── NivelAmenaza.java
│   ├── logica/                          # Reglas de negocio y estado de partida
│   │   ├── GestorJuego.java
│   │   ├── Nivel.java
│   │   └── ResultadoValidacion.java
│   └── org/example/bioquest/            # Capa de presentación JavaFX
│       ├── BioQuestApp.java
│       ├── Launcher.java
│       ├── controller/
│       │   ├── TitleController.java
│       │   └── GameController.java
│       └── util/
│           ├── AudioManager.java
│           ├── BioQuestCardFactory.java
│           ├── ColombiaMapData.java
│           ├── EnciclopediaFauna.java
│           ├── ProgresoColeccion.java
│           └── SpriteAnimator.java
├── src/main/resources/org/example/bioquest/
│   ├── fxml/                            # Vistas FXML (título y juego)
│   ├── styles/bioquest.css              # Tema visual pixel-art
│   ├── imagenes/                        # Sprites transparentes, tiras animadas y nubes
│   ├── mapas/                           # Mapas progresivos de Colombia (niveles 1–5)
│   └── musica/                          # Pistas ambientales (AAC/MP4)
└── src/test/java/                       # 39 pruebas unitarias JUnit 5
    ├── modelo/
    └── logica/
```

---

## Requisitos

- **JDK 21** o superior (probado con OpenJDK 21–25).
- No requiere instalar Maven globalmente: el repositorio incluye Maven Wrapper (`./mvnw` / `mvnw.cmd`).

---

## Cómo ejecutar el juego

### macOS / Linux
```bash
./mvnw javafx:run
```

### Windows (PowerShell / CMD)
```bat
mvnw.cmd javafx:run
```

También puedes abrir el proyecto en **IntelliJ IDEA**, **VS Code** o **Eclipse** y ejecutar la clase principal `org.example.bioquest.Launcher` (o `BioQuestApp`).

---

## Ejecutar pruebas unitarias

```bash
./mvnw clean test
```

Incluye **39 pruebas unitarias** en JUnit 5 que validan el catálogo de 25 animales, las regiones, las categorías UICN, el cálculo de puntajes por rapidez, el sistema de vidas y la progresión de los 5 niveles.

---

## Autores

- **Diego Mauricio Latorre**
- **Miguel Yesid Hernández Gómez**
- **Jhan Carlos López Cadena**
