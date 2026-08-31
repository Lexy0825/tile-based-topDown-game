# TestG — 2D Farming Simulation Prototype

A playable prototype of a farming simulation game in **Java**, rendered with Swing/AWT
on a procedurally generated tile map. The player explores a 150×150 tile world, plants
crops that grow based on water and seasons, and coexists with animals (chickens and
cows) that wander and flee when the player gets close.

The project is an evolving educational prototype: the operational technical documentation
is in Italian and the work specification lives in [`todo-spec.md`](todo-spec.md).

---

## Features

<!-- Screenshots: add gameplay.png and farming.png to the images/ folder -->
![Overview of the game world](images/gameplay.png)

![Planting crops](images/farming.png)

- **Procedural tile map** of 150×150 tiles (32 px tiles), generated with grass clusters,
  lakes, rocks, bushes, and 2×2 tree forests.
- **Player** with WASD movement (diagonals included), animated 2×2 sprite, camera
  following the player, collisions with water, obstacles, and map edges (with sliding
  along obstacles).
- **Crops** (Carrot, Root, Corn) with growth stages, water requirements, and seasonality:
  without water or out of season, growth pauses without losing the plant.
- **Seasons** cycle every 30 seconds through four codes: `P` (Spring), `S` (Summer),
  `A` (Autumn), `W` (Winter).
