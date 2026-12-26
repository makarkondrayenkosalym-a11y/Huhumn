# Huhumn: civilian memory and dialogue

## Interaction

Right-clicking a civilian on the server produces a short chat line attributed to its generated name. The line is selected from the NPC's personality and its relationship state with the interacting player. Dialogue is stored as translation keys with English and Russian language files. Client-side interaction returns immediately so the client does not display a second server-only dialogue.

## Relationship data

Each remembered player has three bounded values:

- Trust: -100 to 100.
- Fear: 0 to 100.
- Encounters: 0 to 999.

Peaceful unarmed conversations increase trust at a personality-dependent rate and reduce fear. A visible vanilla weapon makes the NPC more wary. Direct attacks and player-owned projectile attacks sharply reduce trust and increase fear for the responsible player. Relationship values are updated at most once every 100 game ticks per player; dialogue remains responsive during this short cooldown.

## Persistence and bounds

Records are keyed by player UUID and stored inside the NPC's entity NBT. The insertion-ordered map is capped at 12 entries; refreshing a record moves it to the newest position, so the oldest inactive record is removed first. Read values are clamped to valid ranges to protect saves from unexpected NBT values.

## Why this is intentionally small

The current memory is local to each NPC. It is not a world-wide crime database, does not expose player data to other entities, and does not yet model relationships between NPCs. This provides a compact persistence layer that later systems can extend without requiring an unbounded event log.


## Robbery cooldown (0.7.2)

Each NPC stores the last robbery attempt per remembered player. Both a failed intimidation attempt and a successful handover start a 600-game-tick (30-second) cooldown. The timestamp is saved in entity NBT; older worlds without this field load it as unset and remain compatible.
