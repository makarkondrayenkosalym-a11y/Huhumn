# Huhumn quality audit — 0.30.0

**Target:** Minecraft 1.20.1, Forge 47.3.10–47.x, Java 17.

This is a source-level audit backed by automated CI. It is not a proof that every gameplay edge case is bug-free. Dedicated-server startup does not replace a graphical client test.

## Scope checked

- Common entity logic: `HumanNpcEntity`, identity and NBT persistence, relationships, suspicion, crime witnesses, damage/injury/knockdown, police role and follow state.
- Event lifecycle and server initialization: `Huhumn`, living-death handling, server-stop cleanup, entity registration and dedicated-server classloading boundaries.
- AI arbitration: panic, monster/armed-player avoidance, gunfire flight, melee, death shock, follow, knockdown and daily social routines.
- Server systems and packets: career manager, server-authoritative equipment/supplies purchases, street robbery reward table, police dispatch, urban population, optional TaCZ bridge, NPC actions, board refresh, contract accept/cancel and board-data handling.
- Client systems: key mappings, HUD hints, vanilla PlayerModel renderer, procedural skin texture cache, NPC held-item layer, contract board, target dossier, armory and supplies screens.
- Resources and packaging: RU/EN translation parity, spawn egg and city item models, tactical/cigarette/coffee/paper-cup/newspaper icon PNGs, armor UV textures, Forge/Minecraft dependency ranges, Java/Gradle CI and dedicated-server smoke test.
- Civilian appearance: deterministic 32-style wardrobe, headwear/accessory variants, outer skin overlays and dossier outfit labels.
- City supplies: server-whitelisted coffee/newspaper offers, coffee use/effect/by-product, daily newspaper messages, generated models and 32×32 item textures.

## New source changes in 0.30.0 (automated CI passed; client visuals pending)

1. **32-style civilian wardrobe.** Expanded deterministic skin clothing from 16 to 32 hand-authored patterns, including outerwear, knitwear, workwear and delivery uniforms. Added matching jacket/sleeve/trouser outer-layer detail inside the standard 64×64 player skin UV layout.
2. **Headwear/accessories.** Added deterministic caps, beanies, bucket hats, headphones, headbands and flat caps, plus a raised hood treatment for hoodie variants. New cosmetic choices use a separate seed stream so legacy face/hair/body/skin selections remain stable.
3. **Dossier parity.** Added labels for all new outfit IDs so the displayed clothing description corresponds to the generated outfit.
4. **Takeaway coffee.** A 32-tick drink applies Speed I for 25 seconds, consumes one item and produces an empty paper cup. Full inventory safely drops the cup; there is no combat or health bonus.
5. **City newspaper.** A reusable item with a 60-tick cooldown displays one of eight localized fictional city bulletins based on the current Minecraft day.
6. **Supplies screen.** Added coffee (12 career credits) and newspaper (5 career credits) alongside cigarettes. Existing server-authoritative gear purchase handling is reused; protocol remains 5.
7. **Assets/localization.** Added original 32×32 vanilla-style pixel icons and generated item models for coffee, the empty paper cup and newspaper; RU/EN localization has 281 matching keys. Validators require outfit labels, all 16 daily headline/story strings, models and 32×32 icons.
8. GitHub Actions run #365 (`51909735437`) for source commit `463f7e9e13e4401539657ad25cbf467d85be8650` passed both validators, Java 17 `gradle clean build`, dedicated Forge server startup smoke-test and artifact upload.

## Patch changes in 0.29.1 (automated CI passed; client visuals pending)

1. **Server-authoritative particles.** Player cigarette smoke is emitted through `ServerLevel.sendParticles` only. The client-local duplicate emission was removed, preventing duplicate smoke while synchronizing nearby players.
2. **AI goal arbitration.** Daily destinations remain priority 7, smoking is priority 8, casual random stroll is priority 9, look goals follow. The stroll goal explicitly refuses to start/continue while `isSmoking()` is true.
3. **Regression coverage.** Career validation checks the one-source smoke particle path and the smoking/strolling priority and continuation guard.
4. No packet schema change: protocol remains 5. RU/EN key parity remains 238.
5. GitHub Actions run #363 passed source validators, Java 17 `gradle clean build` and dedicated Forge server smoke-test; see automated verification below.

## New source changes in 0.29.0 (automated CI passed; client visuals pending)

