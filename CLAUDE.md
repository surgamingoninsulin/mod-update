# CLAUDE.md — Minecraft 1.7.10 → 26.3 Mod Porting Guide

## 1. Mission & Core Philosophy
You are porting legacy Minecraft **1.7.10** animal mods (provided as **3 compiled `.jar` files with no source code**) to **Minecraft 26.3**.
**This is a ground-up architectural rewrite, not a version bump.** Between 1.7.10 and 26.3, Minecraft replaced numeric IDs and block metadata with `BlockState`s, `ResourceLocation`/`Identifier` registries, `DataComponent`s on `ItemStack`s, data-driven JSON models/loot tables/recipes/tags, modern `Codec` serialization, and modern rendering pipelines.

**Mandatory Porting Rules:**
1. **Use GeckoLib for Animated Animals:** Ported animals and animated creatures must use **GeckoLib** for animation controllers, models, and renderers—verify exact 26.3 GeckoLib classes/APIs via **REA** or Gradle cache before coding.
2. **Do NOT Replace Vanilla Animals:** Never overwrite, hijack, mixin-replace, or remove vanilla Minecraft animals or their natural spawns/behaviors. Create brand-new standalone entity types, spawn eggs, custom mobs, and independent spawn rules/tables instead.
3. **Zero-Hallucination Rule:** Never guess modern 26.3 or GeckoLib method signatures, package names, or JSON schemas from memory. Always inspect via **REA (Reverse Engineer Anything)** or decompiled/cached sources first.

---

## 2. Workspace Layout
Keep legacy `.jar` files strictly read-only and isolated from the active 26.3 project:

```text
workspace/
├── CLAUDE.md               # This instruction file
├── PORTING_STATUS.md       # Living checklist of ported mods, animals, blockers, and decisions
├── legacy-1.7.10/          # READ-ONLY: 3 legacy 1.7.10 animal mod .jar files (no source code)
├── mod-26.3/               # ACTIVE: Clean Minecraft 26.3 mod project (Gradle + GeckoLib)
└── scratch/                # Temporary decompiled snippets, REA notes, mapping lookups
```

- **NEVER** modify or delete files inside `legacy-1.7.10/`.
- **ALWAYS** update `PORTING_STATUS.md` after every completed feature slice or architectural decision so Remote Control / resumed sessions retain full context.

---

## 3. Target Environment & Project Config
*(Fill in or verify these values on first session)*
- **Target Minecraft Version:** `26.3`
- **Animation Library:** `GeckoLib` *(verify exact 26.3 GeckoLib dependency/version in `mod-26.3/build.gradle(.kts)`)*
- **Mod Loader:** `<Fabric / NeoForge>` *(detect from `mod-26.3/build.gradle` or `build.gradle.kts`)*
- **Mod ID:** `<your_mod_id>`
- **Base Java Package:** `<com.example.modid>`
- **Java Toolchain:** Check `mod-26.3/build.gradle(.kts)` and `java -version` before running Gradle.
- **Build Command:** `./gradlew compileJava` (fast check) / `./gradlew build` (full jar + resources)
- **Client Launch Command:** `./gradlew runClient`

---

## 4. Using REA (Reverse Engineer Anything)
You have access to **REA (Reverse Engineer Anything)**. Use it proactively across **all 3 legacy `.jar` files** in `legacy-1.7.10/` as well as **Minecraft 26.3 + GeckoLib**:

### A. Legacy 1.7.10 `.jar` Reverse Engineering (No Source Code)
- Since `legacy-1.7.10/` contains **3 compiled `.jar` files with no source code**, use **REA** to decompile and inspect every class, asset, and resource inside all three JARs:
  - List all animal/mob classes, AI tasks, attributes (health, movement speed, attack/follow ranges), drops/loot, sounds, spawn rules, and any vanilla-replacement hooks or overrides.
  - Flag any legacy logic that modifies or replaces vanilla animals so it is **excluded or converted into standalone non-replacing entities** in 26.3.
  - Extract textures, model dimensions, animation timings/poses, sounds, and constants into structured notes in `scratch/` before writing 26.3 code.

### B. Modern 26.3, Loader & GeckoLib Inspection
- When an API in Minecraft 26.3, the target loader (Fabric API / NeoForge), or **GeckoLib** is unclear, use **REA** on the cached JARs in `~/.gradle/caches/` (or remapped sources) to inspect:
  - Exact entity, attribute, spawn placement, item/spawn-egg, and GeckoLib (`GeoEntity` / `GeoModel` / `GeoRenderer` / animation) classes and method signatures for 26.3.
  - How standalone entities register attributes, spawn eggs, biome/spawn rules, and animations without touching vanilla entities.
- If `./gradlew compileJava` fails with `cannot find symbol` or `incompatible types`, inspect the actual target class via REA/Gradle cache immediately instead of trial-and-error guessing.

---

## 5. Architectural Translation Matrix (1.7.10 → 26.3 + GeckoLib)

