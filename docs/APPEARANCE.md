# NPC appearance system

NPC appearance is generated locally and deterministically from the resident's saved appearance seed. The client renders the result with a vanilla-compatible 64×64 player skin plus a small set of client-side 3D layers.

## Current implementation

- Every resident receives a persistent seed, gender, height and personality when first created. Appearance is reconstructed from that seed; the chosen look does not reroll on every render.
- A 64×64 Minecraft player-layout skin is generated locally and registered as a dynamic client texture. Texture caches are bounded to avoid retaining an unbounded number of GPU resources as temporary residents leave loaded areas.
- The generator assigns skin tone, hair colour/style, face shape, eye colour, brow and mouth details, shirt and trouser palettes, outfit accents, headwear and body accessories.
- The wardrobe currently has **64 outfit variants**, **18 hair styles**, **27 headwear variants**, multiple face shapes, five body-width profiles and deterministic body accessories. The existing outfit IDs and appearance seed sequence are stable.
- **0.65.0 adds real 3D footwear** through the client-only `NpcFootwearLayer`. Both shoe groups copy the corresponding animated right/left leg transform, so footwear follows walking, sprinting, sitting, recoil, knockdown and recovery.
- Each resident receives one of five seed-stable shoe styles: everyday sneaker, leather shoe, work boot, high-top or running shoe. Police and tailored outfits use the leather shoe; reflective/workwear outfits 23/52/53/58 use work boots; other residents use a five-way seed-derived style. No appearance rolls or saved IDs were added.
- Footwear geometry includes a raised upper and outsole, plus optional toe cap, three lace bars, high-top ankle collar, loafer strap, running-shoe side stripes and rear heel loop. Optional parts are reset each render to prevent one resident's details from leaking onto another.
- A dedicated 64×64 material atlas uses separate UV islands for the upper, outsole, toe cap, laces, collar, side stripe, strap and heel. Its seed-selected palettes and low-contrast surface pattern stay consistent with each NPC identity. The atlas cache is bounded and releases evicted GPU textures.
- **0.64.0 simplifies live NPC eyes:** each eye on the 8×8 front-face UV is exactly two adjacent pixels, a warm off-white sclera plus one seed-selected iris-colour pixel. The layout is mirrored; no extra random pupil/highlight dots, freckles, moles, nose specks or scattered blush pixels are drawn around the eyes. Brows and mouth retain restrained expression cues; face shapes are unchanged.
- Dossier portraits use the same seed-derived iris colour and matching larger, consistent two-row eye drawing, rather than a separate randomized eye-style algorithm. Random face specks were removed from the portrait too.
- **0.64.0 refines hair texture:** the generated hair atlas has continuous, directional shading rather than random pixel grain. Straight/long hair receives smooth flowing strands, curls use compact colour clumps, braids use diagonal woven ribbons, buns have curved wrap shading, and short crops use angled tufts. The larger dossier portrait gets matching connected highlights. The 18 hairstyle IDs and saved appearance seeds are unchanged.
- **0.64.0 refines clothing surface texture:** a quiet, staggered diagonal weave replaces sparse random fabric speckles.
- Hair is not limited to painted pixels: a separate render layer adds 3D fringes, side locks, long hair, ponytails, buns, curls, braids, bobs and short textured crops. It also renders optional hats, glasses and head-mounted accessories.
- Backpack/messenger bags, ID lanyards, pendant necklaces and wristwatches use separate 3D render layers.
- **0.63.0 adds raised 3D clothing details** over selected outfits. Tailored coats/blazers receive raised lapels, collars, tie, buttons and welt pockets. Zip/fleece/cardigan looks receive a stand collar, raised zipper and patch pockets. Hoodies receive a rear hood shell, front rim, drawstrings and kangaroo pocket. Workwear receives utility pockets, shoulder tabs, a radio/antenna and raised reflective bands. Police uniforms receive epaulettes, collar and front placket.
- The clothing-detail layer samples the NPC's own generated skin texture, preserving that identity's palette. Each detail group copies the animated torso transform and is shown only for its intended outfit family.
- Height and body-width choices are reflected in both entity dimensions and renderer scale. No third-party player skins are downloaded or redistributed.
- Version 0.65.0 changes only client-side geometry/texture rendering and regression validators. It does not change appearance seeds, outfit/face/hair/headwear IDs, NBT, packet layout or network protocol **8**. New layers are registered only on the client.

## Current limitations

This is still a procedural appearance system rather than a full character creator. Raised upper-body clothing details cover selected outfit families; other variants still rely primarily on the generated 2D skin atlas. Footwear is now volumetric on the normal NPC renderer, but the corpse/ragdoll renderer still uses its existing body/skin path and does not yet share the new shoe layer. Hair does not have physics or wind animation, and male/female residents still share the same underlying player model families with cosmetic variation rather than entirely separate anatomy. The client's final visual result must be checked in Minecraft; CI validates source markers, resource integrity, compilation and dedicated-server startup, but cannot detect every UV stretch, z-fighting or mesh intersection.

## Test checklist

1. Spawn a large sample of residents and verify that skin tones, face shapes, two-pixel eye colours, hairstyles, clothes, shoes and accessories remain deterministic after a save/reload.
2. Inspect both two-pixel eyes at close range and at normal camera distance; check every iris colour on light/dark skin. Confirm glasses/headwear layering and compare the live NPC against its dossier portrait.
3. Inspect 3D hair, all 18 hairstyle textures, 27 headwear styles, glasses, backpacks, lanyards, pendants and watches from the front, profile and rear.
4. Inspect all five shoe styles from front, back, inner/outer sides and below. Verify sole contact with the ground, shoe-to-trouser-hem alignment, UV orientation, step/slab interactions and that shoes stay on the correct legs.
5. Check every shoe style on all five body-width profiles through walking, sprinting, bench sitting, smoking gestures, recoil, knockdown and recovery. Confirm police receive leather shoes and workwear receives boots.
6. Inspect the fabric weave and tailored outfits 48/55/60/63 for lapels, tie, buttons and pockets; hoodie outfits 2/31/36/56 for hood shell, drawstrings and kangaroo pocket; workwear 23/52/53/58 for pockets, radio and reflective bands; and police uniforms for epaulettes/collar.
7. Check raised clothing details with all five body-width profiles and both classic/slim arm models. Look for intersections with backpacks, body accessories and the head/neck; verify no geometry floats when NPCs turn or change pose.
8. Check walking, running, bench sitting, smoking, talking gestures, knockdown and recovery. Confirm every optional part is hidden on unrelated outfits and cannot leak from one NPC to the next.
9. Verify male and female NPCs, client rendering on a second multiplayer player and correct appearance after chunk unload/reload.
10. Test dedicated server startup to ensure client-only model and texture classes are not loaded on the server.
