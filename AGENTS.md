# AGENTS.md — Enhanced Block Entities (Forge 1.12.2)

Guidance for coding agents working on `EnhancedBlockEntities-1.12.2`.

## Build & Toolchain

- **Build system**: Gradle Wrapper (`./gradlew` / `.\gradlew.bat`) + `com.gtnewhorizons.retrofuturagradle` `2.0.6`
- **Gradle runtime JVM**: **JDK 25** (required by RetroFuturaGradle 2.0.6 plugin bytecode, class version 69)
- **Target mod bytecode**: **Java 8** (configured via `java.toolchain` in `build.gradle`; keep all source strictly Java 8 compatible)
- **Mappings**: MCP `stable_39` for Minecraft `1.12.2`
- **Mixin loader**: MixinBooter (`zone.rong:mixinbooter:10.6` compile-time; runtime compatible with MixinBooter 10.x–12.x)
- **Build command**:
  ```bash
  .\gradlew.bat build --no-daemon
  ```
- **Artifacts**: `build/libs/enhanced-block-entities-forge-1.12.2-<version>.jar` (reobfuscated SRG JAR with `mixins.enhancedblockentities.refmap.json`)

## Project Structure

- `foundationgames.enhancedblockentities.EnhancedBlockEntities` — `@Mod` entry point (`clientSideOnly = true`), hooks `TextureStitchEvent.Pre` and `ModelBakeEvent`, manages reload (`ReloadType.WORLD` / `ReloadType.RESOURCES`).
- `foundationgames.enhancedblockentities.EBESetup` & `EnhancedBlockEntityRegistry` — Maps blocks and `TileEntity` classes to `(BlockEntityRenderCondition, BlockEntityRendererOverride)` entries.
- `foundationgames.enhancedblockentities.client.model.*`
  - `EBEModelBakery` — Generates baked models for chests, ender chests, shulker boxes, beds, and signs during `ModelBakeEvent`.
  - `DynamicBakedModel` / `DynamicItemBakedModel` — Selects baked model variants based on block state / tile entity state.
- `foundationgames.enhancedblockentities.client.render.entity.*`
  - `ChestBlockEntityRendererOverride`, `ShulkerBoxBlockEntityRendererOverride`, `BedBlockEntityRendererOverride`
  - `SignBlockEntityRendererOverride` — Handles sign text rendering with:
    - Empty-sign and empty-line skipping
    - Back-face culling using `TileEntityRendererDispatcher.staticPlayerX/Y/Z` and precomputed standing/wall normals
    - Density-aware `smart` distance with hysteresis (`onBeginFrame()` called on `pass == 0` via `TileEntityRendererDispatcher#preDrawBatch`)
- `foundationgames.enhancedblockentities.config.*` — `EBEConfig` (`config/enhanced_bes.properties`), `EBEGuiConfig`, `EBEModGuiFactory`.
- `foundationgames.enhancedblockentities.mixin.*` — 9 client mixins registered in `src/main/resources/mixins.enhancedblockentities.json`:
  - `BlockModelShapesMixin`, `BlockRendererDispatcherMixin`, `BlockShulkerBoxMixin`, `BlockStateContainerStateMixin`
  - `TileEntityChestMixin`, `TileEntityEnderChestMixin`, `TileEntityShulkerBoxMixin` (implement `AppearanceStateHolder` duck interface to switch between baked chunk model and TESR when open)
  - `TileEntityMixin` — Safe `TileEntity#getRenderBoundingBox` (`remap = false`) preventing per-frame NPEs on non-collidable tile entities (signs, banners, etc.) and avoiding redundant `getBlockState` lookups.
  - `TileEntityRendererDispatcherMixin` — Early-cancels skipped TEs at `render(TileEntity, float, int)` `HEAD` (before lightmap/GL calls), dispatches `BlockEntityRendererOverride` in `render(TileEntity, double, double, double, float, int, float)`, and triggers `SignBlockEntityRendererOverride.onBeginFrame()` on `preDrawBatch` when `MinecraftForgeClient.getRenderPass() == 0`.

## Key Invariants & Pitfalls

1. **Forge-added methods need `remap = false`**: `TileEntity#getRenderBoundingBox()` and `TileEntityRendererDispatcher#preDrawBatch()` are Forge patches (not obfuscated in SRG). Always set `remap = false` on their `@Inject` annotations.
2. **Avoid feedback-loop flicker in sign culling**: `SignBlockEntityRendererOverride` must count candidate signs within the fixed `SMART_BASE_DIST` (36 blocks) *independent* of `activeSmartMaxDist`, and only update `activeSmartMaxDist` once per frame on `MinecraftForgeClient.getRenderPass() == 0` with hysteresis. Updating on pass 1 (where no signs render) or counting post-cutoff signs will cause frame-to-frame boundary flicker.
3. **Verify `mixins.enhancedblockentities.refmap.json`** after any mixin edit in `build/tmp/mixins/mixins.enhancedblockentities.refmap.json`.
4. **Early cancellation in `TileEntityRendererDispatcherMixin`**: Only cancel in `render(TileEntity, float, int)` when `destroyStage < 0` so block-breaking crack overlays still render normally.
