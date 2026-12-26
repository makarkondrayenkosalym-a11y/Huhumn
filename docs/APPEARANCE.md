# NPC appearance system

The current appearance prototype is generated locally from each NPC's saved appearance seed.

## Current implementation

- Every NPC receives a persistent seed, gender, height and personality when it is first created.
- The client creates a 64x64 Minecraft player-layout skin from that seed.
- Skin tone, hair colour/style, shirt palette, pants palette, face details and outfit accents are deterministic.
- Generated skin textures are registered as client-side dynamic textures and cached by seed and gender.
- Hair is no longer only painted onto the head: a separate render layer adds simple 3D caps, fringes, side locks and longer back styles.
- Height and body-width choices are reflected in both rendering scale and entity dimensions.
- No third-party player skins are downloaded or redistributed.

## Current limitations

This is a procedural civilian appearance system, not a full character creator. The 3D hair library currently consists of a small number of reusable shapes; it does not yet include hats, glasses, layered jackets, shoes with unique geometry, detailed facial rigs or animated hair. Gender changes a few cosmetic choices, but does not yet use fully separate body geometry. Skin and clothing palettes are intentionally generated from a curated local palette.

## Test checklist

1. Spawn several NPCs using the universal spawn egg.
2. Confirm different NPCs have different skin, hair and clothing palettes.
3. Confirm an NPC keeps the same appearance after saving and reloading the world.
4. Confirm both male and female NPCs render without missing-texture purple/black squares.
5. Check that tall/wide NPCs have matching collision dimensions and do not sink into or float above the ground.
6. Confirm the 3D hair follows head rotation and does not detach while walking.
7. Test dedicated server startup to ensure client-only texture classes are not loaded on the server.