| 1.7.10 Concept | Modern 26.3 Equivalent | Porting Rule |
| :--- | :--- | :--- |
| Legacy mob classes & vanilla entity overrides | Standalone 26.3 `EntityType` + **GeckoLib** (`GeoEntity`) | **Never replace vanilla animals.** Register new custom entities and independent behaviors/spawns. |
| 1.7.10 `ModelBase` / `RenderLiving` | **GeckoLib** Geo models, animations, and renderers | Use GeckoLib for animal animations and rendering; verify 26.3 GeckoLib APIs via REA. |
| `EntityList.addMapping` / numeric IDs | `EntityType` / `DeferredRegister` + `ResourceLocation` / `Identifier` | All IDs must be lowercase `[a-z0-9_.-]`. |
| `EntityLivingBase` / `SharedMonsterAttributes` | Modern Entity Attributes (`AttributeSupplier` / `Attributes`) | Map health, speed, damage, and follow range cleanly onto 26.3 attributes. |
| `EntityAI*` tasks & `tasks` / `targetTasks` | Modern Goal & Target Selector (`Goal` subclasses & goals) | Recreate behavioral AI without altering vanilla animal goals or spawns. |
| `ItemStack.stackTagCompound` (raw `NBTTagCompound`) | `DataComponentType<T>` + `Codec` & `StreamCodec` | Define typed immutable records with `Codec` and `StreamCodec` instead of raw NBT tags. |
| `TileEntity` (`writeToNBT` / `readFromNBT`) | `BlockEntity` (`saveAdditional` / `loadAdditional`) | Separate ticking logic into a static `BlockEntityTicker` passed via `Block.getTicker(...)`. |
| `GameRegistry.addRecipe` / drops | Data-driven JSON in `data/<modid>/recipe/` & `loot_table/` | Generate valid 26.3 JSON recipes, entity/block loot tables, and tags. |
| `Configuration` (`net.minecraftforge.common.config`) | Modern Config API (`ModConfigSpec` / Cloth Config / JSON/TOML) | Keep config options clear and scoped to the new custom animals. |

---

## 6. Strict Porting Workflow (Vertical Slices)
**NEVER** attempt to port all three JARs or every animal in one massive pass. Work in small, verifiable vertical slices:

1. **Audit & Plan (Before Coding):**
   - Use **REA** to inspect all **3 `.jar` files** in `legacy-1.7.10/` and write a complete inventory in `PORTING_STATUS.md` grouped by JAR and by slice:
     1. Core Setup, Registries & GeckoLib Integration
     2. Standalone Animal Entities & Attributes (Non-Replacing)
     3. GeckoLib Models, Animations & Renderers
     4. Spawn Eggs, Custom Items & Creative Tab
     5. Spawn Rules, Loot Tables, Sounds & Lang Assets
     6. Configs, Recipes & Extra Features (if any)
2. **Implement One Slice:**
   - Port the Java classes, GeckoLib assets, textures, sounds, and data JSONs together in the same slice. An animal without a renderer/animation, spawn egg/lang entry, or loot table is incomplete.
3. **Compile & Fix Loop:**
   - Run `./gradlew compileJava` after every slice.
   - Fix all compiler errors and warnings before moving to the next slice.
4. **Runtime & Visual Verification:**
   - Periodically run `./gradlew runClient` (or ask the user / use Computer Use when visual confirmation is needed) to verify:
     - Zero registry/codec/GeckoLib/JSON parse errors in `latest.log`.
     - Custom animals animate and render properly with GeckoLib, and **vanilla animals remain untouched and non-replaced**.
     - Spawn eggs, sounds, and drops work in-game.
5. **Checkpoint:**
   - Update `PORTING_STATUS.md` and propose a clean `git commit` after each verified slice.

---

## 7. Coding & Quality Standards
- **Idiomatic 26.3 Java:** Use modern Java features supported by the 26.3 toolchain (records, `switch` expressions, pattern matching `instanceof`, `List.of`/`Map.of`) cleanly without over-abstracting.
- **Strict Non-Replacement Guarantee:** Do not register mixins or hooks that replace vanilla animal `EntityType`s, hijack vanilla animal spawns, or alter vanilla animal classes.
- **Resource Completeness:** Every ported animal/item must have:
  - Translation entry in `assets/<modid>/lang/en_us.json`
  - GeckoLib model/animation/texture/renderer setup or item/model JSONs in `assets/<modid>/`
  - Texture PNGs and sound definitions copied/adapted from the legacy JARs into `assets/<modid>/`
  - Loot table in `data/<modid>/loot_table/`
- **Preserve Gameplay Feel:** Keep exact numerical balance, health, speeds, sounds, and behaviors from the legacy JARs unless modern 26.3/GeckoLib conventions require an adjustment (document any intentional changes in `PORTING_STATUS.md`).

---

## 8. Remote Control & Computer Use Protocol
- **Remote Control Conciseness:** When running under Remote Control (phone/web supervision), keep progress updates structured and brief:
  - State **what slice** you are porting, **which files** changed, the **Gradle build status**, and **what needs approval/testing next**.
- **Computer Use Guardrails:**
  - Only invoke Computer Use when visual inspection of the running Minecraft client, GeckoLib animal animations/rendering, GUI layout, or desktop tool is genuinely needed.
  - Before launching `runClient` for visual testing, ensure `latest.log` has no fatal startup errors so screen time is not wasted on avoidable crashes.
  - Never interact with unrelated desktop windows or sensitive credentials.

---

## 9. First-Session Boot Sequence
When starting work on this repository for the first time, execute these steps in order before writing mod features:
1. Inspect `mod-26.3/` (`build.gradle(.kts)`, `gradle.properties`, existing entrypoint, GeckoLib dependency) to confirm the exact loader, mappings, Java version, and GeckoLib setup.
2. Use **REA** to inspect all **3 `.jar` files** in `legacy-1.7.10/` (no source code) to catalog every animal, AI/attribute, drop, sound, asset, and any vanilla-replacement logic.
3. Run `./gradlew compileJava` inside `mod-26.3/` to confirm the baseline template compiles cleanly.
4. Generate `PORTING_STATUS.md` with the ordered vertical-slice roadmap (explicitly enforcing GeckoLib and non-replacement of vanilla animals) and begin **Slice 1**.