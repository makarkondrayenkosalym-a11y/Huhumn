# NPC Personalities

The current personality layer adds six deterministic archetypes to each generated NPC:

| Personality | Everyday movement | Threat response |
|---|---:|---|
| Calm | Slow, steady | Holds position |
| Friendly | Moderate | Avoids hostile monsters |
| Nervous | Brisk | Avoids hostile monsters |
| Bold | Brisk | Holds position |
| Lazy | Slow | Holds position |
| Curious | Moderate-brisk | Avoids hostile monsters |

## Persistence and synchronization

- Personality is selected once on the server when a new NPC is created.
- The personality ID is stored in entity NBT under `Personality`.
- The ID is synchronized through the entity data accessor so client-side displays can use it later.
- Older NPC saves without the field keep the default Calm personality.
- Unknown IDs are safely wrapped into the known enum range.

## Current implementation boundary

The current threat response is intentionally small: selected archetypes use Minecraft's built-in entity avoidance goal against hostile `Monster` entities. The current layer also makes Friendly, Nervous, and Curious NPCs avoid players who visibly hold a sword, axe, bow, crossbow, or trident. This is a basic threat cue only: it does not yet include aiming, gun recognition, calling for help, fighting, dialogue, schedules, or social memory. Those systems should be layered on after the basic behaviour has been tested in a real client/server world.

## Manual regression checklist

1. Spawn several NPCs and confirm their movement speeds are not identical.
2. Spawn a hostile monster near a Nervous/Friendly/Curious NPC and observe whether it attempts to escape.
3. Repeat with Calm/Bold/Lazy NPCs and confirm they do not use the avoidance goal.
4. Save and reload the world; each NPC should retain its personality and movement speed.
5. Join a dedicated server with a client; verify no client-only classes are loaded by the entity logic.
6. Test crowded areas to ensure avoidance does not cause persistent path recalculation or server tick spikes.
\n\n## Generated names\n\n- Every newly spawned NPC receives a first and last name from a small civilian name pool.\n- Name selection is deterministic from the NPC appearance seed and gender, so it remains stable when the world is reloaded.\n- Names use Minecraft's normal custom-name persistence and synchronization.\n