1. **Ambient smoking behaviour.** A stable 14% of non-police civilians occasionally stop for a bounded 120–240 tick idle break, visibly hold the cigarette item and emit smoke particles. The goal yields to damage, panic, combat, following and higher-priority travel.
2. **Equipment/save safety.** The cigarette is a temporary held prop. When entity NBT is written mid-animation, the original main-hand stack is temporarily restored for serialization, then the visual prop resumes. Loading an NPC resets the transient smoking state without migrating older saves.
3. **Player role-play item.** The cigarette is a stackable 32-count item with an original 32×32 icon, a short 80-tick use animation and mouth-level smoke particles. Finishing the use consumes one cigarette and grants no combat, health or movement effect.
4. **Supplies shop.** The Armory links to a separate Supplies screen. A server-whitelisted purchase gives eight cigarettes for 22 career credits; inventory insertion and balance deduction are handled on the server.
5. **Street robbery rewards.** A successful robbery rolls a server-side 40/25/30/5 weighted reward: 6–18 career credits, 1–3 emeralds, common items (bread, apples, iron nuggets, arrows, string, leather or cigarettes), or one gold ingot. Existing robbery chance, cooldown, relationship penalties, witnesses and police consequences are unchanged. Cash enters the persistent career wallet; item overflow drops safely into the world.
6. **Compatibility and protocol.** The existing gear-purchase packet is reused; no new packet was added and protocol remains 5. RU/EN translation parity is 238 keys.
7. GitHub Actions run #358 passed both validators, Java 17 `gradle clean build` and the dedicated Forge server smoke-test. Client rendering and gameplay feel still require manual testing.

## New source changes in 0.27.0 (automated CI passed; in-game pathing pending)

1. **Routine destination schedule.** `NpcRoutine.destinationAt(dayTime)` maps each of six deterministic routines to HOME, WORK or MEETING and respects overnight activity for Night Owl.
2. **Vanilla POI routing.** Persistent civilians find the nearest bed, tagged job-site block or village bell within 48 blocks. Work and meeting POIs can substitute for each other; HOME requires a bed POI. Lookup does not force-load chunks or acquire POI tickets. Recent visits and retries are throttled.
3. **AI arbitration.** The daily destination goal sits below panic, combat, follow and social approach. Ambient passers-by and police are excluded; random strolling remains the active-hours fallback when no suitable POI is found.
4. **Save/network safety.** Destination state is transient and rediscovered after entity reload. No NBT migration, new packet or protocol change was added.
5. GitHub Actions run #350 passed both validators, Java 17 `gradle clean build` and dedicated-server smoke-test; see automated verification below. Actual in-world route testing remains outstanding.

## Changes in 0.26.0


1. **Small-screen target dossier.** Added a compact two-column layout, scissored viewport and mouse-wheel scrolling. Back/Accept controls are resized/repositioned in compact mode. Large-screen layout remains unchanged. This is source-level only until visually tested in Minecraft.
2. **Cross-dimension contract completion.** Completion now matches the active target UUID without comparing the acceptance dimension. New contracts no longer store `ActiveDimension`; the legacy field is cleaned from old career NBT.
3. **Regression coverage.** Career validator now checks target-UUID resolution and compact layout/scroll guards. The localization validator has the new short bonus-label key in its strict required-key set. RU/EN key parity is 190.
4. Initial CI run #346 failed in the strict localization allowlist before compilation. The missing key was added in the validator and the full repository tree restored. Corrected run #348 passed all automated checks and uploaded the verified JAR.

## Issues found and fixed in 0.25.x

1. **Police role after NBT reload.** Applying personality movement attributes on entity load overwrote the officer's boosted movement speed. Role-aware speed selection now preserves police movement speed after reload.
2. **Fatal-hit double processing.** A fatal player hit could enter the non-lethal assault path and then the murder path in `LivingDeathEvent`. Fatal hits now skip the non-lethal witness/penalty branch; murder reactions and dispatch are handled once.
3. **Runtime caches.** Police dispatch, board refresh and optional TaCZ shooter cooldown maps now have strict access-order LRU caps and are cleared when the server stops. The procedural skin cache is bounded at 512 textures and releases evicted textures.
4. **Packet rate limits.** NPC action packets have a server-side six-tick cooldown. Contract acceptance/cancellation share a player-persistent five-tick limiter. The board refresh has its own cooldown.
5. **Contract board refresh.** The client retains the last server-confirmed board while refresh is rate-limited, clears it on logout, and restores the active-contract cancel control when reopening from cached data.
6. **AI arbitration.** PanicGoal cannot start or continue while KnockdownGoal owns movement, preventing two same-priority goals from competing during a fall.
7. **Compatibility metadata.** The mod now declares only Minecraft 1.20.1 and Forge 47.3.10–47.x, matching the configured build/test target.

## Automated verification

