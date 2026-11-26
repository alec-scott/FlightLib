# Flight Lib: Minecraft 26.1.2 Fabric port

Branch `26.1-fabric`, based on upstream `main/1.21.x` (4.0.36). Built for Create Jetpack's 26.1.2 Fabric port.

## Build

- One Fabric Loom (1.17, non-remapping) project at the root compiles the upstream `api/`, `common/` and `fabric/`
  source trees together as a single mod. The NeoForge modules are left untouched and are not built.
- The upstream `com.possible-triangle.*` Gradle convention plugins are replaced by plain Loom + Kotlin JVM.
- Kotlin 2.4.21 / Fabric Language Kotlin 1.14.2 (what the 26.1 modpack ships). Java 25.
- Build: `JAVA_HOME=<JDK 25> ./gradlew build`, giving `build/libs/flightlib-fabric-<ver>.jar`.

## Code changes

- `ResourceLocation` -> `Identifier`.
- Key mappings: categories are registered objects now (`KeyMapping.Category.register`), so the category lang key
  became `key.category.flightlib.jetpack`. Fabric `KeyBindingHelper` -> `KeyMappingHelper`.
- `ClientInput` replaced the mutable `Input` fields: movement keys are read from `input.keyPresses` (a record).
- `LocalPlayerMixin`: the elytra activation hook now targets the 3rd `Input.jump()` call in `aiStep` (it used to be
  the 3rd read of the `Input.jumping` field). Checked against the 26.1.2 bytecode.
- `ItemCooldowns.isOnCooldown` takes an `ItemStack`; `fallDistance` is a double; Fabric payload registries are
  `serverboundPlay()`/`clientboundPlay()`; `Registry.getHolder(id)` -> `Registry.get(id)`.
- Class tweaker header uses the `official` namespace (26.1 is unobfuscated).
- `PlayerMixin.flightlib$get` uses `getAttachedOrCreate`: `getAttached` returns null for a player with no saved
  settings, which threw in `ControlManager.load` and kicked the player on join ("Invalid player data", 2026-11-26).
- `FabricSources` caster: the 1.21 providers (equipment, Trinkets) pass `ItemStack`s, but the 1.20 Fabric caster only
  accepted an `IJetpack` value (the item), so Fabric never found a jetpack and G/H did nothing. It now uses
  `stack.item as? IJetpack` (2026-11-26).
- Swim boost: the Fabric swim speed attribute was Porting Lib's `porting_lib:swim_speed`, which 26.1 doesn't have, so the
  boost silently did nothing. `LivingEntityMixin` scales the swim input in `travelInWater` by `1 + swimModifier` while
  the active jetpack is boosting underwater (checked in game: sprint-swim 8+ blocks vs 5 in 1.5 s, 2026-11-26).

## Trinkets

- `fabric/compat/TrinketsCompat.kt` rewritten for Trinkets Updated 4.0.1+26.1 (Patbox; API package `eu.pb4.trinkets`,
  mod id `trinkets_updated`, provides `trinkets`), the 26.1 continuation of Trinkets (maven.nucleoid.xyz, compileOnly,
  optional). Equipped stacks in non-cosmetic slots are flight sources (`TrinketsSource`). (2026-11-24; an earlier note
  here said Trinkets had no 26.1 build: only the original `trinkets` Modrinth project lacks one.)

## Not available (verified blockers)

- The `porting_lib:swim_speed` attribute lookup is kept as upstream; it just finds nothing if no mod registers it.