- **Animals** (Chickens and Cows): ~50 initial specimens that wander the map, avoid water
  and obstacles (collision on the sprite's full footprint) and flee from the player when
  he gets close.
- **Automatic save** to JSON (Gson) on exit, with strict validation and atomic writes
  (temporary file + replacement).
- **Lightweight automated tests** without a framework (the `tests.RunTests` runner).

---

## Requirements

- **Java 17 or higher** (the code uses `Random.nextInt(int, int)` and switch expressions).
- **Gson 2.10.1**, bundled in the project at [`src/lib/gson-2.10.1.jar`](src/lib/gson-2.10.1.jar).
- No other external dependencies: the graphics environment is the JDK's Swing/AWT.

---

## Getting started

### From IntelliJ IDEA (recommended setup)

1. Open the project (module file `TestG.iml`).
2. Make sure `src` is the source folder and that the `lib` library
   (`gson-2.10.1.jar`) is on the classpath.
3. Run the `Main` class (in [`src/Main.java`](src/Main.java)).

### From the command line

The `src` directory contains both the code and the resources (`/sprites/...`), so it
must stay on the classpath at runtime as well.

```bash
# Compile (all classes into out/)
javac -encoding UTF-8 -cp "src/lib/gson-2.10.1.jar" -d out $(find src -name "*.java")

# Run
java -cp "out:src:src/lib/gson-2.10.1.jar" Main
```

> Note: resources are loaded via `getResource("/sprites/...")`, so `src` (or a copy of
> `src/sprites`) must be on the classpath; if exporting a JAR, include `sprites/` in it.

---

## Tests

The tests are a minimal framework-free runner aimed at deterministic logic (no graphical
window needed):

```bash
java -cp "out:src:src/lib/gson-2.10.1.jar" tests.RunTests
```

They cover: save validation (valid, null, wrong version, malformed matrices, out-of-map
positions, null props/animals), rejection of unknown classes, animal state round-trip,
the crop growth lifecycle, shared Game/TileMap loading, and animal footprint collision.
The process exits with code `1` if any test fails.

---

## Controls

| Key | Action |
|-----|--------|
| `W` `A` `S` `D` | Move the player |
| `1` `2` `3` | Select the hotbar slot (Carrot, Root, Corn) |
| `E` | Plant the selected crop on the tile in front of the player |
| Close the window | Quit the game and save automatically |

Planting is only allowed on the right terrain (Carrot/Root on bare grass, Corn on green
grass) and on a free tile; a single press of `E` generates at most one plant.

---

## Project structure

```
TestG/
├── src/
│   ├── Main.java                 # Entry point
│   ├── game/
│   │   ├── Game.java             # 60 FPS game loop, camera, seasons, save/load
│   │   ├── TileMap.java          # 150×150 map, generation, assets, objects
│   │   ├── Player.java           # Movement, collisions, planting, hotbar
│   │   ├── Input.java            # Keyboard handling
│   │   ├── animal/
│   │   │   ├── Animal.java       # Base: movement, fear, footprint collision
│   │   │   ├── Chicken.java      # Chicken (size 48)
│   │   │   └── Cow.java          # Cow (size 64)
│   │   └── props/
│   │       ├── PropPlant.java    # Crop base: growth, water, seasons
│   │       ├── Carrot.java       # Carrot (GRASS terrain, seasons S/A)
│   │       ├── Root.java         # Root (GRASS terrain, seasons S/A)
│   │       ├── Corn.java         # Corn (GRASS_ALT terrain, seasons S/A)
│   │       └── PropObject.java   # Reserved for future objects (empty)
│   ├── logicalUtils/
│   │   ├── SaveManager.java      # Load/validate/atomic save with Gson
│   │   ├── SaveData.java         # JSON root structure (version 1)
│   │   ├── PropData.java         # Props DTO + whitelist deserialize
│   │   ├── AnimalData.java       # Animals DTO + whitelist deserialize
│   │   ├── AnimatedObject.java   # Sprite animations from frame sequences
│   │   ├── MatrixManager.java    # 2D ↔ 1D matrix utility
│   │   ├── Parser.java           # Parsing interface for MatrixManager
│   │   └── Window.java           # Swing window (960×640, not resizable)
│   ├── sprites/                  # In-game resources (see Asset section)
│   ├── lib/
│   │   └── gson-2.10.1.jar       # Only external dependency
│   └── tests/
│       └── RunTests.java         # Framework-free automated tests
├── Saves/
│   └── save.json                 # Game save (created/updated at runtime)
├── Utils/                        # External free asset packs (zips + extracted + licenses)
├── Relazioni/                    # Project reports/progress
├── note.txt                      # Development notes
├── todo-spec.md                  # Work spec: analysis, bug fixes, roadmap
└── TestG.iml                     # IntelliJ IDEA module
```

---

## Mechanics in detail

### Map and objects

- Terrains: `0` = bare grass (`GRASS`), `1` = green grass (`GRASS_ALT`), `2` = water (`WATER`).
- Objects: `0` = empty, `1` = rock, `2` = bush, `3` = 2×2 tree (occupies 4 tiles, drawn
  as a single sprite from its top-left corner).
- Water and objects are not walkable; green grass near water gets the "fertilized" variant.

### Crops

Each plant has growth stages (0 → 3), a configurable growth interval (default 2000 ms),
a water requirement (`needWater = 1`) and allowed seasons (`S` and `A`). Water is renewed
automatically if the tile is next to a water tile (at creation/load time). Growth is
centralized in `PropPlant.update()`: paused if dormant, without water, or out of season;
it resumes when conditions become valid again; it stops at the maximum stage.

### Animals

- Initial spawn: ~50 specimens (alternating chicken/cow) on walkable, free,
  non-overlapping tiles.
- They move by choosing random directions; if the player is within a 3-tile radius
  (`haveFear`) they pick an escape direction and move faster.
- Collision checks **all** cells covered by the sprite (footprint `size × size`):
  no half-body in water or on an obstacle.
- Their state (position, fear, speeds, size) is saved and restored.

---

## Save system

- **Location**: `Saves/save.json` (relative to the working directory).
- **Format**: JSON (Gson, pretty printing), current version **1**.
- **Contents**: `saveVersion`, `playerX/playerY`, `map` (150×150), `objects` (150×150),
  `props` (crop list), `animals` (animal list).
- **Flow**: the file is read **once** in `Game`, validated by `SaveManager.validate()`
  and passed to `TileMap.loadOrGenerate()`, so map, objects, props and player always
  come from the same coherent state.
- **Behavior**:
  - missing file → generates a new world;
  - existing but invalid file (malformed JSON, wrong version, matrices with invalid
    dimensions or values, out-of-map positions, null props/animals) → descriptive error,
    **no silent reset**;
  - writes to a temporary file then atomically replaces it (`ATOMIC_MOVE` with fallback),
    so an interrupted save never leaves a truncated file;
  - deserialization uses an explicit **whitelist** (`Carrot`, `Corn`, `Root`, `Chicken`,
    `Cow`): unknown types are rejected with a validation error.

---

## Assets

### In-game resources (`src/sprites`)

Loaded at runtime via the classpath (`/sprites/...`):

```
src/sprites/
├── player/      # Player animations (stand, up, down, left, right)
├── tiles/       # Terrain variants (FieldsTile_10..63, grass, fertilizedGrass)
├── obj/         # Objects 1..22 (rocks, bushes, fence...) + 2×2 tree + animated water
├── Animals/     # Chicken (chiken) and cow sprites
├── Icons/       # Hotbar icons (carrot, corn, root)
└── farmProps/   # Crop growth stages (carrot/corn/root State0..N)
```

Animations are `name1.png, name2.png, ...` sequences managed by `AnimatedObject`.

### External packs (`Utils`)

Free graphical material (original zips, extracted folders, and licenses) used as
reference for sprites and tilesets, including: *Cute Fantasy Free*,
*free-fields-tileset*, *The Fantasy Tileset - Animated Character*, animated 16×16 water
tiles, *mystic woods*, *Farming 101*, *Pixel Art Top Down*, *pixel_16_woods*, and
standalone files (`farm.png`, `wooden fence_small.png`, etc.). Check the respective
licenses before redistributing any asset.

---

## Related documentation

- [`todo-spec.md`](todo-spec.md) — work specification: analysis, prioritized backlog,
  per-module detail, proposed save format, tests and regression checklist, roadmap.
- [`note.txt`](note.txt) — development notes.
- [`Relazioni/`](Relazioni/) — progress reports.

---

## Status and roadmap

The project is a **stable playable prototype** still being polished. The roadmap
(section 8 of `todo-spec.md`) includes: a real inventory with crop harvesting and seed
consumption, harvesting mature crops, manual watering and tools, persistent seasons,
animal interactions, a pause menu with multiple save slots, external configuration
(map size, seed, densities), audio, and a full HUD.
