# Huhumn quality audit and roadmap

Target: Minecraft 1.20.1, Forge 47.3.10+, Java 17.

This document separates source-level review, automated build checks, and in-game verification. A successful CI build proves compilation and packaging only; it does not prove that rendering, AI, persistence, or multiplayer behaviour is correct in a running game.

## Audit findings

### Implemented in the current 0.10.0 work
- Added a server-side ambient population manager for Overworld built-up areas. It checks players on staggered intervals, attempts only a few candidates per check, and never force-loads chunks.
- Candidate spawn positions require a sturdy floor, two clear blocks, sufficient light, sky access, and no nearby resident; built-up detection uses nearby constructed blocks rather than beds.
- A configurable local population cap prevents uncontrolled crowd growth. Ambient NPCs are marked in NBT and are removed after players leave the area; manually spawned NPCs retain their existing persistent behaviour.
- The system has no bed ownership, home assignment or village-profession dependency.

### Implemented in the current 0.9.2 work
- Death witnesses can react to the victim without automatically identifying an attacker hidden from their view; persistent killer memory and retaliation are recorded only when the witness has line of sight to the attacker.
- Witnesses to assaults and robberies now need line of sight to both the player and the civilian being threatened.
- NPC-to-NPC familiarity increases only when both residents can see each other, avoiding false social bonds through walls.
- Five deterministic body-width presets now drive both the rendered player model and its entity dimensions. Width variation is intentionally restrained to preserve the vanilla player silhouette.
- Persisted height values are checked for finiteness and clamped to a safe range when loading NBT.

### Implemented in the current 0.9.1 work
- Fatality witnesses can speak one of four localized lines: grief for a familiar resident, accusation, panic or shock. The death event caps chat speakers at two per incident.
- Every witness who sees a player-caused death remembers the specific victim by name, sharply reduces trust and raises fear. That memory is bounded by the existing 12-player map, saved in NBT and mentioned during later conversations for up to three in-game days.
- Acquaintances persist the deceased NPC's name alongside their grief; sufficiently strong grief can be mentioned during later dialogue and fades with the existing decay.

### Implemented in the current 0.9.0 work
- Heavy damage can start a 34–58 tick knockdown; sprinting, airborne and axe strikes raise the chance. The state is synchronized and persisted in NBT.
- A top-priority goal suppresses movement, jumping and combat while down. The entity remains the same living mob and recovers into its previous AI state after the timer expires.
- The model uses a restrained prone pose based on the vanilla swimming pose; outer skin overlays are copied after custom animation so sleeves, jacket, hat and pants stay aligned.
- No custom death event or early entity removal was introduced; Visceral compatibility still needs in-game validation with both mods installed.

### Implemented in the current 0.8.8 work
- Expanded cinematic crowd response to up to three additional local responders. Intervention odds vary by personality and increase when the witness knows the victim; frightened civilians continue to prefer escape.
- Death scenes use the same three-responder cap.
- Added synchronized hit direction and impact strength, which drive directional torso/head twist and stronger recoil on heavier hits.

### Implemented in the current 0.8.9 work
- Replaced the active civilian renderer/model with vanilla `PlayerModel`, including its standard overlay geometry for hat, jacket, sleeves and pants. A deterministic mix selects classic Steve or slim Alex arm geometry for each NPC.
- Removed the custom 3D hair layer from the active renderer; cosmetic variety is expressed in vanilla 64×64 skin UVs and outer layers.
- Kept vanilla player width/proportions and narrowed height variation to a subtle range.
- Raised the minimum Forge target to 47.3.10 for the 1.20.1 Visceral release. There is no hard Visceral dependency or custom death replacement; the actual integration still requires an in-game check with both mods.

