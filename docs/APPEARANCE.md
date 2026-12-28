# NPC appearance system

NPC appearance is generated locally and deterministically from the resident's saved appearance seed. The client renders the result with a vanilla-compatible 64×64 player skin plus a small set of client-side 3D layers.

## Current implementation

- Every resident receives a persistent seed, gender, height and personality when first created. Appearance is reconstructed from that seed; the chosen look does not reroll on every render.
- A 64×64 Minecraft player-layout skin is generated locally and registered as a dynamic client texture. Texture caches are bounded to avoid retaining an unbounded number of GPU resources as temporary residents leave loaded areas.
- The generator assigns skin tone, hair colour/style, face shape, eye colour, brow and mouth details, shirt and trouser palettes, outfit accents, headwear and body accessories.
- The wardrobe currently has **64 outfit variants**, **18 hair styles**, **27 headwear variants**, multiple face shapes, five body-width profiles and deterministic body accessories. The existing outfit IDs and appearance seed sequence are stable.
- Hair is not limited to painted pixels: a separate render layer adds 3D fringes, side locks, long hair, ponytails, buns, curls, braids, bobs and short textured crops. It also renders the optional hats, glasses and head-mounted accessories.
- Backpack/messenger bags, ID lanyards, pendant necklaces and wristwatches use separate 3D render layers.
- **0.63.0 adds raised 3D clothing details** over selected outfits. Tailored coats and blazers receive raised lapels, collars, tie, buttons and welt pockets. Zip/fleece/cardigan looks receive a stand collar, raised zipper and patch pockets. Hoodies receive a rear hood shell, front rim, drawstrings and kangaroo pocket. Workwear receives utility pockets, shoulder tabs, a radio/antenna and raised reflective bands. Police uniforms receive epaulettes, collar and front placket.
- The clothing-detail layer samples the NPC's own generated skin texture, preserving that identity's palette. Each detail group copies the animated torso transform and is shown only for its intended outfit family.
- Height and body-width choices are reflected in both entity dimensions and renderer scale. No third-party player skins are downloaded or redistributed.

## Current limitations

This is still a procedural appearance system rather than a full character creator. The new raised outfit details cover selected upper-body families; most ordinary outfit variants still rely primarily on the detailed 2D skin atlas. Shoes do not yet have a large library of independent 3D models. Hair does not have physics or wind animation, and male/female residents still share the same underlying player model families with cosmetic variation rather than entirely separate anatomy. The client's final visual result must be checked in Minecraft; CI validates source markers, resource integrity, compilation and dedicated-server startup, but cannot detect every UV stretch, z-fighting or mesh intersection.

## Test checklist

1. Spawn a large sample of residents and verify that skin tones, face shapes, eye colours, hairstyles, clothes and accessories remain deterministic after a save/reload.
2. Inspect 3D hair, 27 headwear styles, glasses, backpacks, lanyards, pendants and watches from the front, profile and rear.
3. Inspect tailored outfits 48/55/60/63 for lapels, tie, buttons and pockets; hoodie outfits 2/31/36/56 for hood shell, drawstrings and kangaroo pocket; workwear 23/52/53/58 for pockets, radio and reflective bands; and police uniforms for epaulettes/collar.
4. Check the raised clothing details with all five body-width profiles and both classic/slim arm models. Look for intersections with backpacks, body accessories and the head/neck; verify no geometry floats when NPCs turn or change pose.
5. Check walking, running, bench sitting, smoking, talking gestures, knockdown and recovery. Confirm every optional part is hidden on unrelated outfits and cannot leak from one NPC to the next.
6. Verify male and female NPCs, client rendering on a second multiplayer player and correct appearance after chunk unload/reload.
7. Test dedicated server startup to ensure client-only model and texture classes are not loaded on the server.