- GitHub Actions run **#365** (`51909735437`) for source commit `463f7e9e13e4401539657ad25cbf467d85be8650`: **success**.
- Localization validator: **281** matching RU/EN keys; checks 32 outfit labels, city item translations, eight newspaper headlines/stories, new generated item models and 32×32 icons.
- Career/runtime regression validator: six unique network IDs (protocol 5), persistent suspicion, six deterministic routines, bounded daily POI destinations, cross-dimension UUID completion, responsive dossier scroll, XP ranks, tactical armory, server-authoritative cigarette/coffee/newspaper purchases, 32-style civilian wardrobe and headwear, coffee use/cup output, daily newspaper and existing smoking/robbery/AI safeguards.
- Java 17 `gradle --no-daemon clean build`: passed.
- Dedicated Forge server smoke-test: passed; server reached the ready state.
- Artifact ID `17897337342`; `huhumn-0.30.0.jar`, 205,162 bytes; SHA-256 `8b8e113c30836067c4db410e1c49c8ce902567eb6d4beff2921d977252dc1b50`.
- The build verifies compilation, packaging and dedicated-server loading only. Client-side skin UVs, actual hat/jacket appearance, small-screen supplies layout, coffee drinking/cup output, newspaper UI text, save/reload appearance stability and multiplayer still require manual in-game testing.

## Remaining verification boundary

Not yet manually verified in a graphical Minecraft client: 32-style outfit/hat rendering on Alex and Steve arms, jacket/hood/outer-layer UV alignment, dossier outfit consistency, supplies screen at small resolutions, coffee animation and cup output, daily newspaper messages, save/reload appearance stability, HUD, contract board/dossier at small resolutions, multiplayer gameplay, or actual TaCZ/Visceral runtime interaction. The dedicated-server smoke test proves that Forge can load the mod on a server; it does not prove those client/gameplay behaviours.

## Next manual test checklist

| Area | Test | Expected result |
|---|---|---|
| Appearance | Spawn 10–20 NPCs, save and reload | Stable identities, correct skins and no missing textures |
| Wardrobe | Spawn 20–30 civilians with different seeds; inspect 32 outfits and headwear on Alex/Steve | Stable seed-based clothing, aligned overlays, no missing/black/pink textures, dossier labels match |
| City items | Buy coffee and newspaper; drink/read; fill inventory before drinking | Speed I lasts 25 seconds, one cup is produced or dropped safely, newspaper prints the day's localized bulletin |
| UI | Open board/dossier and Supplies at normal and small GUI scale | Text fits; buttons remain reachable; no overlap |
| Board cache | Refresh repeatedly during cooldown, close/reopen, then logout | Last confirmed data remains usable; cache clears after logout |
| Contract | Accept, complete, cancel, die, reload | One active contract; rewards and records remain server-authoritative |
| Police | Dispatch officers, save and reload | Officers retain uniform, role and boosted movement |
| Fatality | Kill an NPC with nearby witnesses | One murder response per witness; no duplicate assault penalty/message |
| AI | Knock down a panicking NPC | Knockdown owns movement until recovery; panic resumes only afterwards |
| Network | Two players spam action/contract packets | Server remains authoritative; packet cooldowns limit repeated actions |
| Daily POI routes | Spawn persistent NPCs near beds, job sites and bells; advance through all six schedules | NPCs choose the expected destination, do not claim POI tickets or load chunks, and stop/repath safely when destinations are blocked or absent |
| Compatibility | Dedicated server + client; optional TaCZ and Visceral | No client-class loading on server; mods coexist without replacing the normal death/ragdoll pipeline |

---

# Historical quality audit and roadmap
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
| Ambient lifestyle | Spawn 20 persistent NPCs in a populated area and observe over several game minutes | A minority occasionally pauses with a cigarette; the original held item returns; combat/flee/follow interrupts smoking |
| NPC save safety | Save/reload while a smoker has the cigarette in hand | The NPC keeps its original main-hand item; the cosmetic smoking state resets cleanly |
| Player supplies | Buy an eight-cigarette pack, use one, inspect balance/inventory | 22 credits are charged once; 80-tick use emits smoke and consumes exactly one item; no gameplay stats change |
| Robbery rewards | Observe many successful rolls and test a full inventory | Rewards follow the 40/25/30/5 table; cash syncs to career balance; item rewards drop on full inventory; witness/cooldown behavior remains |

## Known verification boundary

The current review is based on repository source and GitHub Actions logs. A dedicated-server smoke-test has passed in CI, but no live graphical Minecraft client session or manual multiplayer session has been run. Visual quality, pathfinding feel, low-resolution UI layout, large-group tick performance, and runtime TaCZ/Visceral interaction remain unverified until the manual matrix is exercised.
