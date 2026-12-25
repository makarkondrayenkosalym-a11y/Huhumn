# NPC personalities and social memory

Huhumn currently gives each civilian one of six persistent personality archetypes.

| Personality | Pace | Threat response | Conversation style |
|---|---:|---|---|
| Calm | Slow, steady | Holds position unless hurt | Polite and restrained |
| Friendly | Moderate | Avoids hostile monsters and visibly armed players | Warm and welcoming |
| Nervous | Brisk | Avoids hostile monsters and visibly armed players | Cautious and hesitant |
| Bold | Brisk | Holds position unless hurt | Direct and confident |
| Lazy | Slow | Holds position unless hurt | Relaxed and unhurried |
| Curious | Moderate-brisk | Avoids hostile monsters and visibly armed players | Asks questions and notices things |

## Identity and persistence

- Personality, gender, height and appearance seed are generated on the server.
- Identity is synchronized to clients and stored in entity NBT.
- Names are deterministically generated from the appearance seed and gender, so an NPC keeps the same name after reloads.
- Personality-specific movement speed is applied on the server and restored from saved data.
- Older NPC saves without a personality field safely use the Calm default.

## Player memory

Each NPC keeps a small, persistent memory for up to 12 player UUIDs. Each record stores:

- **Trust** from -100 to 100. Friendly, Curious and other personalities gain trust at different rates during peaceful conversations.
- **Fear** from 0 to 100. Approaching while visibly armed raises fear; peaceful conversation slowly lowers it.
- **Encounters**, a bounded counter used to distinguish first meetings from later conversations.

The memory is saved with the NPC in NBT. Relationship values change at most once every 100 game ticks (five seconds) per player, preventing rapid right-click spam from farming trust. When the limit is reached, the least recently touched remembered player is evicted. This keeps memory size predictable even in long-running multiplayer worlds.

## Conversation behaviour

Spawned civilians are marked persistent so their identity and relationship records are not lost through ordinary distance-based despawning. Right-clicking an NPC produces a short in-world chat reply from the NPC's generated name. Replies vary by personality, first meeting, trust, fear and whether the player is visibly holding a vanilla sword, axe, bow, crossbow or trident. The 27 dialogue keys are localized in English (`en_us`) and Russian (`ru_ru`); the active Minecraft language selects the text.

Attacking an NPC has a persistent consequence: direct attacks and player-owned projectiles are attributed to the responsible player's UUID. The NPC loses trust and gains fear toward that player. A later conversation can therefore be cold or fearful even after the world is reloaded.

## Threat response currently implemented

- Friendly, Nervous and Curious NPCs use the built-in avoidance goal against hostile Monster entities.
- Those same personalities try to avoid nearby players visibly holding a sword, axe, bow, crossbow or trident. Any personality can also avoid a player whose remembered fear value has reached 55.
- Every NPC has a panic goal that can make it flee after taking damage.
- Player-specific fear and distrust are stored separately from the NPC's general personality.

## Current boundaries

This is a foundation for a larger civilian simulation, not yet a full social AI. NPCs do not yet recognize firearms or tools from other mods, report crimes to guards, call for formal backup, use cover, form deep friendships, converse with each other, coordinate complex tactical group behaviour, run work schedules, trade, or remember crimes and deaths involving other NPCs. Dialogue is currently a contextual chat response rather than a branching dialogue screen. NPCs now keep a separate, bounded acquaintance list for up to eight other civilians. Nearby residents are sampled every five seconds with scans staggered by entity UUID; each scan considers up to three nearest residents and updates both sides of the acquaintance record. Familiarity grows gradually, while a new encounter is counted only after at least 30 seconds apart. These records are saved in entity NBT. This is a first social-memory layer, not yet friendship, conversation or coordinated group behaviour. These behaviours require separate systems and in-game multiplayer testing.

## Regression checklist

1. Spawn different personalities and compare their movement speeds.
2. Check hostile-monster avoidance for Friendly, Nervous and Curious, then compare Calm, Bold and Lazy.
3. Approach with a sword, axe, bow, crossbow or trident and compare their reactions.
4. Right-click repeatedly with no weapon and verify the NPC's greeting changes as trust increases.
5. Approach with a weapon and verify a wary NPC requests that it be lowered.
6. Attack an NPC, reload the world, and verify that the same player still receives a fearful or distrustful response.
7. Interact with more than 12 different players in a test world and verify the memory remains bounded.
8. Save and reload the world; verify name, appearance, personality and player memories persist.
9. Test a dedicated server and a crowded area for missing client classes, pathfinding issues and tick spikes.


## Daily rhythm

Civilian wandering follows personality-specific activity windows. Curious civilians are active earliest and latest (500–13999); Bold civilians remain active later into the day (1000–14499); Friendly and Calm use moderate daytime windows; Nervous and Lazy have shorter windows. During their active window, civilians can wander and turn to look at nearby civilians. Outside it, casual walks stop, but threat reactions, panic and looking around remain available. This is a first schedule layer, not a full bed, work or home system; NPCs do not yet navigate to buildings or claim beds.


## NPC-to-NPC acquaintance memory