### Implemented in the current 0.8.7 work
- Added a server-side `LivingDeathEvent` handler for nearby civilian deaths. Only living Huhumn civilians with line of sight are considered.
- Acquaintances retain a bounded grief value for the deceased NPC in their existing social-memory NBT; it naturally decays over in-game days and old saves default safely.
- Nervous and Friendly witnesses sprint away; other personalities briefly stop and look toward the death location; Bold civilians can join the attacker's fight.
- Death reactions use a separate AI priority and retain the local two-responder cap. A fatal hit does not interrupt an already-running witness combat response.

### Implemented in the current 0.8.6 work
- Added a fourth, server-validated follow action. A civilian can accompany a player for up to two minutes after prior interaction and a personality-specific trust threshold; high fear prevents acceptance.
- Repeated follow input dismisses the civilian. A busy or distrustful NPC gives localized feedback.
- Follow state is saved in NBT with an expiry tick and distance limit. The follow goal yields to retaliation, active threats and witness escape.
- The action appears in the compact corner hints and in Minecraft Controls; the packet protocol was bumped to prevent mismatched-client enum decoding.

### Fixed in the 0.8.5 work
- Replaced the framed interaction panel with three small text-only hints in the upper-left corner. No background, panel, nameplate or centre-screen prompt is drawn.
- Added sprint flags, faster navigation multipliers and a visible run pose for panic/avoidance flight; witnesses also make a longer, faster escape.
- Updated Russian and English action wording to use neutral contextual descriptions rather than the sample action labels.

### Fixed in the 0.8.4 work
- Tightened goal arbitration: monster-avoidance and armed-player-avoidance goals now stop while a civilian is actively retaliating; social-approach goals also yield while the NPC has a combat target.
- Added seven-in-game-day acquaintance expiry, so stale NPC UUIDs no longer occupy the bounded contact list forever.

### Fixed in the 0.8.3 work
- Client interaction key clicks are drained even when no world is loaded, so title-screen or disconnect-time presses cannot be replayed as Talk, Provoke or Rob actions after joining.

### Fixed in the 0.8.2 work
- Replaced the unbounded procedural skin texture cache with a 512-entry least-recently-used cache. Evicted dynamic textures are released through Minecraft's texture manager, preventing indefinite GPU texture retention as unique NPCs are encountered.

### Fixed in the 0.8.1 work
- Fixed the RGBA drawing overload used by the new procedural facial details. The first 0.8.1 CI attempt exposed 18 Java type errors; the follow-up change adds an integer-colour rectangle helper.
- Fixed failed robbery handling: it no longer calls the general Provoke action after already applying robbery penalties. This avoids applying trust/fear changes twice, sending a second message, and notifying witnesses twice.
- Facial expressions and clothing motifs remain deterministic from the existing appearance seed; no external assets or dependencies were added.

### Confirmed source-level safeguards
- Network actions are sent only to the server and validate sender, spectator state, target entity type, alive state, six-block distance, and line of sight.
- Player and acquaintance memories are bounded and serialized in entity NBT.
- Robbery cooldown is per NPC/player memory and serialized; old saves default the new field safely.
- Witness scans occur only on crime events, not every tick; local intervention is capped to three additional responders and varies by personality/familiarity.
- Social scans are staggered and limited to a small number of nearby acquaintances.
- Client rendering and key mappings are registered on the client event bus; common mod initialization does not directly reference client renderer classes.

## Remaining work, prioritized

### P0 — Release confidence
1. Keep clean CI builds for 0.8.2 and 0.8.3 and inspect their resulting JAR metadata/resources.
2. Run a client smoke test: spawn egg, name/skin/hair/clothing, face variants, HUD, all three keybind actions, melee telegraph and hit reaction.
3. Run save/reload tests for identity, appearance, trust/fear, acquaintance memory, and robbery cooldown.
4. Start a dedicated Forge server and connect a client; verify no dedicated-server classloading errors and that all actions remain server-authoritative.
5. Exercise edge cases: target dies or unloads between key press and packet handling, player changes dimension, inventory is full during robbery, and NPC is in water or behind obstacles.

