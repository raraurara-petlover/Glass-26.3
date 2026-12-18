# Port notes

## What changed
- Registration: DeferredRegister.Blocks/Items (`registerBlock`, `registerSimpleBlockItem`); Block/Item properties need ids.
  `BlockEntityType` is constructed directly (the Builder is gone).
- Block entities: `saveAdditional(ValueOutput)` / `loadAdditional(ValueInput)`, `onDataPacket(Connection, ValueInput)`.
- Resources: `items/*.json` definitions, `recipe/` and `loot_table/` folders, plain-string recipe ingredients,
  `force_translucent` on the glass texture, new `pack.mcmeta` formats.
- GUI: `GuiGraphicsExtractor`, `extractRenderState`, `KeyEvent`/`MouseButtonEvent`, new selection-list API.
- Rendering rewritten for the extract/submit model:
  - `TileEntityGlassRenderer` / `TileEntityGlassTerminalRenderer` build a render state on extract, draw on submit.
  - `GlassPipelines` + `shaders/core/glass_feed.fsh`: custom pipeline sampling a feed texture in screen space.
  - `FeedRenderManager`: runs at RenderFrameEvent.Pre (after the main extract). For each active channel it swaps in a dummy
    camera entity, runs GameRenderer.update/extract/renderLevel into the main target, copies into the feed's target,
    then restores the real camera and extracts again.

## Behaviour change to verify in-game
- `BlockGlass.neighborChanged` (the glass propagation logic): in 26.3 it no longer receives the changed neighbour's
  position (only a nullable redstone `Orientation`). The old signature compiled but silently stopped overriding.
  It now overrides correctly and checks all six neighbours instead of one. Test that glass still lights/unlights
  consistently, including after breaking a block in the middle of a run.

## First in-game run (NeoForge 26.3.0.119)
- The Actions-built jar loaded, registered, and reached the resource reload with no shader/pipeline errors logged.
- Crash found: `Can't find part glass` in `TileEntityGlassRenderer.<init>`. 26.3's end crystal model is nested
  (`outer_glass > inner_glass > cube`, plus `base`) and animated by `EndCrystalModel#setupAnim`. The renderer now uses
  vanilla's `EndCrystalModel` with `submitModel`. The crystal now bobs slightly (vanilla behaviour) and its placement
  offset was computed, not tested; adjust the `translate(0, -0.45, 0)` in `TileEntityGlassRenderer#submit` if needed.

## Second in-game run (Sodium 0.9.4 + Iris 1.12.3)
- Entered a world and placed blocks; the crystal fix held.
- Crash: `Render pass color attachment count must match pipeline color target state count` when drawing the feed.
  The opaque `GlassPipelines.FEED` never declared a colour target (vanilla uses `ColorTargetState.DEFAULT`). Fixed.
  While an Iris shader pack was on, Iris skipped the draw (hiding the bug); turning shaders off exposed it.
- Iris shader packs: Iris swaps the shaders of every pipeline it has no mapping for and skips the draw, so the feed
  cannot render under a shader pack. `IrisCompat` (reflection, no hard dependency) turns the feed off while a pack is
  active. Glass planes still draw. Test the feed with shaders disabled.

## Known gaps / simplifications
1. Oblique near-plane clipping of the feed camera was dropped (26.3 uses reversed-Z; the old math assumes standard depth).
   Geometry between the remote camera and the terminal may show up in the feed.
2. Wireless-order GUI: the rotating 3D preview is a flat 2D plot.
3. Phantom glass overlay is a flat tinted veil, not the tiled block sprite.
4. Chunk-visibility state is no longer snapshotted around the feed pass (the old fields no longer exist), so each active
   feed costs an extra full level extract+render and an extra re-extract of the main frame. Expect an FPS hit.
5. Feed does not render under Iris shader packs (see above).
6. The removed dev harness (`DevAutoTest`) is gone; `/glasstest` still exists with -Dglass.devtest=true.

## Most likely runtime failure points (unverifiable without running the game)
- Shader / pipeline: `glass_feed.fsh` and `GlassPipelines` (bind groups, includes). Errors appear at resource reload.
- Screen-space UV orientation in `glass_feed.fsh` (`gl_FragCoord / ScreenSize`); the image may be vertically flipped.
- `Globals` uniform refresh in `FeedRenderManager.refreshGlobals` (needs the AT on `GameRenderer.globalSettingsUniform`).
- Whether `extract` can be safely re-run twice in one frame.
- The access transformer line, if the field name differs in the final build.
