# Enhanced Block Entities (Forge 1.12.2)

A client-side **Minecraft Forge 1.12.2** port of [FoundationGames/EnhancedBlockEntities](https://github.com/FoundationGames/EnhancedBlockEntities), requiring **MixinBooter**.

Replaces heavy `TileEntitySpecialRenderer` (TESR) rendering for common block entities with fast baked chunk block models, plus 1.12.2-specific performance fixes for high-density storage halls and shops.

## Features

- **Baked Block Models for Block Entities**: Renders closed **Chests**, **Trapped Chests**, **Ender Chests**, **Shulker Boxes**, **Beds**, and **Signs** directly inside chunk geometry instead of per-frame TESR draw calls, dynamically falling back to TESR only when a container opens.
- **Sign Text Rendering Optimizations**:
  - **Back-face culling**: Skips sign text facing away from the camera.
  - **Empty sign & empty line skipping**: Skips blank signs and empty lines before matrix/font setup.
  - **Hysteresis-stabilized `smart` distance**: Dynamically scales sign text draw distance (`36 → 24 → 18 → 14` blocks) based on unclipped front-facing sign density on render pass 0, preventing boundary flicker.
- **Forge 1.12.2 `TileEntity#getRenderBoundingBox` NPE Storm Fix**:
  - Eliminates per-frame `NullPointerException` throws caused by Forge calling `getCollisionBoundingBox(...).offset(pos)` on non-collidable tile entities (signs, banners, etc.), which severely degrades FPS when `-XX:-OmitStackTraceInFastThrow` is enabled.
- **Early TileEntity Render Cancellation**:
  - Cancels skipped block entities at the entry of `TileEntityRendererDispatcher#render(TileEntity, float, int)` before lightmap lookups and OpenGL lighting calls.
- **In-Game Config GUI**: Configurable via **Mods → Enhanced Block Entities → Config** (`config/enhanced_bes.properties`).

## Requirements

- Minecraft `1.12.2`
- Minecraft Forge `1.12.2`
- [MixinBooter](https://github.com/CleanroomMC/MixinBooter) (10.x / 12.x)
- Client-side only — safe to use on any server.

## Configuration

Config file: `config/enhanced_bes.properties` (also editable in-game via **Mods → Enhanced Block Entities → Config**).

| Property Key | Default | Values / Description |
| :--- | :---: | :--- |
| `render_enhanced_chests` | `true` | Render closed chests, trapped chests, and ender chests as baked block models. |
| `render_enhanced_signs` | `true` | Render sign boards as baked block models (only text uses TESR). |
| `render_enhanced_beds` | `true` | Render beds as baked block models. |
| `render_enhanced_shulker_boxes` | `true` | Render closed shulker boxes as baked block models. |
| `sign_text_rendering` | `smart` | Sign text distance mode: `smart` (density-adaptive 14–36 blocks), `all` (unlimited), `most` (48), `some` (32), `few` (16). |
| `christmas_chests` | `allowed` | Christmas chest texture behavior: `allowed`, `forced`, `disabled`. |
| `experimental_chests` | `true` | Enable enhanced chest rendering optimizations. |
| `chest_ao` / `sign_ao` / `bed_ao` / `shulker_box_ao` | `false` | Toggle ambient occlusion (smooth lighting) on baked models for each block entity type. |

## Building from Source

```bash
./gradlew build
```

Output JAR: `build/libs/enhanced-block-entities-forge-1.12.2-<version>.jar`

> **Note**: RetroFuturaGradle 2.0.6 runs Gradle on **JDK 25** while compiling mod bytecode targeting **Java 8** via Gradle Java Toolchains.

## Compatibility

- Compatible with **OptiFine 1.12.2** (enable VBO + Render Regions; keep Fast Render `OFF`).
- Compatible with **OptiFrames 1.12.2**, **EntityCulling**, **FoamFix**, **SmoothFont**, **Litematica / MaLiLib**.

## Credits

Based on [FoundationGames/EnhancedBlockEntities](https://github.com/FoundationGames/EnhancedBlockEntities), ported and extended for Minecraft Forge 1.12.2.
