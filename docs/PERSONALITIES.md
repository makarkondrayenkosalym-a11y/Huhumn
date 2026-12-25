# NPC Personalities

The current personality layer adds six deterministic archetypes to each generated NPC:

| Personality | Everyday movement | Threat response |
|---|---:|---|
| Calm | Slow, steady | Holds position |
| Friendly | Moderate | Avoids hostile monsters and visibly armed players |
| Nervous | Brisk | Avoids hostile monsters and visibly armed players |
| Bold | Brisk | Holds position |
| Lazy | Slow | Holds position |
| Curious | Moderate-brisk | Avoids hostile monsters and visibly armed players |

## Persistence and synchronization

- Personality is selected once on the server when a new NPC is created.
- The personality ID is stored in entity NBT under `Personality`.
- The ID is synchronized through the entity data accessor so client-side displays can use it later.
- Older NPC saves without the field keep the default Calm personality.
- Unknown IDs are safely wrapped into the known enum range.
- Each NPC receives a generated first and last name derived from its appearance seed and gender. The name therefore stays stable after a world reload.

## Behaviour implemented

- Friendly, Nervous, and Curious NPCs use the built-in avoidance goal against hostile `Monster` entities.
- Those same personalities try to avoid nearby players visibly holding a sword, axe, bow, crossbow, or trident.
- Every NPC has a panic goal that can make it flee after taking damage.
- Personality-specific movement speed is applied on the server and restored from saved personality data.

## Current implementation boundary

This is an initial threat-response layer, not a complete crime or combat system. NPCs do not yet recognize firearms, call for help, remember attackers, fight back, use cover, or run on daily schedules. The armed-player cue checks held vanilla weapon types only. These behaviours still require in-game client/server regression testing.

## Manual regression checklist

1. Spawn several NPCs and confirm their movement speeds are not identical.
2. Spawn a hostile monster near a Nervous/Friendly/Curious NPC and observe whether it attempts to escape.
3. Repeat with Calm/Bold/Lazy NPCs and confirm they do not use the monster-avoidance goal.
4. Equip a sword, bow, or axe and approach a Friendly/Nervous/Curious NPC; confirm it attempts to create distance.
5. Approach a Calm/Bold/Lazy NPC with the same weapon; confirm it does not use the armed-player avoidance goal.
6. Hit an NPC and observe whether it panics and flees.
7. Save and reload the world; each NPC should retain its name, appearance, personality, and movement speed.
8. Join a dedicated server with a client; verify no client-only classes are loaded by entity logic.
9. Test crowded areas to ensure avoidance does not cause persistent path recalculation or server tick spikes.