### P1 — Behaviour and correctness
1. Add automated tests for bounded NBT memory loading, old-save compatibility, cooldown math, and personality selection.
2. Improve robbery balance and feedback: distinguish intimidation outcomes without duplicating penalties; consider a configurable reward and cooldown.
3. Validate AI goal arbitration in-game under simultaneous panic, monster avoidance, armed-player avoidance, witness flight, social approach, and retaliation; source guards now prevent the main avoidance/retaliation conflicts.
4. Improve social memory cleanup for dead/unloaded acquaintances and prevent repetitive approach loops.
5. Add in-game population tuning and performance testing across different city-building palettes and multiplayer player densities.

### P2 — Visual polish
1. Verify every generated skin UV face in-game, especially left/right limbs, head sides, hat overlay and hair layer.
2. Add more 3D hairstyles and optional hats/accessories without texture overlap.
3. Improve facial readability and add subtle, state-driven expressions only after verifying current pixel placement.
4. Add combat anticipation, recoil, stagger and recovery animation layers without breaking vanilla walk/attack poses.
5. Add optional clothing palettes by biome/occupation once the base skin layout is verified.

### P3 — Larger gameplay systems
1. City routines: preferred hangouts, workplace routes and time-of-day activity, without forced bed ownership.
2. Named relationships, friendships, rivalries and family links with bounded persistent data.
3. Expanded dialogue choices and consequences, with localization coverage.
4. Crime escalation: witness reports, local alertness and cooldown-based memory decay.
5. Optional configuration for civilian density, aggression, memory limits and interaction rewards.

## Manual test matrix

| Population | Enter a lit city build with the default config | Passers-by appear over time; the local NPC cap is respected |
| Population | Enter an empty natural forest or field | No ambient crowd appears |
| Population | Disable urban_population.enabled | Automatic population stops; spawn-egg NPCs still work |
| Population | Leave an area so no player is within despawn_distance | Ambient passers-by are cleaned up; hand-placed NPCs remain |

| Area | Test | Expected result |
|---|---|---|
| Appearance | Spawn 10–20 civilians | Distinct, stable names and appearance; no missing textures |
| Appearance | Save and reload | Same NPC retains seed-derived face, hair and outfit |
| HUD | Aim at NPC at 6 blocks and beyond | Prompt appears only within range and shows actual keybinds |
| Interaction | Talk / Provoke / Rob | Exactly one action and one corresponding response |
| Robbery | Repeat within 30 seconds, then reload | Cooldown blocks repeat and survives reload |
| Combat | Provoke and move behind cover | Wind-up is readable; strike cancels if line of sight/range is lost |
| Combat | Land heavy, sprinting and axe hits | Knockdown chance scales with impact; NPC lies prone, cannot fight, then gets up |
| Combat | Save/reload while NPC is down | Remaining recovery time is retained and NPC returns to normal AI after recovery |
| Witnesses | Kill a familiar civilian near a group | Up to two nearby witnesses speak; familiar NPCs grieve, bold/familiar witnesses accuse and nervous/friendly witnesses flee |
| Witness memory | Speak to a witness after a player-caused death, then reload | They mention the victim by name; trust/fear and the remembered name survive reload |
| Witnesses | Commit crime near a group | Nearby witnesses react; no unlimited group aggro |
| AI | Combine armed player, damage and panic | NPC chooses one coherent movement/combat action |
| Persistence | Save with full memory maps | Memory stays bounded and loads without errors |
| Server | Dedicated server + remote client | Server starts cleanly; interactions work without client classes on server |

## Known verification boundary

The current review is based on repository source and GitHub Actions logs. No live Minecraft client or dedicated-server session has been run as part of this audit. Visual quality, pathfinding feel, tick performance with large civilian groups, and multiplayer runtime compatibility remain unverified until the manual matrix is exercised.
