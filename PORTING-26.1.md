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

## Not available (verified blockers)

- **Trinkets compat** (`fabric/compat/TrinketsCompat.kt`): Trinkets (and Accessories) have no 26.1.2 Fabric build on
  Modrinth (checked 2026-11-24). The file is kept but excluded from compilation, and its registration call is
  commented out. Re-enable both when Trinkets is updated.
- The `porting_lib:swim_speed` attribute lookup is kept as upstream; it just finds nothing if no mod registers it.