- Each civilian stores at most eight acquaintance records, keyed by the other NPC's persistent UUID.
- Server-side scans are staggered by UUID and run once per 100 game ticks, rather than querying the area every tick.
- Each scan considers at most the three nearest eligible civilians within ten blocks.
- Both civilians update their records from the same encounter; UUID ordering prevents duplicate pair processing.
- Familiarity is bounded from 0 to 100 and rises gradually while civilians remain near each other.
- An encounter counter increases only after the pair has been apart for at least 600 game ticks.
- Acquaintance records are saved and restored with the entity. Old saves without this tag remain compatible.
- This memory now drives a restrained social approach behaviour: during their active hours, civilians with sufficient familiarity may occasionally walk toward a remembered resident, with a cooldown to avoid constant repathing. This creates small, emergent gatherings rather than permanent following. It is not yet friendship, NPC-to-NPC dialogue, or coordinated group AI.


## Direct player interactions

When the crosshair is on a civilian within six blocks, a compact HUD panel shows three actions and their current key bindings. The defaults are G (Talk), H (Provoke) and J (Rob); all three can be remapped in Options → Controls under the Huhumn category.

- **Talk** uses the existing personality and relationship dialogue.
- **Provoke** sharply damages trust, raises fear, and makes the civilian retaliate for a short period. Civilians have a small configured melee attack rather than being harmless dummies.
- **Rob** checks the NPC's personality, existing fear and whether the player is visibly armed. A successful intimidation gives 1–3 emeralds and sends the NPC fleeing; refusal angers the NPC and can trigger retaliation.

The client only sends the chosen action and target entity ID. The server verifies that the target is a living Huhumn civilian, is within six blocks, and is visible to the player before performing the action. This prevents a client from interacting with arbitrary distant entities.

## Combat and HUD testing

1. Aim at a civilian from different distances and verify the prompt appears only within six blocks.
2. Change all three key bindings in Controls and verify the displayed hints update immediately.
3. Press each key without looking at an NPC; verify no delayed action occurs when looking at one later.
4. Provoke a civilian and verify it pursues and attacks briefly, then returns to normal behaviour.
5. Attempt robbery with different personalities and armed/unarmed states; verify successful victims flee and failed attempts trigger retaliation.
6. Test on a dedicated server and verify out-of-range or obstructed action packets are ignored.


## Witnesses and local crime response

A civilian who is within 12 blocks of an assault, provocation or robbery and has a clear line of sight to the player can witness the incident. Witnesses update their own persistent player memory: trust decreases and fear rises. Nervous and friendly personalities immediately try to create distance; other personalities remember the threat and can react differently in later encounters. Witness updates reuse the existing bounded player-memory save format, so they survive world save/reload without a second unbounded crime log.

The witness scan is limited to nearby Huhumn civilians and is only triggered by a crime event, not every tick.


## Combat behaviour (0.7.0)

Combat is handled on the server by a dedicated goal with four readable phases:

1. **Approach:** the civilian pursues its current aggressor and periodically refreshes its path instead of rebuilding it every tick.
2. **Wind-up:** when close enough and with a clear line of sight, the NPC stops, looks at the target, plays a short arm-swing telegraph and a light attack cue.
3. **Contact:** after the wind-up, reach and line of sight are checked again. Moving out of range or behind a block cancels the hit.
4. **Recovery:** the NPC waits for a personality-specific cooldown before starting another attack.

Personality changes pursuit speed, wind-up length, attack recovery and cue pitch. Bold civilians are the quickest and most persistent; Lazy civilians are slower and leave a larger gap between attacks. Damage is still applied through Minecraft's normal mob attack path, so armor, shields, difficulty and the target's normal hurt handling remain in effect. The humanoid model layers a short torso/head/arm recoil pose over its current walk or attack animation while hurtTime is active; normal Minecraft hurt tint and knockback remain intact.

Panic no longer fights with an active retaliation state. Civilians without a counterattack decision keep the panic/escape response; Bold civilians are most likely to retaliate after a direct assault, while Calm and Curious civilians may do so occasionally.

### Local group response

Witnesses are processed nearest-first. Nervous and Friendly civilians flee; other personalities remember the player's threat. A local incident can recruit at most two additional Bold responders, and already-engaged civilians count toward that limit. Repeated provoke/robbery events therefore cannot recruit an unlimited crowd into the same fight. The cap is local to the victim's 12-block incident area.

### Combat regression checklist

1. Provoke one NPC and check that it approaches, gives a visible warning swing, then strikes; verify a recovery pause before the next swing.
2. Compare Bold and Lazy civilians: Bold should close distance and attack sooner, while Lazy should pursue more slowly and recover longer.
3. Step out of melee range during the wind-up; the delayed hit must be cancelled.
4. Break line of sight behind a solid block during the wind-up; the delayed hit must be cancelled.
5. Hit a Bold NPC directly; it may counterattack. Hit Nervous/Friendly civilians and verify they still tend to flee.
6. Provoke a civilian while several witnesses are nearby; Nervous/Friendly witnesses should flee and no more than two additional Bold witnesses should join.
7. Trigger repeated provocations in the same group; the number of active Bold responders must remain capped.
8. Test on a dedicated server and in a crowded area; verify no client-only class loading, combat desynchronization or noticeable tick spikes.
