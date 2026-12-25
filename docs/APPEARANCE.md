# NPC appearance system

The current appearance prototype is generated locally from each NPC's saved appearance seed.

## Current implementation

- Every NPC receives a persistent seed and gender when spawned.
- The client creates a 64x64 Minecraft player-layout skin from that seed.
- Skin tone, hair color/style, shirt palette, pants palette, face details and outfit accents are deterministic.
- Generated textures are registered as client-side dynamic textures and cached by seed and gender.
- Height and body-width choices are reflected in both rendering scale and entity dimensions.
- No third-party player skins are downloaded or redistributed.

## Current limitations

This is the first functional appearance layer, not the final character-creator system. Hair is currently painted into the head skin rather than rendered as separate geometry. Gender currently changes a small number of cosmetic choices; dedicated female body geometry, layered hairstyles, more realistic clothing silhouettes, accessories and richer face presets remain future work.

## Test checklist

1. Spawn several NPCs using the universal spawn egg.
2. Confirm different NPCs have different skin, hair and clothing palettes.
3. Confirm an NPC keeps the same appearance after saving and reloading the world.
4. Confirm both male and female NPCs render without missing-texture purple/black squares.
5. Check that tall/wide NPCs have matching collision dimensions and do not sink into or float above the ground.
6. Test dedicated server startup to ensure client-only texture classes are not loaded on the server.
