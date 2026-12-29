## 0.76.5 — Individualized natural idle weight shift

- Added a slow idle-only weight shift across torso, shoulders, legs and head, with restrained rotations that preserve the existing vanilla gaze direction.
- Derived independent motion phases from each resident's existing appearance seed so crowds do not sway in sync.
- Blended the effect out as walking begins and suppress it during conversations, smoking, sprinting, injury and damage reactions; dedicated seated, surrender and knockdown pose branches remain untouched.
- No new AI goal, recurring scan, ticking task, synchronized entity data, packets, NBT, model geometry, appearance-seed roll or required dependency. Network protocol remains **12**.
- CI verification pending; do not treat 0.76.5 as verified until all validators, Java 17 Gradle build, dedicated-server smoke-test and JAR upload succeed.
- Manual client review remains necessary for idle crowd motion and transitions into/out of action poses.

## 0.76.4 — Natural torso and shoulder follow-through

- Added a client-side upper-body look layer that shares a restrained part of the already-smoothed `netHeadYaw` with the torso and shoulders.
- Kept the head's full vanilla look angle so NPCs continue to meet the looked-at player's or conversation partner's gaze.
- Walking and active conversation subtly strengthen the torso follow-through; body turn and side lean are clamped to small limits.
- Reuses existing LookAtPlayerGoal, conversation partner look control, ambient greeting look control and random idle look; no additional AI scan or tick loop.
- No new synchronized entity fields, packets, NBT, model geometry, appearance seed or required dependency changes. Network protocol remains **12**.
- Verified by GitHub Actions run #582: all validators, Java 17 Gradle build, dedicated-server smoke-test and JAR upload passed. Artifact huhumn-0.76.4.jar SHA-256: 2a4df704f2926f6622d032c43b7c5bfb7ae44c0daf41e63c1c2ca9b857635801.
- Manual client review remains required for visual turn smoothness and all special-pose priorities.

## 0.76.3 — Grounded humanoid stride and synchronized sprint cycle

- Added a dedicated gait layer over the vanilla PlayerModel animation: restrained pelvis bounce, alternating foot clearance, small leg lift and shoulder counter-swing.
- Added head counter-rotation so the NPC's gaze stays steadier while the hips and shoulders move.
- Sprint arm pumping now follows `limbSwing` so the arms stay synchronized with the actual step cycle instead of oscillating independently from world time.
- Preserved the existing injury limp, social gestures, smoking pose, seated pose, surrender, knockdown and damage recoil layers.
- No model geometry, synchronized entity data, packet schema, NBT, identity seed or required dependency changes. Network protocol remains **12**.
- CI verification pending; do not treat 0.76.3 as verified until all validators, Java 17 Gradle build, dedicated-server smoke-test and JAR upload succeed.
- Manual client animation review is still required; dedicated-server smoke-test cannot verify visual gait or foot-ground contact.

## 0.76.2 — Faster, denser City Population Hub arrivals

- Raised fresh-config base cap from 14 to **16** residents per hub, check interval from 240 to **180** ticks, and candidate attempts from 6 to **8**.
- Density 3 now reaches a bounded local cap of **48 NPCs** and up to **16 candidate positions** per check.
- Added a density-based cap allowance, increased density-scaled candidate attempts and shortened the effective hub interval by another 25%; this also improves worlds whose older config values Forge preserves.
- Kept loaded-chunk-only scanning, built-up-area checks, distance and line-of-sight occlusion, resident/monster spacing, global scan cooldown and global successful-spawn cooldown.
- No packet, entity-data, NBT, appearance seed or required dependency changes. Network protocol remains **12**.
- CI verification pending; do not treat 0.76.2 as verified until all validators, Java 17 Gradle build, dedicated-server smoke-test and JAR upload pass.
- Manual review required for old/new configs, population cap, view-hidden spawning and server tick time at high district density.

## 0.76.1 — Natural NPC gait and spawn/render regression checks

- Added a subtle movement layer over the vanilla humanoid animation: body weight transfer, shoulder/hip sway, a steadier head and small foot-impact movement.
- Added deterministic idle breathing with a phase derived from each NPC's existing appearance seed; no new identity or save fields.
- Preserved the existing seated, surrender, knockdown, injury, social-conversation and sprint animation branches.
- Extended regression validation to cover the registered spawn egg, NPC living attributes, client-only renderer, and base/hair/headwear model-layer registration.
- Updated the stale social-life validator's expected version; the earlier CI failure was a validator version mismatch, not a Java compilation or in-game spawn failure.
- Network protocol remains **12**; no NBT, packet layout, required dependency or appearance-seed roll changed.
- CI verification pending; do not treat 0.76.1 as a verified release until all validators, Java 17 Gradle build, dedicated-server smoke-test and JAR upload succeed.
- A real client spawn test and visual gait review remain necessary. A crash report is still needed to diagnose any client-specific crash that persists.

## 0.76.0 — All-side NPC materials and ambient greetings

- Replaced the partial clothing texture finish with a material-aware pass across the torso front/back/sides, both sleeves and outer sleeve layers, and all four trouser-leg UV surfaces.
- Added restrained directional patterns for cotton, denim twill, coated outerwear, knitwear and uniform fabric. The pass preserves the 64×64 player-skin UV layout and identity seed, skips transparent pixels, and does not tint exposed skin or the separate 3D footwear atlas.
- NPCs now occasionally greet or comment on a visible nearby player with a short synchronized bubble above their head. The line reuses existing personality and memory priorities, so suspicion, fear, remembered crimes and outfit disguise can still affect what the resident says.
- Ambient speech is throttled per resident, does not send unsolicited chat, does not create a new saved player-memory entry, and yields to combat, panic, surrender, smoking, bench-resting and resident-to-resident conversations.
- No packet schema, NBT format, required dependency or appearance-seed roll changed. Network protocol remains **12**; old worlds remain compatible.
- CI verification pending; do not treat 0.76.0 as a verified release until all validators, Java 17 Gradle build, dedicated-server smoke-test and JAR upload succeed.
- Manual client verification remains necessary for all UV sides, classic/slim arm models, texture readability and ambient-bubble frequency/placement.

# Changelog

## 0.75.0 — Live street activity and contract complications

- Contract offers now sample up to **12 nearby civilian residents** in a bounded **24-block** local query, producing a quiet, steady or busy street-activity label.
- Added four fixed contract complications: standard, crowded witnesses, watchful target and nearby patrol. The modifier is derived from local crowd, deterministic occupation/personality and tier, then persisted at acceptance.
- Crowded streets expand contract witness-memory search from **64 to 80 blocks** and visible-scene observer radius from **18 to 26 blocks**.
- Watchful targets reduce the allowed suspicion during spyglass stakeout from **35 to 18**.
- Patrol contracts require no police officer within **36 blocks** during extraction instead of 24; security-guard targets receive this modifier.
- Contract board, target dossier and active-contract card display street activity, nearby resident count and the fixed complication.
- Extended the board packet and raised network protocol **11 → 12**. Older active saves without environment tags default to standard conditions; the bounded city query does not load chunks.
- Preserved rank tiers, optional objectives, extraction, clean streak and dense anchor-based population defaults.
- **Verified:** GitHub Actions run **#575** (`52485123104`), tested commit `c227ba1199affef88877cb277a166ec961678d81` — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18129761295`: `huhumn-0.75.0.jar`, **434,013 bytes**, SHA-256 `aa6d8071fa73639c7786ceb79192c5824c20d9a0b9562c070e993b6219687ef0`. ZIP SHA-256 `e3ec154104b44430e83c267ce2c19c385f8d3038dadc6fe4875391d05f113929`.
- Manual checks remain required for live street sampling, each complication, extraction conditions, and compact-screen rendering.


## 0.74.0 — Rank-unlocked contract tiers and bonus objectives

- Added four contract tiers — Street, Professional, Elite and Black — unlocked progressively by the seven existing career ranks. Every second rank opens the next tier; Legend unlocks Black contracts.
- Tier reward multipliers are 100%, 135%, 175% and 225%, with additional XP for higher tiers. Tier selection is stable for each player/target pair at a given career rank, so a board refresh cannot reroll the offer.
- Added three optional objectives: complete the full spyglass stakeout (+25% reward and +15 XP), act during the target's normal active hours (+30% and +20 XP), or earn a Ghost result with no witnesses or alert (+40% and +25 XP).
- Missing an optional objective does not fail the contract or remove its main reward. Challenge success and bonus values are saved server-side and are only paid after safe extraction.
- The contract board and target dossier display contract tier, objective and possible bonus. The active-contract card retains the assigned tier/objective.
- Updated the bounded contract-board packet and raised network protocol from **10** to **11**. Older active contracts without tier/objective NBT fields migrate as legacy jobs without an extra objective.
- Retained 0.73.0 extraction, clean streak, witness grading, rank progression, and dense hub-based population defaults.
- **Verified:** GitHub Actions run **#574** (`52473872707`), tested commit `b1be2e426efa069edf0689c9184a1d80d2f50470` — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18125281351`: `huhumn-0.74.0.jar`, **431,793 bytes**, SHA-256 `ea64d7fae64e9322ed385712f1b15ab1c1be76b355f4455f8c12d4f3b6bfad5a`. ZIP SHA-256 `3397c335b54e0be7d6c90f903308b573554c5d147b287176ce2f761058276609`.
- **Manual gameplay testing remains required:** test all three optional objectives, rank unlocks, objective failure preserving main payout, successful extraction, old-save migration and compact-screen rendering. CI does not simulate a live populated district or render the client UI.

## 0.73.0 — Killer career extraction and denser city districts

- Reworked contracts into a two-stage operation: after the target dies, the contract remains active and the player must extract at least **64 blocks** from the scene within **2,400 ticks (120 seconds)**.
- Safe extraction additionally requires no living police NPC within **24 blocks** of the player. Changing dimension, dying during extraction or letting the deadline expire fails the operation. Pending grade/reward/XP and scene location are persisted on the player's career data.
- Career records and payouts are finalized only after successful extraction. Safe exit grants **35 credits + 15 XP**.
- Added a persistent consecutive Ghost/Clean streak. Every third successful operation grants **75 credits + 25 XP**; Exposed, failed and abandoned contracts reset it. The career board displays the current streak and extraction timer/progress, and XP rank changes trigger a promotion message.
- Contract offers now show the target's daily routine hours alongside the existing dossier/personality information.
- Raised the default city population setting to density **3**. A fresh config provides a local cap of **42 residents**, **56-block** hub radius, **80-tick** hub checks and **12** candidate attempts per check. The global scan cooldown remains **2 ticks**; anchor-only, loaded-chunk-only scanning and no player-centred scanner are preserved.
- Existing Forge config values remain saved. An older `huhumn-common.toml` may retain density 2; set `urban_population.spawn_density=3` to activate dense mode. Existing base-cap 12 then scales to 36, while a fresh default base-cap 14 scales to 42.
- Extended the versioned contract-board data packet with extraction state/countdown and current streak. Network protocol moves from **9** to **10**; both client and server need the same mod version.
- Added matching Russian/English extraction, streak, rank-up and updated contract-board translations. No new required dependencies or game items/blocks were introduced.
- **Verified:** GitHub Actions run **#572** (`52471078455`), final tested source commit `d8d74d2ce91041a9cddfafbd3518ecc5acc71666` — **success**. All seven validators, Java 17 build, dedicated Forge server smoke-test and JAR upload passed.
- Artifact `18123842278`: `huhumn-0.73.0.jar`, **429,167 bytes**, SHA-256 `e9f44388d113f8fae16244784b21eced379c613c6a230d259624136006225fa9`. ZIP SHA-256 `6038d0122b55969c10040fad1c00d047e819356a60cca5bebe44185d2de1679f`.
- **Manual gameplay testing still required:** contract extraction success/failure, police-distance condition, death and dimension transitions, saved career state and streak milestone; verify dense population and server performance in a real city. CI does not simulate a live populated district or render the client UI.

## 0.72.0 — Context-aware small talk and persistent conversation memory

- Added four contextual small-talk categories: local weather (rain, storm or clear), time of day, the resident's existing daily routine (home/work/meeting) and nearby residential street activity (busy/quiet).
- Added independent dialogue for all six existing personalities across each topic, with localized Russian and English text.
- Residents remember the last topic and its context per player. After a later visit, they can make one follow-up line about that topic once, then select a different subject to avoid immediate category repetition.
- Persisted the conversation topic, context and timestamps in the resident's existing player-memory NBT. Old saves safely default missing fields; only allowlisted topic/context values are restored.
- Throttled repeated interactions inside five seconds so rapid clicks do not reroll small-talk topics or repeatedly grant relationship gains.
- The neighborhood activity query runs only when a player talks to a resident, scans a bounded nearby area, and excludes ambient pedestrians and police; no per-tick city scan was added.
- Added 48 matching RU/EN localization keys and expanded the social-life regression validator. No new item/block, required dependency, packet or synchronized entity-data field; network protocol remains **9**.
- **Verified:** GitHub Actions run **#569** (`52468373149`), final tested source commit `4cf1cce98258e9046b4c7f3252a5d5fa4fc9b6be` — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18120909996`: `huhumn-0.72.0.jar`, **425,719 bytes**, SHA-256 `2a48697c51b75057aec6cc0371e06ba7b13c3965bf978050c701d576a8e3a13c`. Artifact ZIP SHA-256 `c7066be5bafc60b3b2a1b39e8910707da8aa351639f62c6f203779216e242ab0`.
- **Manual client review still required:** verify real in-game bubble layout and conversation balance, weather/time/context selection, each personality, follow-up timing and save/reload persistence, RU/EN text and old-world compatibility. CI does not render a graphical client.

## 0.71.0 — Reusable burner phone for contract access

- Added a reusable burner phone. Using it opens the existing server-authoritative contract board from anywhere, reusing the normal rate-limited board request.
- Added the phone to career gear for **120 credits**, with item model, texture, recipe and matching RU/EN name, tooltip and shop description.
- Retained legacy 16px clothing-icon support in resource validation.
- **Verified:** GitHub Actions run **#567** (`52466975237`) — all seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.

## 0.70.0 — Context-aware NPC speech bubbles

- Added a short, localized speech line above a resident when the player interacts with them. The full dialogue is still sent to the interacting player's chat, prefixed with the NPC's name.
- Speech text is synchronized as an entity-data `Component`, so clients render it using their own language. The server keeps a transient 70-tick timer; the bubble clears automatically and is not saved to NPC NBT.
- Added personality-specific short greetings for six resident personalities, with separate first-meeting and returning-player variants.
- Bubble and chat dialogue reuse the existing player-memory priorities: recent murder/witness information, heard or witnessed crimes, suspicion stages, fear, distrust, grief, weapon state and trust.
- Residents can comment on the urban disguise set, mask, gambler hat and city cap. Police-officer and surrender interactions have short overhead lines as well.
- Updated network protocol from **8** to **9** for the synchronized speech-bubble entity data. Client and server must use the same release. No new packet type or required mod dependency was introduced.
- Added **49** matching Russian/English speech and outfit-dialogue localization keys and expanded the social-life regression validator.
- **Verified:** GitHub Actions run **#565** (`52465130178`), source commit `e48d3015f2d712cc5c33fbd5173a9de5e46f2392` — **success**. Translation, PNG, career, crime-case, visual, population and social-life validators passed; Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18120623667`: `huhumn-0.70.0.jar`, **416,011 bytes**, SHA-256 `98ba3e3173c201a85f8b68dd63a3a8a22e938edce793aab6f02559d9d7a39e1b`. Minecraft 1.20.1 / Forge 47.3.10; artifact ZIP SHA-256 `e0106b9295f6fead2dfad084fd2e597e4d7c225ab85b68324171864061ff9155`.
- **Manual client review still required:** overhead text positioning, clipping, view distance and GUI scale; all personality/memory branches; Russian/English display; two-player synchronization; and no bubble persistence after save/reload. CI does not perform graphical client testing.

## 0.69.0 — Undercover gear and richer civilian wardrobes

- Added four seed-stable civilian clothing styles, matching skin/dossier details and raised 3D clothing geometry.
- Added scarf, necktie and bracelet appearance variants and corrected visibility reset of shared wrist model parts so one resident's watch or bracelet does not leak onto the next resident.
- Completed the undercover jacket, cargo trousers and witness-envelope assets/material classes. The envelope works through NPC interaction and can soften a second-hand murder rumour without deleting first-hand recognition.
- **Verified:** GitHub Actions run **#561** (`52463884139`) — successful validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload.

## 0.68.0 — Busier City Population Hub spawning

- Added `urban_population.spawn_density` (default **2**, supported values 1–3) as a multiplier over the existing base population settings. The added key works for existing `huhumn-common.toml` files too: previously saved values remain the base, while the new default density scales their effective limits and rate.
- At density 2, the effective district radius increases from 40 to **48** blocks and the local living-NPC cap increases from 12 to **24**.
- Hub interval decreases from 240 to **120 ticks** (6 seconds before position stagger); candidate street attempts rise from five to **eight**; global successful-spawn cooldown falls from 80 to **40 ticks** (2 seconds).
- First activation after placement is shortened from 200–439 ticks (10–22 seconds) to **100–219 ticks** (5–11 seconds); reactivation also uses a short staggered delay.
- `/huhumn natural status` now displays the effective density multiplier alongside the radius, local cap, hub interval and global cooldowns.
- Kept the expensive global scan gate at two ticks, one resident maximum per scheduled hub check, loaded-chunk-only candidate checks, player-distance and line-of-sight rules, constructed-city requirement, daylight/open-sky check, eight-block NPC spacing, hostile-mob clearance, ambient cleanup and hand-placed NPC persistence. No player-centred scanner or forced chunk loads were added.
- Preserved the existing base config keys, hub block identity, recipes, loot, NPC identity/persistence and network protocol **8**. The increase is backward-compatible with older config files because the new multiplier is applied to their saved base settings.
- **Verified:** GitHub Actions run **#555** (ID `52370818056`), source commit `cc14390c465ff5f38cada854098669bdfac87622` — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18081787802`: `huhumn-0.68.0.jar`, **402,207 bytes**, SHA-256 `94d1f6b9ba6a6016f1516c463754d3d007a78178dcc1186fe045938fbff4bd67`. Minecraft 1.20.1 / Forge 47.3.10; artifact ZIP SHA-256 `7970baa47b6439eb53404429965c76034c1781f987cff874f50258826c7af4b4`.
- **Manual checks still required:** observe population growth over several minutes in an actual city, try density1/3, inspect visibility and multi-hub spacing, and measure tick cost under a crowded district. CI does not simulate a live city population.

## 0.67.0 — Sculpted hairstyles and higher-detail hair materials

- Replaced most of the shared 8×8 hair colour patch with a dedicated 128×128 dynamic atlas. Sixteen 32×32 material panels provide independent directional strand flow for crown, fringe, temples, nape, curls, braids and tied styles.
- Improved the procedural material with connected highlights, layered mid-tones and deeper strand shadows. Curls retain compact clumps, braids have diagonal woven crossings, buns have curved wrap flow, short crops have angled tufts, and long cuts use gently bent parallel strands. No random pixel speckle is added.
- Added a rounded two-stage crown, three separate curved forelocks, upper/lower locks on both temples and three distinct rear/nape locks. Their shapes overlap the head slightly to create a continuous hair silhouette rather than a flat sheet.
- Replaced the old single-cube side tabs with the new sculpted temple locks. Existing ponytail, bun, afro/curl, braid, bob and crop pieces now use separate atlas islands instead of sharing the same small UV area.
- Preserved all 18 saved hairstyle values, the appearance seed order, age tinting, headwear choices and outfit identity. No new appearance rolls, saved IDs, NBT fields, persistence migrations, packet layouts, network protocol changes, required dependencies, items or blocks. Protocol remains **8**.
- **Verified:** GitHub Actions run **#553** (ID `52367561758`), tested main commit `9bbddeedfd1416c53cb97ed70a6fb3aed144a61e` — **success**. All seven regression/resource validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18080906890`: `huhumn-0.67.0.jar`, **401,608 bytes**, SHA-256 `508db4de73032abceaf5a06deb9a0be5d0577c351e35e77d8b3b73e6c15de700`. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual checks still required:** review every hairstyle and hair colour in the actual client from front/profile/rear/above; check temple and nape coverage, crown proportions, clipping with hats/hoods and texture orientation. CI builds the mod and starts a dedicated server but cannot render the client.

## 0.66.0 — 3D footwear on persistent corpses

- Generalized `NpcFootwearLayer` to `NpcFootwearLayer<T extends HumanNpcEntity>`, retaining one implementation for the living NPC renderer and the `HumanCorpseEntity` renderer.
- Attached the existing footwear layer to `HumanCorpseRenderer`, reusing the already-registered client model layer, existing five shoe styles, deterministic outfit/seed selection and bounded material atlas. No second appearance roll or separate corpse texture cache is introduced.
- Both shoes copy their matching parent-model leg transform. On a persistent Huhumn corpse, the same footwear now follows the settled corpse leg pose; on a living resident it continues to follow the normal animated leg pose.
- The corpse inherits its source resident's identity, so the shoe style is preserved across the resident-to-corpse handoff. This change only covers Huhumn's own persistent corpse renderer; Visceral's separately managed ragdoll renderer is not modified.
- No new items, blocks, PNG assets, model-layer IDs, NBT fields, persistence migrations, packet layouts, network protocol changes, required dependencies, appearance rolls or saved appearance IDs. Protocol remains **8**.
- Updated the version assertions in career, population and social-life regression validators for 0.66.0.
- **Verified:** GitHub Actions run **#549** (ID `52358033391`), tested main commit `f327d554fb431f998bd7078b4c2bf8e556d43872` — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18077695127`: `huhumn-0.66.0.jar`, **399,887 bytes**, SHA-256 `9219e620073f8fafec79648d40c2b83abbf09d5366ee85f6317ef5029614bb85`. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual checks still required:** compare the living resident and its corpse in the actual client, ensuring shoe style identity is preserved and both shoe groups align with the corpse's prone legs. CI compiles and starts a dedicated server but cannot render the corpse model.

## 0.65.0 — Seed-stable 3D footwear

- Added a client-only `NpcFootwearLayer` with separate right/left shoe models. Each group copies its corresponding animated `PlayerModel` leg transform, so footwear follows walk/sprint cycles, sitting, recoil, knockdown and recovery.
- Added five seed-stable styles: everyday sneakers, leather shoes, work boots, high-tops and running shoes. Police and tailored outfits receive leather shoes; reflective/workwear families receive work boots; other residents receive one of the five styles from their existing appearance seed.
- Shoes use raised uppers and rubber/leather outsoles, with optional toe caps, three lace bars, a high-top ankle collar, loafer strap, running-shoe side stripes and a rear heel loop. Every optional part is reset before style selection to prevent model-part leakage between residents.
- Added a dedicated 64×64 dynamic footwear atlas with separate UV patches and restrained material grain for upper, sole, toe, laces, collar, stripe and heel details. The footwear atlas has its own bounded LRU texture cache and uses existing seed/outfit values.
- Registered the model layer through client-only render events and attached it to `HumanNpcRenderer`. No new resource PNGs, items, blocks, NBT fields, persistence migrations, packet layouts, network protocol changes, required dependencies, appearance rolls or saved appearance IDs. Protocol remains **8**.
- **Verified:** GitHub Actions run **#545** (ID `52337489721`), source commit `6bbf069bf1d1aa8866c5cf2baa8b70fee6959268` — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18067782174`: `huhumn-0.65.0.jar`, **399,765 bytes**, SHA-256 `a873bc10b7c17565412ad8824f77834a97e2cea23360972427c82abbc95a6908`. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual checks still required:** inspect shoes in the live client for UV orientation, toe/sole proportions, clipping with hems and terrain, and consistency across body widths and all NPC poses. CI compiles and starts a dedicated server but does not render the Minecraft client.

## 0.64.0 — Clean NPC eyes and refined hair/clothing textures

- Replaced the six seed-selected live eye algorithms with a single consistent layout: each eye occupies exactly two pixels on the vanilla 8×8 face UV, one off-white sclera pixel and one seed-selected iris-colour pixel. Both sides use mirrored placement. Removed extra pupil/highlight noise, random freckles/moles, isolated nose marks and scattered blush pixels that made faces look speckled.
- Kept face-shape variants and restrained expression differences. Eyebrows now use a clean two-pixel stroke with only their vertical position changing by expression; the mouth still carries the basic expression.
- Updated dossier portraits to use the same deterministic eye colour and a matching larger two-row eye layout; removed their independent six-style eye algorithms and random face specks.
- Reworked the 64×64 hair texture atlas to use deliberate directional shading: smooth flowing strands for straight/long hair, compact clumps for curls, diagonal ribbons for braids, curved wrapped shading for buns and angled tufts for short crops. Portrait hair now has connected strand highlights rather than sparse decorative dots.
- Replaced clothing's sparse pseudo-random speckles with a subtle staggered diagonal textile weave. The 0.63.0 raised 3D clothing details and all existing wardrobe families remain.
- No appearance-seed order changes, ID changes, new NBT fields, persistence migrations, packet layout changes, protocol changes, required dependencies or new item/block IDs. Network protocol remains **8**.
- **Verified:** GitHub Actions run **#543** (ID `52334642403`), tested commit `41e4e4ed6f6743c251c4b442564737c578164fe8` — **success**. All seven regression/resource validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18065818986`: `huhumn-0.64.0.jar`, **394,654 bytes**, SHA-256 `a7a727350be2a17702bad4de3a2d5292bba7797e50256bd754c78583fea207f8`. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual checks still required:** inspect eye pixels in the live client and compare dossier portraits; test all iris colours, skin tones, hairstyles, accessories and clothing surfaces at near and normal distances. Check the texture result from front/profile/rear and on slim/classic bodies. CI compiles and starts a dedicated server but does not render the client or guarantee freedom from every UV/clipping issue.

## 0.63.0 — Raised 3D outfit details for NPCs

- Added a client-only `NpcOutfitDetailLayer` that builds raised geometry on top of the existing generated player-layout skin. It uses the parent torso transform, so details follow body rotation and movement rather than floating independently.
- Tailored coats/blazers (outfits 48, 55, 60 and 63) gain angled lapels, collar flaps, tie geometry, buttons and welt pockets. Casual zip/fleece/cardigan looks (49, 50, 54, 57, 61 and 62) gain a raised collar, zipper pull and patch pockets.
- Hoodie looks (2, 31, 36 and 56) gain a rear hood shell, front rim, two drawstrings and a raised kangaroo pocket. Workwear looks (23, 52, 53 and 58) gain utility pockets, shoulder tabs, a radio/antenna and raised reflective bands. Police uniforms gain epaulettes, a raised collar and front placket.
- All details use the resident's existing generated skin texture, so the geometry shares that NPC's shirt palette and seed-derived colours. Visibility is explicitly reset for each render to prevent one NPC's coat or hoodie parts from leaking onto the next entity.
- Registered the model layer through the client render events only. No new texture assets, entity fields, appearance rolls, NBT migration, packet changes, network protocol changes, required dependencies or config options. Existing outfit variant IDs, saved seeds and appearance choices are preserved.
- **Verified:** GitHub Actions run **#540** (ID `52328506171`), source commit `51c5bbf128f20e2ae0fc337812fed47c354d8943` — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18065180232`: `huhumn-0.63.0.jar`, **394,955 bytes**, SHA-256 `d20fb77c395a5fedacd56004c30c7c5348fa01492d3fad21b14a1651955cd244`. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual checks still required:** inspect the front/side/back silhouette and UVs for every added detail in a real client; test all body-width types and slim/classic arm models; check overlap with backpacks, lanyards and necklaces; watch idle, walking, sitting, knockdown and multiplayer rendering. CI does not render the client or guarantee freedom from every visual intersection.

## 0.62.0 — Personality-driven resident conversations

- Conversation frequency now reflects the existing resident personality. Per-attempt initiation/acceptance chances: Calm 48%, Friendly 82%, Nervous 30%, Bold 64%, Lazy 24%, Curious 76%. Both the initiator and the potential partner make their own personality roll before a conversation begins.
- The pair's shared personality duration bonus adjusts the existing 100–179 tick base; the resulting conversation is clamped to **70–240 ticks** (about 3.5–12 seconds). Friendly/curious pairs tend to talk longer, while nervous pairs tend to finish sooner; lazy residents engage rarely but can linger once a conversation starts.
- Replaced the single generic conversation cue with personality-flavoured particles: hearts (Friendly), clouds (Nervous), notes (Bold), smoke (Lazy), enchantment glints (Curious) and happy-villager particles (Calm). The lower-UUID resident emits one sparse pair cue for both NPCs.
- Added six distinct, restrained client-side gesture styles: expressive hands, guarded posture, broader gestures, slow movement, curious head tilt and calm nods. The existing synchronized `SOCIAL_TALKING` flag drives the animation.
- Kept the original `NpcPersonality` enum order unchanged so saved ordinals retain their meaning. Network protocol remains **8**; no new NBT fields, config options, required dependencies, packet changes or additional periodic scans.
- **Verified:** GitHub Actions run **#538** (ID `52286779636`), source commit `c46163c6ce395203d92bc868855854682cf14198` — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18046916037`: `huhumn-0.62.0.jar`, **390,433 bytes**, SHA-256 `e443b2d86c87cd12354f8baa9be05c242f363d44e79f8add5c82324061f61435`. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual checks still required:** compare per-personality conversation rates, gesture silhouettes and particle placement in a live client; verify pair duration extremes and interruption behaviour; test dense streets, multiplayer synchronization and chunk reload. CI does not render the client or benchmark real multiplayer behaviour.

## 0.61.0 — Paired resident conversations

- Extended the existing acquaintance system with brief conversations between familiar permanent civilians. The initiator approaches a known nearby resident and both pause face-to-face for 100–179 ticks (about 5–9 seconds).
- Reuses the bounded acquaintance map and existing nearby-resident scan; no second persistent relationship database or recurring world-wide scan was added. The candidate must be a non-police, non-ambient resident with familiarity at least 25, a clear line of sight and no active movement/danger activity. UUID ordering prevents both sides from initiating the same pair simultaneously.
- Added a synchronized `SOCIAL_TALKING` state, a light talking gesture on the NPC model and sparse `HAPPY_VILLAGER` particles above both residents. A completed conversation adds a small familiarity increase to both sides.
- Conversations end on timeout, damage, danger response, combat, knockdown, surrender, follow behaviour, a conflicting idle activity, loss of line of sight or separation. Daily navigation, bench rest, smoking and casual strolls yield while the resident is talking. Conversation links and timers are transient and are not written to NPC save data.
- Network protocol remains **8**. No new items, config options, required dependencies, save migration or packet layout changes.
- **Verified:** GitHub Actions run **#536** (ID `52285427828`), source commit `5dde9e81da5593b1e420dc4ad5e4e7ef12129fcd` — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18045109943`: `huhumn-0.61.0.jar`, **388,586 bytes**, SHA-256 `3af03cc03cda526e935584ef027d217e6cfebe9aefa07cbabed6ea270e25c194`. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual checks still required:** inspect both residents' gestures and particle placement in a live client, verify natural stopping distance and line-of-sight interruptions, test attacks and danger interruptions, watch for overlap in crowded groups, and check multiplayer synchronization plus chunk unload/reload. CI does not render the client or benchmark live crowd behaviour.

## 0.60.0 — Resident bench-rest behaviour

- Added a low-frequency `BenchRestGoal` for permanent civilians. During their active social/meeting period, residents occasionally find and rest on existing Huhumn city benches; ambient passers-by and police are excluded.
- Bench searches use a 10-block radius and already-loaded chunks only. An NPC approaches a free side of the bench after validating floor/headroom and collision, avoids seats already used by another resting resident or player passenger, and also avoids resting near hostile monsters. It chooses among the three nearest available candidates.
- The resident sits for 180–419 ticks with a synchronized player-like seated animation, then stands at the clear approach point. The goal uses randomized cooldown and UUID-based initial staggering to avoid synchronizing scans across a loaded crowd.
- Residents do not become passengers of a disposable seat entity. `BenchResting` and the approach coordinates are saved; on reload, no-gravity and the transient seated state are cleared and the resident is restored on the ground in front of the bench. Player bench interaction now recognises a resting resident as occupying the seat.
- Added `tools/validate_social_life.py` and a dedicated workflow step. Existing career, population and localization checks were updated for the new goal priorities/version. Network protocol remains **8**; no required dependency or config migration was added.
- **Verified:** GitHub Actions run **#534** (ID `52282895269`), tested source commit `bdfc944d2fbae4bb6869c5d39986b4f99ba7ba38` — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.
- Artifact `18044453996`: `huhumn-0.60.0.jar`, **386,202 bytes**, SHA-256 `5e92e9c2e9f4b956a1e22458fe6a5f0c8de5c073af84bdf1eaa8c96f46f6bbdb`. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual checks still required:** verify actual in-game seated alignment, facing variants, seat occupancy, danger interruptions, chunk save/unload/reload during a rest and multiplayer pose synchronization. CI starts a dedicated server but does not render the client or measure multiplayer behaviour.

## 0.59.0 — Less synchronized city-hub retries and admin diagnostics

- Replaced the fixed per-position retry phase with randomized backoff: each hub denied the global district-scan token retries after 20–39 game ticks (`20 + RandomSource.nextInt(20)`). This reduces retry synchronization between nearby hubs without increasing the scan throughput or successful-spawn rate.
- Expanded `/huhumn natural status`: it now reports the enabled state, configured hub radius, per-hub population cap, per-hub check interval, global district-scan cooldown and global successful-spawn cooldown. The new status line is localized in Russian and English.
- Added regression checks for the randomized retry range and status-command wiring; added the status localization key to the localization validator allowlist; updated version expectations in the career and population validators.
- Kept the shared 2-tick district-scan limiter, 80-tick successful-spawn cooldown, local population cap, saved scheduled block ticks, loaded-chunk-only scanning, network protocol **8**, existing packet layout and NPC save data. No new required dependencies or migration steps.
- **Verified:** GitHub Actions run **#529** (ID `52280318606`), tested source commit `09d14e6793cbd477d884842a9ce102cc88f3f78e` — **success**. Translation, PNG, career/suspicion, police casebook, visual/Visceral and population validators passed; Java 17 Gradle build and dedicated Forge server startup smoke-test passed; JAR upload succeeded.
- Artifact `18044301376`: `huhumn-0.59.0.jar`, **377,117 bytes**, SHA-256 `734e2c39242939e32bfd8d72da32700e4973e97c8bc9942392a218ff26fe34c9`. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual checks still required:** verify in-client hub appearance and status lamp, localized admin output, retry fairness/no starvation under many simultaneously loaded hubs, multi-player visibility, chunk unload/reload and real server tick cost. CI smoke-tests dedicated-server startup but does not benchmark multiplayer or render the client.

## 0.58.0 — Bounded district scanning and custom hub artwork

- Added a second, global rate limiter for expensive ambient-population checks. By default, `global_scan_cooldown_ticks=2` permits no more than one district scan every two game ticks (10 per second) per Overworld. The token is claimed before the local NPC query and street-candidate/block-density work, not just before the final spawn.
- The manager returns an explicit `RETRY_SOON` result when another hub owns the scan slot. The hub reschedules a retry after 20–29 ticks using a position-based offset, rather than losing its turn for an entire 240-tick interval or allowing every hub to scan simultaneously.
- Kept the independent successful-spawn cooldown at 80 ticks, the 12-NPC local district cap, the five candidate attempts, the no-force-load guarantee, view/line-of-sight filtering and the vanilla scheduled-block-tick approach. The scan cooldown map is weakly keyed by `ServerLevel` and cleared on server stop.
- Replaced the population hub's flat vanilla material references with five custom 16×16 textures: steel cabinet, blue city-map screen, amber control button, green active indicator and red inactive indicator. Active and paused models use their respective signal textures.
- **Verified:** GitHub Actions run #525 (ID 52277502075), tested source commit `6cdee31aacc6be00d9c05902738fc3c2a939d750` — **success**. Localization, PNG integrity, career/suspicion regression, persistent casebook, headwear/glasses/Visceral, new population validator, Java 17 Gradle build, dedicated Forge server startup and JAR upload all passed.
- Artifact 18042098964: `huhumn-0.58.0.jar`, **376,657 bytes**, SHA-256 `04a04222714deb14fe8bfca2f9bd000171f9e75efa40e7a9213dcc18b72386ee`. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual checks still required:** verify real in-game block appearance, lamp state, 10/s fairness under many simultaneous hubs, multi-player visibility, and actual server tick cost. CI starts a dedicated server but does not benchmark multiplayer performance or render the client.

## 0.57.0 — Scheduled city-population hubs

- Replaced the old player-centred ambient spawner with a craftable City Population Hub block. The first arrival is delayed and staggered by block position; right-click toggles the hub off/on, and the active/inactive models use separate status-light colours.
- Hubs use vanilla scheduled block ticks instead of an always-running block-entity ticker. Scheduled ticks are saved with the world/chunk, so the hub does no repeated scanning while waiting and resumes its interval when the chunk is active again.
- Only a loaded hub can request a spawn. The manager checks for nearby real players first, never requests a missing chunk, and refuses candidate neighbourhood scans when the required surrounding chunks are not already loaded.
- Candidates are selected around the hub, not around the player's current position. NPCs must be at least 22 blocks from every nearby player and within 72 blocks of at least one player. Positions in the forward view are rejected when the ray to the NPC's head is unobstructed; arrivals can occur behind the player or behind buildings.
- Spawn positions require a safe, bright, open street surface, at least 48 nearby constructed blocks by default, no nearby hostile monsters and no other Huhumn NPC within 8 blocks.
- Added a default cap of 12 living Huhumn NPCs per hub district (including hand-placed NPCs), a per-hub 240-tick interval with position-based stagger, and a shared 80-tick cooldown between successful spawns across the dimension. This prevents a cluster of hubs from producing a burst of entities.
- Added `anchor_blocks_enabled=true` to the common config. It enables the hub system but does not create NPCs until a hub block is placed. The previous `enabled` key remains as a deprecated compatibility entry; `/huhumn natural on|off|status` now controls the anchor system for the current server session.
- Existing `AmbientPopulation` NBT and cleanup logic remain: hub-created passers-by are removed after the area is no longer within the configured player range, while spawn-egg NPCs remain persistent. Network protocol remains **8**; no required dependency or NPC save format was added.
- **Verified:** GitHub Actions run #522 (ID 52275098228), tested source commit 437c8355d335b631cc39e972b00e4a4c132adc0b — **success**. Localization, PNG integrity, career/suspicion regression, persistent casebook regression, headwear/glasses/Visceral validation, new population-hub validation, Java 17 Gradle build, dedicated Forge server startup and JAR upload all passed.
- Artifact 18041663627: huhumn-0.57.0.jar, **373,057 bytes**, SHA-256 3785467fc7044b82c52f2ac4543a1d688d46ba15a3ff210dadc97654b1d85605. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual client checks still required:** verify first-arrival delay, third-person/first-person visibility and occlusion, population cap across overlapping hubs and manually placed NPCs, chunk unload/reload scheduling, and live multiplayer tick cost. CI verifies code/build/server startup, not the actual in-game spawn experience.

## 0.56.0 — Three-dimensional resident accessories

- Added NpcBodyAccessoryLayer, a dedicated client model layer for rare civilian personal accessories. The city ID lanyard now uses two raised straps, a metal clip and a separate ID card plate.
- Rebuilt the pendant necklace as two chain sections with a hanger, raised gem and small glint. The wristwatch now has a raised wrist band, case, dial and side crown instead of being only painted pixels.
- Each watch is placed on one seed-selected wrist. The same seed choice is used by the generated skin texture and the contract dossier portrait, so there is no duplicate watch on both hands and the portrait matches the resident.
- Registered the new model layer with the existing classic/slim NPC renderer. The accessory groups copy the animated torso/arm transforms, and visibility is reset for each resident because renderer layers are shared.
- Preserved all accessory IDs, their rare seed rolls, existing identity seeds, network protocol **8**, saved-data formats and required dependencies. No new item or mandatory mod dependency was introduced.
- **Verified:** GitHub Actions run #519 (ID 52271498834), source commit 9bedcc0f7c01c01fa7ba680a9a5b9393fe828146 — **success**. RU/EN localization, PNG integrity, career/suspicion regression, persistent casebook regression, headwear/glasses/Visceral validation, new 3D-accessory regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload all passed.
- Artifact 18038824049: huhumn-0.56.0.jar, **365,062 bytes**, SHA-256 c6c7cfb48c1a288d536a35f987b9dadcc79a47306a834067f44720bad73cfa9b. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual client checks still required:** lanyard/card and pendant shape from multiple angles, watch side/fit on both arm models, clipping during movement and knockdown, dossier/live-skin parity, and actual Visceral ragdoll replacement (one ragdoll, no floating static body fragments). CI does not render the client or confirm the live optional-mod interaction.

## 0.55.0 — Witness testimony, headwear overhaul and Visceral handoff

- Police case files now store up to 12 first-hand witness statements. Each record persists the witness UUID/name, whether that witness actually identified the suspect, an observation-reliability score based on distance and light, and the observation tick. Existing case NBT without the optional Witnesses list loads unchanged.
- `/huhumn cases inspect <id>` now prints the witness count, number of witnesses who identified the suspect, average observation reliability and each witness entry. Repeat entries for the same witness are merged without losing improved certainty/reliability.
- Glasses were rebuilt as a single aligned head assembly: opaque 3D frames plus separate translucent 3D lens planes using the same head transform. Duplicate flat lens pixels were removed so the lenses no longer appear detached from the rims.
- Corrected NPC headwear crowns, bands and brims across beret, fedora, newsboy, ushanka, cowboy, trucker, dock beanie, chef toque, police cap, gambler hat, trilby and bowler. Several crowns had been hidden inside the head; wide-brim designs now use continuous geometry instead of disconnected front/back/side strips. Hair locks are hidden where they would clip through a hat.
- Reworked the player city cap and gambler hat geometry, raised the crowns/peaks, adjusted UV placement and replaced both armor-layer textures. Russian item/dossier text now says `Шляпа картёжника`.
- Added six seed-stable face structures (round, narrow, square, raised cheekbones, broad nose and angular) on top of the original expression set. NPC skin textures and contract dossier portraits share the same face-structure variant. Hair materials now use style-specific strand patterns for ponytail, bun, curls, braids, bob and short crop.
- Added optional Visceral handoff: when Forge mod ID `visceral` is loaded, Huhumn skips its own static body spawn, cancels legacy Huhumn body entities loaded from old saves, and disables the old sanitation-cleanup role for this body path. No new required dependency or network packet was introduced; protocol remains **8**.
- **Verified:** GitHub Actions run #516 (ID `52261379734`), tested source commit `9e2989a096ab5e9b95bfb5b61bf94b9fee9956cd` — success. RU/EN localization, PNG integrity, career/suspicion regression, persistent casebook regression, new headwear/glasses/Visceral regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload all passed.
- Artifact `18036087160`: `huhumn-0.55.0.jar`, **361,392 bytes**, SHA-256 `9ecf1107484c1529b246dc06bbd68955191534f93cdc3f498d2dba975f772370`. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual client checks still required:** glasses alignment at different angles, every headwear style on NPCs, player city cap/gambler hat, dossier-vs-skin face parity and actual Visceral ragdoll replacement. CI does not render the client or confirm the live optional-mod interaction.

## 0.54.0 — Persistent police cases and scene investigation

- Added `CrimeCaseSavedData`, stored in the overworld data store and shared across dimensions. Case IDs, suspect UUIDs, scene coordinates, victim names, witness certainty, evidence flags, officer counts and resolution state persist across server restarts.
- Identified witness reports and anonymous reports now open distinct case files. Anonymous reports never receive a suspect UUID; direct identification stores the actual player's UUID/name. A nearby generated body is recorded as physical scene evidence.
- Police officers dispatched to an anonymous report receive a persistent scene-investigation assignment. They travel to the reported coordinates, pause for a five-second examination, then update the case with scene-search evidence. Assignments survive NPC save/reload.
- An arrest closes only open case files associated with the arrested player's UUID. A player cannot be convicted merely because an anonymous report exists.
- Added administrator commands `/huhumn cases` and `/huhumn cases inspect <id>`. The casebook is bounded to 128 records and preferentially evicts closed files.
- Added matching Russian and English status, evidence, dispatch and casebook messages. Network protocol remains **8**.
- **Verified:** GitHub Actions run #507 (ID `52250535710`), source commit `b4e3486f361543dde6aadf3955243a403c4b4d05` — success. RU/EN localization, PNG integrity, career/suspicion regression, crime-casebook regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload all passed.
- Artifact `18032615415`: `huhumn-0.54.0.jar`, 354,992 bytes, SHA-256 `d652d02cb7ad8b62cdeebed26dde970f0b7acdf1e4131bb8af2610f8474de009`. Minecraft 1.20.1 / Forge 47.3.10.
- **Manual client checks still required:** observe actual officer navigation, examination, case persistence and arrest resolution in a populated city. CI confirms compilation and dedicated-server startup, not the full live crime scenario.

## 0.53.0 — Witness quality, persistent bodies and resident age profiles

- Replaced all-or-nothing sight identification with distance, lighting and shooter-to-victim checks. A full urban mask/hoodie disguise reduces direct identification to a rare close-range chance; mask-only and hoodie-only outfits provide partial concealment. Distinctive city/gambler hats remain memorable.
- Added a persistent prone body entity for deceased Huhumn residents. It keeps the resident's generated identity/skin and selected held items, survives chunk saves, and expires after five in-game minutes if no cleaner reaches it.
- Added corpse discovery AI: residents who encounter a body later react, flee and can make one anonymous police report. A bounded per-body discovery list prevents repeated reactions after reloads.
- Added rare sanitation workers in reflective work vests. They approach bodies, claim one cleanup task at a time, spend five seconds cleaning, and remove the body with a restrained cloud effect.
- Added four seed-stable age profiles and a wider height range. Existing residents migrate from the old near-identical height range; middle-aged and senior residents receive progressively greyer hair in live skins and dossier portraits. Body-width variation is also more visible.
- Expanded death and body-discovery dialogue into multiple Russian/English variants. Preserved network protocol **8** and all existing career packet layouts.
- **Verified:** GitHub Actions run #504 (run ID `52245743936`), tested source commit `36ec9e6473b30fe975a5c1c8e42b375e16c92e91` — success. RU/EN localization, PNG integrity, career/witness/corpse regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload all passed.
- Artifact `18029079083`: `huhumn-0.53.0.jar`, 341,629 bytes, SHA-256 `9cd911c51c465cb42aaecfb991c0364fe0e9c7d6ef828c57ab29defb6c45a7e2`. JAR targets Minecraft 1.20.1 / Forge 47.3.10.
- **Manual client checks still required:** body pose and collision from all angles, corpse persistence after save/reload, worker cleanup timing, and witness chances at varied light and distances. CI confirms build/server startup, not client rendering.

## 0.52.0 — Player streetwear and witness disguise

- Added two player-wearable street items: `urban_mask` in the head slot and `urban_hoodie` in the chest slot. Both use a cosmetic leather-repairable armour material with zero defence, item models, 32×32 pixel-art inventory icons and a 64×32 player armour-layer texture.
- Added both items to the main creative inventory and the server-authoritative career armory. The mask costs 75 credits; the hoodie costs 125 credits. Existing gear purchase validation remains server-side.
- At a civilian death event, a witness only directly identifies the attacking player if the witness can see the victim and attacker and the player is not wearing both disguise pieces. Wearing the complete set suppresses that direct identity handoff. The scene still triggers crowd panic and anonymous police investigation; prior suspicion and memories are not cleared, and gunfire reactions remain active.
- Preserved network protocol **8**, existing packet layouts, NBT fields, player career saves and required dependencies.
- **Verification:** [GitHub Actions run #496](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52145656877), source commit `522f96cc9e3e9a8f55e591c967c72de9a217ce59` — **success**. Passed RU/EN localisation, PNG integrity, career/suspicion regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact `17990827122`: `huhumn-0.52.0.jar`, **325,921 bytes**, SHA-256 `376e514a2638cdac0589410725adfa40f8b34408c1ceb7814536b091d85c798a`.
- **Still needs manual client verification:** inspect the new armour-layer texture on the player from front/back/side views, confirm mask and hoodie correctly occupy the intended slots and do not clip, and play through witnessed/anonymous murder scenarios with full and partial disguise. The CI server smoke-test does not render the client.

## 0.51.0 — Urban clothing, resident accessories and street props

- Extended the deterministic resident wardrobe from 60 to 64 styles with a leather biker jacket, corduroy jacket, hooded winter parka and shirt/waistcoat combination. Added distinct front, back, outer torso, sleeve and trouser pixel details.
- Added three low-frequency personal accessories for residents: ID lanyard with city card, wristwatch with leather/steel strap, and a small pendant necklace. The portrait renderer draws the matching accessory silhouette for the same appearance seed.
- Kept the original appearance choices stable: the new outfit/accessory random rolls are appended after the legacy rolls. Existing body, face, hair, bag, headwear and old outfit decisions are not shifted.
- Added placeable city_fire_hydrant and city_parking_meter blocks with custom models, four horizontal facing states, collision boxes, item models, shaped survival recipes and self-drop loot tables. Added names/messages in both RU and EN and registered both block items in the city creative tab.
- The dossier now names outfit IDs 60–63 and the contract-board packet decoder accepts 0–63. No new packet fields or wire-format changes; protocol stays **8**. No mandatory dependencies or new saved-data fields.
- **Verification:** [GitHub Actions run #492](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52116021655), code/validator commits 9e16f8d2985508e4493be2c0a507b5d627e53086, 43833fc91064e9e9e01f5e5d27e78397e6a0742f and 7ed4092db19976600e93d832d2dfaa51c1cef55f — **success**. Passed 416 RU/EN localisation keys, 27 PNG checks, career/appearance/city-prop regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact 17978901497: huhumn-0.51.0.jar, **321,316 bytes**, SHA-256 da68820404cb64b3f490039b95fc7b8a5d7b367b4ea15131f2bcdf8974f89a4b.
- **Still needs manual client verification:** inspect all four new outfits and three accessories on real NPC skins and dossier portraits, test classic/slim side views, hood/hair overlap and accessory UVs, then place and collide with both new props in-game. Server startup does not test client-side rendering. Player-wearable versions are not part of this release.

## 0.50.0 — Shared facial-hair rendering for residents and dossier portraits

- Added `NpcFacialHair` as the single deterministic selector and renderer for resident facial hair. Eight profiles are supported: clean-shaven, short boxed beard, full beard, light stubble, heavy stubble, moustache, goatee and Van Dyke.
- Preserved the original 34% chance and primary seed roll (`seed >>> 7)); a later seed bit chooses the style within the existing facial-hair groups. The NPC identity seed, NBT layout and all pre-existing appearance fields remain unchanged.
- Replaced duplicate beard drawing in `NpcSkinTexture` and `NpcPortraitTexture` with calls into the shared helper. The live skin gets deliberately restrained 8×8 facial detail plus side-face jaw pixels; the 64×64 dossier bust draws the matching larger silhouette and hair-colour palette.
- Expanded `tools/validate_career.py` to require all eight styles, the shared selector, both rendering calls and removal of the old duplicate beard-selection blocks. Updated its expected mod version to 0.50.0 after the first run exposed the stale 0.49.0 version assertion.
- No new network packet fields, saved-data fields, protocol changes or dependencies. Protocol remains **8**.
- **Verification:** [GitHub Actions run #488](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52110543954), code commit `f5bb217d4808613ee7e3cd4aea258b6dbf7fbb36`, version-validator fix commit `aa37fbdad738a2ff92c3fa0f8e6547ad5d61df0c) — **success**. Passed 408 RU/EN localization keys, 27 PNG integrity checks, career/appearance regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact `17976856205`: `huhumn-0.50.0.jar`, **314,645 bytes**, SHA-256 `fca1170693db998786497eb918074a10dcb99998dca996489c7f04746f0d8c39`.
- **Still needs manual client verification:** inspect all eight face profiles on live classic/slim NPCs at normal viewing distance, compare portrait and live face from front/profile angles, and check beard/sideburn placement against ears, mouth and hair. Dedicated-server startup does not test client rendering.

## 0.49.0 — Face details, resident accessories and corrected gambler hat

- Reworked the wearable Gambler Hat player model: a continuous wide brim, a properly covered 128×64 armour UV atlas and a separate raised brass clasp. The ribbon, crown and brim textures now cover their full UV surfaces instead of leaving dark/mismatched areas on the sides and rear.
- Rebuilt the resident Gambler Hat's UV islands so the crown, ribbon and single brim no longer overlap. The NPC hat now uses one continuous brim surface instead of four disconnected pieces.
- Expanded live NPC face details: nine iris colours and six seed-stable eye shapes, with brows, eyelids, expression accents and subtle identity details such as freckles, moles and rare nose studs.
- Added real 3D eyewear geometry for clear-lens glasses and sunglasses, including rims, bridge and side temples. Added rare metal earrings with gold, silver, copper and pale-metal variations.
- Updated the dossier portrait face renderer to use the same seed-selected iris palette and eye-style roll as the live NPC skin. Existing appearance seed choices stay stable; no network packet change or new dependency was introduced. Protocol remains 8.
- Extended regression validation for the player hat UV dimensions, the 88-part NPC headwear model, 3D glasses/earrings and matching in-world/portrait eye variation.
- **Verification:** [GitHub Actions run #485](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52101386826), source commit 8a590f5f4297ffa1afba8136ae91a41eae15a35d — **success**. Passed 408 RU/EN localization keys, 27 CRC-correct PNG assets and hat UV dimension checks, career/appearance regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact 17972623247: huhumn-0.49.0.jar, **312,385 bytes**, SHA-256 b460b478400ca65aa12068b2b0fdbb364264696b50843cc2d8f0ac2e6051ec23. JAR metadata confirms Minecraft 1.20.1 and Forge 47.3.10.
- **Still needs manual client verification:** inspect the player hat from all sides and during movement; test clear glasses/sunglasses and earrings on classic/slim NPCs; compare portrait eyes to live faces. Dedicated-server startup does not test client rendering.


## 0.48.0 — Deterministic target portraits in the dossier

- Added `appearanceSeed` to server-generated `CareerManager.Offer`, sourced directly from the target NPC's saved seed. The contract-board packet encodes and decodes that exact identity seed.
- Added `NpcPortraitTexture`: a deterministic 64×64 pixel-art bust portrait generated from `NpcAppearance.fromSeed(seed)`. It includes skin palette, facial expression, eye colour, hair style, optional beard/stubble, clothing palette and style, hats, glasses, scarf/face covering and small accessories.
- The dossier now shows a 48×48 portrait in the wide layout and a 32×32 portrait in compact layout, framed to match the existing restrained dark/gold UI. The portrait sits beside the target name and distance.
- Portraits are generated directly from appearance data; no fake client-side `HumanNpcEntity` is spawned and no live NPC renderer is called. A bounded 256-entry cache releases evicted dynamic textures.
- Increased the contract-board protocol from 7 to **8** because the packet schema now contains the appearance seed. Client and server must run the same mod release.
- **Verification:** [GitHub Actions run #478](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52089001077), source commit `10ff6492a5e2901a1eda9137068309715e0322d4` — **success**. Passed 408 matching RU/EN localization keys, 27 valid PNG resources, career/appearance/UI regression checks, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact `17966969382`: `huhumn-0.48.0.jar`, **309,682 bytes**, SHA-256 `a3bcefebcf7a3beeca51e80b32cd55f745a849d0a5f47e686ca8f28e7d420927`. JAR metadata confirms Minecraft 1.20.1 and Forge 47.3.10.
- **Still needs manual client verification:** portrait appearance against live NPCs; different face, hair, headwear and outfit combinations; compact/full dossier at narrow and wide screen sizes; multiplayer compatibility with protocol 8. Dedicated-server startup does not test client graphics.

## 0.47.0 — Readable dossier/armory UI and polished resident materials

- Reworked the target dossier's compact layout to show every detail as wrapped text rather than clipping values to a single line. The scroll range is now computed from the current screen width and actual translated text heights; all fields remain available, including headwear, occupation, routine, behaviour and stakeout details.
- The larger dossier dynamically measures and draws the behaviour panel from wrapped lines. Increased the full panel height while retaining the compact layout on smaller screens.
- Expanded career-armory cards and added wrapped names/descriptions. Repositioned buy buttons to the new card dimensions and placed price/unlock state below the wrapped description so text and controls do not overlap.
- Added restrained deterministic fabric microtexture to clothing UV regions. Improved the four latest outfits on front, rear and sleeves: hoodie drawcords/pouch, cardigan buttons/pockets, courier strap/ID/cargo pockets, and the summer shirt collar/placket/leaf pattern.
- Added seed-selected felt and ribbon colour combinations to the gambler hat, trilby and bowler. Replaced the wearable Gambler Hat's stripe-heavy 64×32 armour texture with a detailed felt/ribbon/buckle/brim/feather texture.
- Kept the existing network protocol at 7; no new dependency or packet field was introduced.
- **Verification:** [GitHub Actions run #472](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52087011067), source commit `2f8512919f0cf655ae7adc71610c4dcc77c1719d` — **success**. RU/EN localization, PNG integrity, career/appearance/UI regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload all passed. Artifact `17966388646`: `huhumn-0.47.0.jar`, **301,452 bytes**, SHA-256 `a362149395e18fce66a58e2b63bc2cdbc5dc1812f62fcdc171c0e8f34fc3cddc`.
- **Still needs manual client verification:** inspect dossier and shop at narrow/wide resolutions with long RU/EN strings; exercise compact dossier scrolling; inspect the hat and new garments from all sides on slim/classic NPCs and the player; verify hair/hood/backpack intersections. Dedicated-server startup does not test client rendering.

## 0.46.0 — New city headwear, player gambler hat and expanded outfits

- Added three deterministic civilian headwear variants: a dark wide-brim gambler hat with a burgundy ribbon and feather, a compact trilby and a rounded bowler. Each style has a separate multi-part 3D model; the wide brims are split into front/back/left/right pieces to keep their silhouette readable from all sides.
- Added four seed-selected clothing looks: denim hoodie, striped cardigan, courier field jacket and patterned summer shirt. Increased the civilian outfit catalogue from 56 to 60 variants and the resident headwear catalogue from 24 to 27 choices. New decisions are appended after earlier appearance rolls.
- Added a player-wearable Gambler Hat with its own item icon, armour texture and shaped 3D model. It appears in the main creative tab and career armory for 65 credits.
- Expanded the target dossier with the exact headwear style. CareerManager.Offer and ContractBoardDataPacket now carry the headwear variant; packet decoding bounds hair 0–17, outfit 0–59 and headwear 0–27. Network protocol raised from 6 to 7; clients and servers must use the same release.
- Added matching Russian and English translations and extended localization, PNG-integrity and appearance/career regression validation. No new required dependency.
- **Verification:** [GitHub Actions run #465](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52084363878), source commit `5ea4979fa6f2dfb8222695f19a89629281d7bf67` — **success**. RU/EN localization, PNG integrity, career/appearance regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload all passed. Artifact `17966315594`: `huhumn-0.46.0.jar`, **297,296 bytes**, SHA-256 `7243d64f36f278ade9d719dd8440d52fe6a9a13e8253289195d10c66c4fcdfe2`.
- **Still needs manual client verification:** inspect each hat from front/back/left/right on slim/classic body models; check feather/hat/hair/hood clipping, player armour fit, armory purchase/equip and multiplayer dossier headwear. CI's dedicated-server startup confirms server loading, not client-side rendering.
## 0.45.0 — Unidentified murder-scene investigations

- Added a separate civilian-witness path for deaths where a resident sees the victim/death scene but no civilian obtains a direct view of the offender. The existing identified-suspect route is unchanged.
- When automatic police response is enabled, an unidentified homicide report dispatches up to two officers to the scene with no suspect target. Officers navigate toward the reported location instead of automatically pursuing the player.
- Rate-limited unidentified reports per dimension/chunk to one dispatch per 1,200 game ticks (60 seconds), with a bounded 256-entry cache to prevent repeated crowd reports from creating endless police spawns.
- Added matching Russian and English investigation messages and extended the localization/career regression validators.
- Kept the NPC death event non-cancelling: Huhumn only handles witness memory, panic and police response; Minecraft/Visceral retain their ordinary death, ragdoll and gore lifecycle. No new required dependency or network protocol change.
- **Verification:** [GitHub Actions run #442](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52080452625), source commit `60a44ef54dc17057d8c0bc7f3a00af15a9fde975` — **success**. Passed RU/EN localization, PNG integrity, career/crime regression validation, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact `17964701573`: `huhumn-0.45.0.jar`, **286,441 bytes**, SHA-256 `bc7b6b5c7bbfb4f839db7ac6724680d02a8cef433f2d71f884625e4e7c406e7e`.
- Client-side testing is still required: verify a witness who sees only the victim triggers an investigation but no pursuit; a witness who sees both victim and offender triggers the existing suspect path; test the same-chunk cooldown, separate chunks/dimensions, multiplayer and Visceral compatibility. The dedicated-server smoke test confirms server startup, not visual or in-world behaviour.

## 0.44.0 — Spyglass stakeouts and contract preparation

- Added an optional target-surveillance objective to an accepted contract. Buy the vanilla spyglass from the career armory for 65 credits after reaching Runner rank (60 XP); the native spyglass zoom and animation remain intact.
- To gather stakeout progress, crouch and actively use the spyglass while aiming at the accepted target from 12–48 blocks away. The target must be visible, following their normal activity window and have suspicion at or below 35. Five seconds of valid observation completes the objective.
- Stakeout progress is cumulative and stored in player persistent data. It survives short interruptions, world saves and relogging. The contract board shows live percentage/progress and the target dossier explains the conditions.
- Completing the accepted contract after a successful stakeout pays an extra 35 credits and 10 XP, independently of the existing ghost/clean/exposed grade, routine bonus and rank payout.
- The career armory now contains nine offers. Its mouse-wheel scrolling is enabled in both compact one-column and wide two-column layouts when the visible panel cannot fit every card.
- Extended the board data packet with stakeout ticks/completion and raised the network protocol from 5 to 6, so both client and server must use this release together. Added RU/EN translations and regression checks.
- **Verification:** [GitHub Actions run #438](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52078207872), source commit `528d573e34e021ebe6913e42c2036b26fcf5a307` — **success**. Passed 372 matching RU/EN keys, 25 PNG integrity checks, career/stakeout regression tests, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact `17963692261`: `huhumn-0.44.0.jar`, **285,529 bytes**, SHA-256 `87992b216c3bdc61ac3ee9c4d0aba7df3fb107e701ebd8d00abe9c338fce9269`.
- Client-side testing remains necessary for spyglass use/aim sensitivity, live board progress, save/relog persistence, contract payout and compact/wide armory scrolling. Dedicated-server startup validates common-side loading, not client-side visuals.

## 0.43.0 — Surrender reactions, career perks and field consumables

- Added a server-authoritative surrender reaction for badly frightened or heavily injured civilians. Personality, remaining health, fear and impact strength influence whether the resident gives up rather than counterattacking. The civilian stops moving, looks toward the threat, crouches with both arms raised, speaks a localized plea and can be approached for surrender-specific dialogue. A new synced timer and NBT field preserve the pose during reload; a fresh hit interrupts the surrender.
- Added a 32×32 pixel-art first-aid pouch. Using it takes 1.8 seconds, restores 7 health, removes Slowness and Weakness, and grants Regeneration I for 3 seconds. It is unlocked at 150 XP and costs 45 credits.
- Added a 32×32 pixel-art adrenaline injector. Using it takes 1.2 seconds and grants Speed II, Jump Boost I and Haste I for 9 seconds, then Weakness I for 4 seconds. It has a short cooldown, unlocks at 600 XP and costs 90 credits.
- Both field items are registered in the main creative tab and server-whitelisted armory. The armory now displays all eight entries; compact screens have a clipped scrollable list so late-game unlocks remain reachable.
- Added real rank perks: sneaking at Runner rank reduces indirect suspicion by 25%; Specialist and above reduce it further, while Contractor+ ranks add 5–20% to contract payouts. The active perk description is shown on the contract board, and payout bonus is itemized in the completion message.
- Extended RU/EN localization and regression validators for the new items, textures, models, gear unlocks, perk effects, surrender persistence and animation. Target remains Minecraft 1.20.1 / Forge 47.3.10+ / Java 17.
- **Verification:** [GitHub Actions run #435](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52074666019), source commit `2472a92ae07b2a59e8c687cacc15f925ade7f524` — **success**. Passed 364 matching RU/EN keys, 25 PNG integrity checks, career/surrender/gear regression tests, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact `17962271366`: `huhumn-0.43.0.jar`, **282,972 bytes**, SHA-256 `92fa92dc1951ef6c75ec92a52cd64d271f97f92524e68a47850ad6cab6bf41d5`.
- Client-side animations, compact-screen armory layout, item use animations/effects and surrender behaviour still require a real Minecraft client test. Dedicated-server startup does not verify client rendering.

## 0.42.0 — Fitted city cap, consolidated cigarette shop and render optimization

- Replaced the default cubic city-cap armor look with a dedicated low-profile humanoid armor model: shaped crown, three-piece visor, dark underside, top button and front badge. The tactical helmet model was not changed.
- Cigarettes can now be purchased in the main equipment/armory screen alongside clothing and protective gear. Removed the duplicate separate creative-mode cigarette tab. The supplies counter now contains only coffee and newspapers. Added the city cap to career purchases for 40 credits.
- Reversed first-/third-person cigarette hand transforms so the lit end is intended to face away from the mouth; this requires a manual first-person and third-person client check. Smoking gives Speed I for 8 seconds and then Weakness I for 4 seconds.
- Cached each NPC's immutable seed-derived appearance on the entity, invalidating it only when the synced appearance seed changes or NBT is reloaded. Hair and skin render layers now reuse the cached result. Moved optional hairstyle part lists and backpack tint palette into static arrays to reduce allocations each frame without removing NPCs, geometry or detail.
- Extended career and localization regression validators for the custom cap model/item, main-shop cigarette placement, removal from the supplies screen/duplicate tab, sequential smoking effects, cached appearance and new gear descriptions. RU/EN locales now have 344 matching keys.
- **Verification:** [GitHub Actions run #431](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52071457847), source commit `d6dd4080e239c7370714c0cef87811a64b95f3aa` — **success**. Passed 344 matching RU/EN keys, 23 PNG integrity checks, career/cap/cigarette/cache regression validation, Java 17 Gradle build and dedicated Forge server startup. Artifact `17960567980`: `huhumn-0.42.0.jar`, **270,188 bytes**, SHA-256 `6fb1d97efa1e611fe8049c10910c2d561eb5b35c0f80af18c5d183324110786d`.
- Target Minecraft 1.20.1 / Forge 47.3.10+ / Java 17. Dedicated-server startup validates common-side loading, not in-game visuals. Manually check the cap from all angles, cigarette tip direction/hand animation and FPS after loading a city crowd.

## 0.41.0 — Six new 3D hairstyles and a dedicated hair atlas

- Expanded the deterministic hairstyle catalogue from 12 to 18. The previous 12-way random choice remains untouched; a new 24% post-headwear roll selects a high ponytail, tied bun, voluminous curls, twin braids, long bob or textured crop.
- Added 35 optional 3D model parts for the six new silhouettes. Every optional part is hidden at the start of each render before the selected look is enabled, preventing geometry from leaking between styles.
- Added a dedicated 64×64 3D-hair material atlas with seed-matched hair colour, restrained strand highlights and low-contrast pixel grain. This prevents larger hair boxes from sampling skin, eye, face or clothing regions from the vanilla player-skin atlas. Its texture cache is LRU-bounded to 512 entries and releases evicted GPU textures.
- Improved headwear/hood fit: the high-volume curls, bun, bob and textured crop are suppressed under hats; long styles are hidden by hoods. Ponytail and braids can remain below suitable headwear.
- Added matching base/outer-head hairline pixels, dossier labels and RU/EN translations. Regression checks cover all 44 hair geometry UV bounds, all 35 optional parts and the existing 61-part 128×128 headwear atlas.
- CI pending. Target Minecraft 1.20.1 / Forge 47.3.10+ / Java 17. No NBT, packets, network protocol or save migration changes. In-game visual review on classic/slim models, all angles and movement remains required.

## 0.40.0 — Dedicated headwear atlas and UV-bound fix

- Split the render geometry into independent layers: hair stays on the vanilla 64×64 player skin, while 3D headwear uses a dedicated 128×128 atlas. This fixes wide crown/side/back UVs extending past U=64 and sampling neighbouring face/clothing pixels.
- Added a bounded 512-entry headwear texture cache with eviction/release, separate from the existing 64×64 skin cache.
- Reused the authored headwear pixel-art patterns on the dedicated atlas and continued the rear UV strip for crowns extending to U≈76. The OVD service cap now has its own dark-blue 3D texture, blue band and gold cockade; its former flat square overlay was removed.
- For the new civilian styles, the base skin now keeps the hair outer layer rather than painting a second square hat shell underneath the separate 3D model. Existing IDs 1–13 and appearance-seed order are preserved.
- Added static UV-bound checks: all 61 headwear parts must fit the 128×128 atlas, and hair geometry must stay within 64×64. Client render inspection remains outstanding.
- Verification: [GitHub Actions run #418](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/51997108483), CI head 0123a17ebd70beb8117e4d7eca9bbb15b8082273 — success. Passed 337 RU/EN translations, 23 PNG integrity checks, career and 61-part UV regression validation, Java 17 Gradle build and dedicated Forge server startup smoke-test. Artifact ID 17931555491: huhumn-0.40.0.jar (261,708 bytes; SHA-256 fb0936d659753d0ec2aecafdfe1d543524adc803b5c07d52232d7391fe2e3bb7). Client-side inspection of all headwear angles, head turns, Steve/Alex silhouettes and clipping remains required. Source code commit: d3a99205db0a81e7892c6393123c99670544a3c7. Target Minecraft 1.20.1 / Forge 47.3.10+ / Java 17; no NBT, network, protocol or save migration changes.

## 0.39.0 — Ten new detailed headwear styles and OVD service cap

- Expanded the wearable headwear range to 24 styles: IDs 1–13 are unchanged; IDs 14–23 add a beret, fedora, newsboy cap, ushanka, cowboy hat, trucker cap with mesh rear, cycling helmet with ventilation, short dockworker beanie, sports visor and pleated chef toque. ID 24 is a dedicated OVD/police peaked cap.
- Each new civilian design has its own 3D geometry and matching 64×64 outer-head UV detailing: felt/ribbon, panel stitching, checked cloth, fur lining, straw/leather band, trucker mesh, reflective helmet details, knit ribs, visor edge and chef pleats.
- Added a fully separate police service cap model with crown, band, visor and cockade. Police do not receive civilian headwear selections.
- A new headwear roll is appended after the existing body/face/hair/skin/outfit/headwear/backpack/messenger decisions. It only upgrades a small portion of previously bare-headed civilians; all earlier deterministic appearance choices remain stable.
- Every optional model part is reset hidden before enabling one style. Regression checks now verify all 61 declared headwear parts have a model and are included in the reset list, plus the 3D selection logic and UV pattern cases.
- **Verification:** source commit `36bc34f28b86d51700a32605f9fd7e81ba7da691`; [GitHub Actions run #413](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/51982471764) — **success**. Passed 337 RU/EN localization keys, 23 PNG CRC/structure/zlib checks, career/headwear regression validation, Java 17 Gradle build and dedicated Forge server startup smoke-test. Artifact ID `17925692680`: `huhumn-0.39.0.jar`, **260,470 bytes**, SHA-256 `af1e36eccaa81c5f949825fe76311d8c73193821b3df4a565aab140f2b8ceea3`. Client-side inspection of hats from front/back/left/right, head turns, Steve/Alex silhouettes and clipping remains required.
- Target: Minecraft 1.20.1 / Forge 47.3.10+ / Java 17. No NBT, sync data, packet, protocol or save migration changes.

## 0.38.0 — Eight new all-side civilian outfits

- Expanded the procedural civilian wardrobe from 48 to **56 deterministic styles**. A separate post-legacy roll gives 20% of residents one of eight new outfits: wool overcoat, fleece zip jacket, quarter-zip knit, city-graphic sweatshirt, reflective commuter shell, carpenter overshirt, quilted bomber and smart blazer.
- Created new muted shirt/trouser palettes dedicated to the new group, preserving the original 48-style colour selection for residents who keep a legacy outfit.
- Added matching all-side 64×64 UV details: front lapels, zips, pocket flaps, buttons and chest motifs; rear yokes, coat vents, quilt/stitch patterns and utility pockets; sleeve cuffs/reflective trims; and tailored, utility or reinforced trouser seams.
- Updated dossier clothing names and derived occupation labels so the displayed identity matches the generated clothing. Added eight matching Russian/English translations.
- The extended-style decision is appended after previous body/face/hair/skin/headwear/accessory rolls. Existing appearance seed decisions, old 48 styles, 9% backpack and 6% messenger bag odds remain unchanged. No new NBT field, entity sync data, packet, protocol bump, save migration or mandatory dependency.
- Extended the regression validator for the 56-style roll, new textures/UV finishing, dossier names and clothing-based work roles.
- **Verification:** source/validation commit `e73b83df1aefcd2d8c3644eebd10c81ef8fdf59d`; [GitHub Actions run #406](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/51977727365) — **success**. Passed 337 RU/EN localization keys, all 23 PNG CRC/structure/zlib checks, career/wardrobe regression validation, Java 17 Gradle build and dedicated Forge server startup smoke-test. Artifact ID `17923268512`: `huhumn-0.38.0.jar`, **255,720 bytes**, SHA-256 `13038a2cb8698ed608695d525cafe41b68c7033bc97247dfe25765bd048a72af`. Manual client inspection of all eight new outfits on classic/slim arms, front/back/side angles and movement remains outstanding.
- Target: Minecraft 1.20.1 / Forge 47.3.10+ / Java 17.

## 0.37.0 — 3D messenger bags for civilian residents

- Preserved the existing 9% classic-backpack appearance group and added a separate 6% messenger-bag group after the old headwear roll. The new draw is appended to the independent wardrobe random stream; body, face, hair, outfit, skin and headwear choices for existing identities do not shift.
- Added a distinct 3D messenger satchel carried low on one side of the back, with a shaped shell, folding flap, small front pocket, diagonal chest strap and visible strap slider. It follows the animated torso through walking, sprinting, recoil and knockdown.
- Both bag styles share the existing eight-colour muted palette and custom pixel-art 64×64 texture atlas. Police never receive either bag. All eleven optional bag parts are hidden before the selected style is enabled, preventing geometry from leaking between entities that share one renderer.
- No new NBT field, entity sync data, packet, protocol change, save migration or mandatory dependency.
- Extended the regression validator to check both probability thresholds, messenger geometry and the visibility-reset order.
- **Verification:** source commit `b4b641208819930f5b6d81aab9caf505f3a21223`; GitHub Actions [run #402](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/51973084572) — **success**. Passed 329 RU/EN localization keys, PNG integrity, career/wardrobe/bag regression validation, Java 17 Gradle build and dedicated Forge server startup. Artifact ID `17922435331`: `huhumn-0.37.0.jar`, **253,271 bytes**, SHA-256 `e26b721ab912cc5a73668268986fb9e5430b7ee7f00b4dd905e2228ab5fc1b26`. Manual graphical inspection of both bag styles from front/back/side, strap alignment and clipping remains outstanding.
- Target: Minecraft 1.20.1 / Forge 47.3.10+ / Java 17.



## 0.36.0 — Deterministic 3D civilian backpacks

- Added a separate, post-headwear appearance roll: about 9% of ordinary civilians receive a backpack. It uses the resident's existing identity seed, so the look stays stable across save/reload and multiplayer clients; police never receive this accessory.
- Added a dedicated 3D render layer with a shaped fabric shell, a raised front pocket, two chest straps and side pockets. The layer copies the animated torso transform, so the backpack follows walking, recoil, sprinting and knockdown instead of floating as an independent model.
- Added an original 64×64 pixel-art texture atlas and eight subdued colour tints. Backpack parts are explicitly hidden before the appearance is selected, preventing a shared renderer from leaking optional geometry between residents.
- Kept the wardrobe's previous random stream intact: the new accessory roll occurs only after the existing body/face/hair/skin/outfit/headwear decisions. No NBT migration, new packet, protocol bump or mandatory dependency.
- Added regression checks for the appearance roll, model-layer registration, police exclusion and optional-part visibility reset.
- **Verification:** source commit `e756b7fb1cc2c53a1fa3b8a456e79b57236cd114`; GitHub Actions [run #399](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/51965771261) — **success**. Passed 329 RU/EN localization keys, PNG integrity, career/wardrobe/backpack regression validation, Java 17 Gradle build and dedicated Forge server startup. Artifact ID `17919062551`: `huhumn-0.36.0.jar`, **252,834 bytes**, SHA-256 `ebecf53c9c0a6952310c408dae1e1bf1f9db658efa2ba4d8ef604ba9be642347`. Manual client inspection of backpacks from front/back/side, strap alignment and tint variety remains outstanding.
- Target: Minecraft 1.20.1 / Forge 47.3.10+ / Java 17.



## 0.35.1 — Headwear render visibility hotfix

- Fixed optional 3D headwear parts defaulting to `visible=true`. Before selecting a hat/accessory, the renderer now resets all 18 optional parts to hidden, then enables only the bill/brim/pom-pom/headphone parts that belong to that resident's chosen style.
- Added a regression guard that checks the full accessory list is present and the reset loop occurs before the first accessory is enabled.
- No appearance seed, headwear rarity, generated skin UV, NBT, network protocol or gameplay balance changes. Existing NPC identities keep their current appearance choices.
- **Verification:** source commit `b2fbfe361c2ee25c0563c15b5bcf307d066cd829`; GitHub Actions [run #396](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/51961156248) — **success**. Passed localization (**329 matching RU/EN keys**), full PNG CRC/structure/zlib checks, wardrobe/career regression checks, Java 17 Gradle build and dedicated Forge server readiness smoke-test. Artifact ID `17916867663`: `huhumn-0.35.1.jar`, **248,958 bytes**, SHA-256 `e5a1317b862580c1a760a25b1b598f6ec50b373dc46cb00bb8d361c667a74ff8`. Manual client inspection of hat fit/angles remains outstanding.
- Target: Minecraft 1.20.1 / Forge 47.3.10+ / Java 17.

## 0.35.0 — All-side civilian skins, rare headwear and city-life polish

- Reworked the civilian skin generator against the Minecraft 64×64 UV layout. Torso back and side panels, both outer sleeves, both outer trouser legs, hands and shoe pixels now have their own shading, seams, folds, cuffs and pockets. Corrected left-leg and left-sleeve overlay coordinates so they no longer overwrite the inner skin.
- Refined head/face textures: exposed side faces remain skin-toned, sideburns are limited to hairline pixels, and faces receive varied eye colours, subtle nose highlights, freckles, cheek shading and seed-selected beard/stubble/moustache details.
- Replaced common headwear rolls with a rare dedicated wardrobe roll. Approximately 14% of civilians receive a hat: baseball cap, snapback, ribbed beanie, bucket hat, flat cap, pom-pom beanie, work hard hat or sun hat. Each hat selects from 12 independent colour palettes. Glasses, sunglasses, face covering, scarf and headphones are separate rare accessories (approximately 8%).
- Added 3D hat details: baseball/snapback/flat-cap peaks, continuous bucket/hardhat/sunhat brims, beanie pom-pom and headphone pads. Long hair now uses hair UV rather than sampling facial skin. Hoods take precedence over a hat so meshes do not clip through the hood.
- Replaced the cigarette's food-style animation with a two-second use: one second holding it near the mouth, then one second exhaling smoke that is emitted progressively farther forward. It no longer uses the food-chewing animation or its particles. The stick texture/model is restored as a slim 3D rectangle.
- Refreshed tactical helmet/vest/trouser/boot textures and tactical armor layers. Corrected the bench seat anchor height and extended bench boards to both block edges to remove the sitting-height and one-pixel join gap. The placeable empty paper cup is smaller and lower.
- Nearby civilian crowds now flee when a resident is killed, regardless of civilian personality; police retain their separate law-enforcement behaviour. Death-scene reactions remain bounded and direct sight is still required to identify the offender.
- Added CI regression checks for 3D hat parts, headwear rarity markers, all-side skin finishing, cigarette timing/model/PNG size, cup footprint and height, bench joins, and the crowd-wide death reaction. Network protocol remains 5; no save migration is required.
- **Verification:** source commit `158d3f50a52de02cb0af62c4f17ab82a9fb80e93`; GitHub Actions [run #394](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/51957896506) — **success**. Passed RU/EN localization (**329 matching keys**), PNG CRC/structure/zlib checks, wardrobe/career regression validation, Java 17 Gradle build and dedicated Forge server startup. Artifact ID `17915259872`: `huhumn-0.35.0.jar`, **248,770 bytes**, SHA-256 `2896450cad5a3d6fb052abbe3919785844bb90a2b0376d9da563c4f54923112b`. Client texture angles, Alex/Steve hat fit, seat height, cigarette animation in-hand and real TaCZ response still need manual in-game verification.
- Target: Minecraft 1.20.1 / Forge 47.3.10+ / Java 17.

## 0.34.0 — Visual polish and usable street furniture

- Added two dedicated creative tabs. **Huhumn** uses a wearable street cap as its icon and lists every mod item, block and the NPC spawn egg; **Cigarettes** is a separate themed tab.
- Replaced the damaged tactical trouser and combat boot item PNGs, refreshed the tactical armor layer palette, and added a full PNG integrity validator (chunk CRC, IEND structure and zlib decode) to the GitHub Actions workflow.
- Refined civilian hair/clothing palettes and face shading, and finally registered the existing 3D hair layer with the NPC renderer so hair volume is visible in game.
- Gave the cigarette a small 3D cuboid model; the existing 80-tick eat-style smoking animation, hand raise, smoke particles and one-item consumption remain intact.
- Converted the empty paper cup into a small placeable 3D block with a visible open rim/interior, loot table and paper recipe. Coffee still leaves a cup and the city bin still accepts it for recycling.
- Made city benches usable as seats through a temporary invisible passenger entity. Adjacent benches with the same facing select end/middle support models and remove shared legs for a continuous row.
- Reduced a top-rim overlap on the street bin.
- Improved TaCZ gunfire reactions: wider hearing radius, better through-wall audibility, faster scan cooldown, more reacting civilians, a shorter per-NPC reaction cooldown and a longer sprint-away window for every non-police personality.
- No network protocol change (still protocol 5); no migration to existing worlds is required.
- **Verification:** source commit `ae6aff9b0309eadece72b2f7a2db9c4c78a27959`; GitHub Actions [run #392](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/51945703777) passed localization (**329 matching keys**), all PNG integrity checks, career/regression checks, Java 17 Gradle build and dedicated-server startup smoke-test. Artifact ID `17911666387`: `huhumn-0.34.0.jar`, 245,600 bytes, SHA-256 `8f11d2b064dedee47a08ab43122c8a17aa7b1b4c01ac51733f8950943751f016`.
- Target: Minecraft 1.20.1 / Forge 47.3.10+ / Java 17. The GUI, rendered textures/hair, actual bench sitting/connecting, cigarette hand pose and real TaCZ reactions still need manual client testing; CI verifies source/resources, compile and dedicated-server loading.

## 0.33.0 — Resident occupations in target dossiers

- Added 11 deterministic occupation labels inferred from each NPC's existing clothing style: local resident, construction worker, office worker, mechanic, athlete, café worker, courier, postal worker, security guard, medical worker and park ranger.
- The target dossier now identifies the occupation in both standard and compact layouts, alongside clothing and daily routine. The mapping is derived from the outfit variant already sent to clients, so **no new NBT field, entity sync field or network packet** is required.
- Existing identities remain deterministic: the same resident keeps the same visible occupation across saves and multiplayer clients as long as their appearance seed/outfit is unchanged.
- Added matching Russian/English translations and CI regression checks for all role mappings and both dossier layouts.
- Cleaned up a duplicated unreachable trash-bin guard in the mailbox interaction path.
- Target: Minecraft 1.20.1 / Forge 47.3.10+ / Java 17. Client layout still requires visual testing at small GUI scales; CI verifies compilation and server loading.

## 0.32.0 — Daily city mail

- Turned the existing 3D mailbox into a useful world interaction: right-click it with an empty hand to collect one free copy of the City Chronicle per in-game day.
- The daily claim is stored in the player's existing persistent career NBT, not in the block, so replacing the mailbox cannot reset the reward.
- A full inventory does not consume the daily claim; the player is asked to make room and can retry later.
- Added matching Russian and English messages and CI regression checks for server-side delivery, once-per-day persistence, empty-hand interaction and full-inventory safety.
- No network protocol change. Target remains Minecraft 1.20.1 / Forge 47.3.10+ / Java 17.
- Client visual/manual gameplay testing is still required; CI verifies compilation and dedicated-server startup.

## 0.31.0 — Expanded civilian wardrobe and functional city props

- Expanded deterministic civilian clothing from 32 to **48 original vanilla-skin outfits**: knitwear, leather, business wear, denim, winter parka, café apron, postal uniform, tracksuit, poncho, quilted vest, security uniform, medical scrubs, hiking vest, work shirt, long cardigan and collared jacket.
- Added four seed-derived outer-skin accessories: everyday glasses, sunglasses, a fabric face mask and scarf. Existing body/face/hair/skin rolls remain unchanged; new appearance choices use the separate wardrobe stream.
- Added six craftable city props with custom 3D block models, original 16×16 pixel textures, four-direction placement, item models, loot tables and recipes: bench, recycling bin, street lamp, bus stop sign, traffic cone and mailbox. The street lamp emits light level 14.
- The recycling bin accepts ordinary paper and empty takeaway cups. It awards one career credit per item, capped at five per player per in-game day; the cap is saved in the player's existing persistent data. The bus stop sign displays a localized day/night route notice.
- Added CI checks for the 48-outfit generator, accessory layer, new dossier labels, six blockstates/models/recipes/loot tables and 16×16 texture dimensions.
- Target: Minecraft 1.20.1 / Forge 47.3.10+ / Java 17. Network protocol remains 5. CI and dedicated-server tests verify source/resources and loading; client-side visual quality and interactions still require manual in-game testing.


## 0.30.0 — Civilian wardrobe expansion and city-life items

- Expanded civilian clothing from 16 to **32 deterministic vanilla-skin styles**: denim and bomber jackets, flannel/plaid shirts, varsity jackets, raincoats, puffers, mechanic coveralls, reflective vests, sweatshirts, turtlenecks, trench coats, windbreakers, rugby shirts, delivery uniforms and layered hoodies. New outfits have matching outer jacket/sleeve/trouser detail, not only a shirt-colour swap.
- Added seed-derived headwear/accessory choices (baseball caps, knit beanies, bucket hats, headphones, headbands and flat caps) plus a hood layer for hoodie variants. New cosmetic choices use a separate seed stream so legacy face/hair/body/skin selections remain stable. Target dossier outfit labels now match all 32 texture variants.
- Added three original 32×32 pixel city item icons and generated item models: takeaway coffee, empty paper cup and city newspaper. Their muted palette, blocky highlights and generated-item models follow the vanilla Minecraft visual language.
- Coffee is a drink with a 32-tick use animation. It grants Speed I for 25 seconds, consumes one item and produces an empty paper cup (dropped safely if the inventory is full). It has no combat or health bonus.
- The reusable city newspaper has a 60-tick read cooldown and presents one of eight localized fictional city bulletins selected from the current Minecraft day.
- The Armory Supplies counter now sells coffee for 12 career credits and newspapers for 5 credits alongside the existing cigarette pack (8 for 22 credits). Purchases are server-whitelisted and reuse the existing gear-purchase packet; network protocol remains **5**.
- Updated RU/EN validators to check all 32 outfit names, 281 matching translation keys, city item text, eight daily newspaper bulletins, three generated item models and 32×32 icons.
- Source commit: `463f7e9e13e4401539657ad25cbf467d85be8650`. GitHub Actions run #365 (`51909735437`) passed localization and career/runtime regression validators, Java 17 `gradle clean build`, dedicated Forge server startup smoke-test and JAR upload. Artifact ID `17897337342`; `huhumn-0.30.0.jar`, 205,162 bytes; SHA-256 `8b8e113c30836067c4db410e1c49c8ce902567eb6d4beff2921d977252dc1b50`.
- Manual client testing remains outstanding: verify rendered skin layers/headwear across Steve/Alex models, outfit/dossier consistency, Supplies layout at small GUI scale, coffee consumption/cup output, newspaper messages and multiplayer purchase sync. Dedicated-server startup confirms mod loading but not client rendering/gameplay feel.

## 0.29.1 — Smoking particle synchronization and AI priority polish

- Player cigarette smoke now has one authoritative server particle source. This removes the parallel local particle emission that could duplicate smoke for the item owner while keeping nearby players synchronized.
- Civilian smoking now runs ahead of casual strolling in the goal selector. Random stroll has an explicit `!isSmoking()` continuation guard, so a resident cannot keep moving while the hand-to-face smoking action owns movement.
- Expanded the career validator to check the smoke particle source, the smoking save/hand restoration, and the smoking-versus-strolling priority arbitration.
- No new packet or dependency was added; network protocol remains **5**. RU/EN localization remains at **238 matching keys**.
- Source commit: `5c4a26231013d80fda225edf28551c6bda231402`. GitHub Actions run #363 (`51906536418`) passed localization and career validators, Java 17 `gradle clean build`, dedicated Forge server smoke-test (`Done (24.065s)!`) and artifact upload. Artifact ID `17895649041`; `huhumn-0.29.1.jar`, 193,343 bytes; SHA-256 `9c5069bd94d2ecfc7fd66630745cefe7e600992671458f035cdf1ce1e819809a`.
- Manual client checks remain: smoke particle density/visibility, hand pose and strolling resumption, player cigarette use, Supplies screen, actual loot balance and multiplayer. The dedicated-server test validates mod loading, not client rendering.

## 0.29.0 — Ambient smoking, supplies and street robbery loot

- Added a deterministic smoking habit to 14% of civilians. Selected residents occasionally stop for 6–12 seconds, visibly hold a cigarette and exhale smoke particles. Police do not smoke; the idle goal yields to danger, combat, follow and daily POI travel.
- Smoking is temporary presentation, not an inventory replacement. A save made mid-animation stores the resident's original main-hand item; the cigarette prop and smoking pose are restored only while the idle goal is active.
- Added a cigarette item with an original 32×32 pixel icon and generated item model. Players can buy a pack of eight for 22 career credits in the Armory's Supplies screen. Right-click uses it for 80 ticks (four seconds), creates smoke particles near the mouth and consumes one cigarette. It intentionally grants no health or combat benefit.
- Successful robberies now use a server-side weighted reward table: 40% for 6–18 career credits, 25% for 1–3 emeralds, 30% for everyday loot (bread, apples, iron nuggets, arrows, string, leather or cigarettes), and 5% for a gold ingot. The old robbery cooldown, fear/trust penalties, witness reports and police consequences remain intact. Item rewards drop safely if the inventory is full.
- The career wallet is shared with contracts and the armory; cash loot syncs the updated board balance and does not award contract XP. Item IDs and the cigarette pack price are selected by the server.
- Network protocol remains **5**; no new packet was introduced. RU/EN localization now contains **238 matching keys**.
- Source commit: `28b525ea4eed1e616250760b968696f71890be08`. GitHub Actions run #358 (`51904909729`) passed localization and career validators, Java 17 `gradle clean build`, dedicated Forge server smoke-test (`Done (22.096s)!`) and JAR upload. Artifact ID `17895168485`; `huhumn-0.29.0.jar`, 193,323 bytes; SHA-256 `7f2a5a86fb23cd9e52e1645bd27b67e9afbde07b20882f30c59267790143d90a`.
- Manual graphical-client checks remain: NPC held-item alignment, player hand-to-mouth animation, smoke visibility, Supplies layout at small GUI scales, cigarette purchase/consumption, robbery distribution and multiplayer synchronization. Dedicated-server startup does not verify client rendering.

## 0.27.0 — Schedule-driven daily POI travel

- Added a destination schedule to all six existing civilian routines: work, meeting or home is chosen from the routine identity and Minecraft day time. The night-owl schedule crosses midnight without a special-case save field.
- Persistent civilians now travel to nearby vanilla points of interest: beds (`PoiTypes.HOME`), tagged job-site blocks (`PoiTypeTags.ACQUIRABLE_JOB_SITE`) and village bells (`PoiTypes.MEETING`). Work and meeting destinations can fall back to one another when only one type exists nearby; home returns require an indexed bed POI.
- POI lookup uses the nearest point within 48 blocks. It does not force-load chunks, acquire/release villager POI tickets or reserve beds/workstations. Recent visits have a one-day cooldown; route retries are throttled.
- The daily destination goal has lower priority than danger, combat, follow and social reactions. Police and temporary ambient pedestrians do not use it. The existing random stroll goal remains the fallback for active hours if no suitable POI is nearby.
- Routine destinations are transient and rediscovered after reload; no NBT migration or network packet change was introduced. Career validator now checks the routine destination schedule, POI types/tags, search bounds and goal priorities. RU/EN localization remains at 190 matching keys.
- GitHub Actions run #350 (`51897650397`) passed all checks: 190 RU/EN keys; career/runtime validation with bounded daily POI destination checks; five unique packet IDs (protocol 4); Java 17 `gradle clean build`; dedicated Forge server startup reached `Done (21.847s)!`. Artifact `17892114567` contains `huhumn-0.27.0.jar` (153,312 bytes; SHA-256 `919af013c367f803c52d9a81e160e7cdf1b4b56a9095de3576153ebefd2cf5a9`).
- Real in-game pathing around buildings, blocked routes, POI absence, save/reload and multiplayer still require manual testing. This is opportunistic POI travel, not a persistent personal home/work assignment system.
## 0.26.0 — Responsive dossier and dimension-safe contracts

- Reworked the target dossier for short/small screens: compact two-column information layout, clipped content viewport, mouse-wheel scrolling, and appropriately sized Back/Accept buttons. The original full layout remains on larger screens.
- Contract completion/failure now follows the exact target NPC UUID across dimensions instead of requiring the target to remain in the dimension where the player accepted the order.
- Removed new writes of the legacy `ActiveDimension` contract field and clean up that field from older active-contract data when the contract is accepted/resolved/cancelled. No world migration or packet protocol change is required.
- Added matching Russian and English compact dossier labels; 190 matching translation keys. Expanded the career validator to guard the cross-dimension UUID condition and responsive dossier scroll.
- Corrected CI run #348 (`51896220879`) passed: 190 RU/EN keys; career/runtime validator confirms six deterministic routines, cross-dimension UUID resolution, responsive dossier scroll, five unique packet IDs and protocol 4; Java 17 `gradle clean build`; dedicated Forge server smoke-test reached `Done (23.582s)!`; artifact `17892027327` contains `huhumn-0.26.0.jar` (147,239 bytes, SHA-256 `beb400668ff8853b64aab378c24b3255c9674fe857a2b97d7e6bfa09d2cc3d37`). The first run #346 only exposed a missing strict localization allowlist entry; it was corrected before the successful build.
- Client layout still requires visual testing in Minecraft at multiple GUI scales and low resolutions. Do not treat source checks or server startup as a client render test.

## 0.25.4 — Full NPC, runtime and career audit

- Fixed police movement restoration: applying personality attributes after entity NBT load now preserves the officer's boosted movement speed instead of silently turning officers back into ordinary civilians.
- Fixed lethal-hit double processing: fatal player damage no longer runs the non-lethal assault path before `LivingDeathEvent` records the murder. This prevents duplicate trust/fear loss, repeated reactions and duplicate local police reports.
- Hardened server runtime memory: police dispatch, contract-board refresh and optional TaCZ shooter-scan caches now use strict LRU limits and are cleared when the server stops. The procedural skin cache is bounded at 512 textures and releases evicted entries from the texture manager.
- Added server-side action throttles for NPC interaction packets and contract accept/cancel packets; the network protocol remains 4.
- Fixed contract-board refresh UX: a server-confirmed board snapshot remains visible while refresh is rate-limited, is cleared on client logout, and restores the active-contract cancel control when reopening from cached data.
- Tightened AI arbitration so PanicGoal cannot continue while KnockdownGoal owns movement.
- Corrected Forge metadata to claim only Minecraft 1.20.1 and Forge 47.3.10–47.x, matching the actual build/test target instead of advertising unverified later Minecraft releases.
- GitHub Actions run #341 (`51835442314`) passed all checks: 189 matching RU/EN keys, career/runtime regression validation (5 packet IDs, protocol 4), Java 17 `clean build`, and dedicated Forge server smoke-test (`Done (30.978s)!`). Artifact `17868197117` contains `huhumn-0.25.4.jar` (145,582 bytes; SHA-256 `9d7bf424eb5dddc6180d8460031b55b109910934530da51e6314975c81114d2d`).
- The build verifies dedicated-server loading only. Client graphical launch, low-resolution UI, in-game contract flows, multiplayer, and runtime TaCZ/Visceral interaction still require manual Minecraft testing.

## 0.24.0 — Bounded murder rumours

- Direct eyewitnesses who actually identify a killer can quietly tell one nearby civilian they already know about the victim. The global incident cap is three recipients; the rumour path is not recursively invoked, so it cannot spread across the city.
- Rumour recipients remember the named victim and use a separate localized “I heard...” conversation. Hearsay raises suspicion, fear and distrust slightly but never marks the offender as recognized or directly witnessed.
- A recent first-hand murder memory cannot be overwritten by hearsay. Direct witnesses keep the stronger accusation, while rumours are stored in the same bounded per-player NBT memory and load safely in older worlds.
- Kept the existing network protocol (4), optional TaCZ/Visceral boundaries, and normal LivingDeathEvent lifecycle unchanged. Added static regression checks and matching RU/EN translations.
- Verified implementation commit: `4b90ebfc5ee40504d4e2889669a2f70592f16c9e`; localization-validator follow-up: `2c39f07d02b503f458651594e169a7f130557c5e`. GitHub Actions run #332 (`51833208781`) succeeded: 189 RU/EN keys, career/suspicion regression checks, Java 17 `clean build`, and dedicated Forge server smoke-test (`Done (23.979s)!`). Artifact `17867251617` contains `huhumn-0.24.0.jar` (143,734 bytes; SHA-256 `0abb765c37ba8fbc5cd265651e2b15d54060f35a63a7d3f1d51e7541a63a5bb5`). Client in-game, multiplayer, and Visceral interaction tests remain outstanding.

## 0.23.0 — Individual routines and contract timing

- Added six deterministic civilian activity profiles: early bird, day worker, late starter, night owl, wanderer and homebody. They are derived from existing appearance/personality identity, remain stable across reloads, and control the existing casual-walk/social-approach time windows without adding a new NBT field.
- Target dossiers now show the same routine and usual Minecraft-clock hours used by the NPC AI. Completing an accepted contract while the target is inside its normal activity window grants a server-authoritative +40-credit timing bonus.
- Contract grading now checks saved recognition/suspicion memories within 64 blocks, so a living witness who fled the scene is not silently discarded. The Clean grade still requires a nearby witness with line of sight; distant memories do not turn an unrelated scene into Clean.
- Kept the existing network protocol (4), old-world compatibility and optional TaCZ/Visceral boundaries unchanged. Added RU/EN keys and static regression checks for all six time windows, the dossier and server reward logic.
- Verified source commit: `6fb2aff0507682950e0ab1e1ac9705cf7913b8ff`. GitHub Actions run #329 (`51831823230`) passed all checks: 188 translation keys, career/suspicion validation, Java 17 `clean build`, and dedicated Forge server smoke-test. Server log: `Done (23.901s)! For help, type "help"`.
- Artifact ID `17866831300`; JAR size 142,895 bytes; SHA-256 `94219cc077e62fa46a09491fbc4b0e9ab3b2faac785c8c5d27d4a6c4be09157c`.
- Client graphical launch, actual in-game dossier/contract interactions, Visceral behavior in-game and multiplayer remain unverified and must not be described as tested.

## 0.22.0 — Persistent suspicion and launch verification

- Added five NPC suspicion states: unaware, watchful, suspicious, alarmed and identified. Suspicion belongs to each NPC's memory of each player, is bounded to 0–100, and naturally decays by one point per three in-game seconds without a new event.
- Suspicion and recognition are saved to NPC NBT and restored with older-world-safe defaults; existing player memories and social memories remain intact.
- First-hand witnessed assault, robbery, threats and murders mark the visible offender as identified. Rumours add a small suspicion amount but never reveal the player's identity by themselves.
- Successful TaCZ gunfire adds suspicion to nearby civilians: a visible shooter is identified, while shots heard through walls only raise suspicion. NPCs at high suspicion become more wary and may avoid the player; dialogue now changes as suspicion rises.
- Contract ratings now use witness memories created during the active contract. A witness who identified the player or whose suspicion reached the alarm threshold causes Exposed; a scene witnessed without identifying the player is Clean; no witnesses is Ghost.
- Rate-limited contract-board refresh requests to prevent packet/UI spam.
- Added `tools/validate_career.py` to check suspicion NBT fields, career grading, packet IDs/protocol, required translations and key configuration.
- Extended GitHub Actions with a dedicated Forge server startup smoke test (EULA accepted in the temporary CI run directory). A JAR is published only after the server reaches its ready state.
- Verified final source commit `83c29af4dda92272b74e9cc7e67a89bbbac20840` with GitHub Actions run #323 (`51826955998`): translation validation, career regression validation, Java 17 build and dedicated Forge server startup all passed. Server log reached `Done (18.391s)`. Artifact `17865245349`, JAR SHA-256 `44e1e70adaa7967b1275f5fff153df0adc0af218993ca41380c27f9bd5c97706`.
- Client GUI startup and manual in-game contract/multiplayer tests remain outstanding; server smoke success does not claim those tests.

## 0.21.0 — Target dossiers and contract polish

- Fixed contract target selection: temporary ambient pedestrians are no longer eligible, preventing a contract target from being cleaned up when an area unloads or ambient population despawns.
- Fixed cross-dimension completion handling: the career manager now checks all connected players, so a contract can complete or fail even when its owner is currently in another dimension.
- Hardened server validation: clients can accept only a target currently present on their server-generated board; target identity, role, persistence type and radius are rechecked at acceptance.
- Added server-authoritative contract abandonment with a separate abandoned counter; players can now free their active-contract slot without falsely recording a completion or failure.
- Added target dossiers showing the real NPC's generated gender, body type, hairstyle and outfit, plus their personality and behavioural description. These values come from the same saved appearance seed as the rendered player skin.
- Polished the contract board for smaller GUI scales: compact rows, separate dossier/accept actions, active-contract state and an always-visible cancel control.
- Moved the career key from L to P because L is already used by vanilla Advancements; the key remains configurable in Controls.
- Bounded stat increments and sanitized target names before writing them into network strings. Bumped the network protocol to 4 for the updated board packet and cancellation packet.
- Added Russian and English translations for target dossiers and contract controls; the strict localization validator now checks the full key set.

## 0.20.0 — Contract career foundation

- Added a persistent server-side career profile with experience, credits, completed contracts, result grades and failures.
- Added a contract board opened with **L**. The server proposes up to four living civilian NPCs in the current area and supplies their name, personality, distance and reward.
- Added one active contract at a time; the server validates that the selected NPC is alive, is not a police officer and remains within the contract area before accepting it.
- Added server-side completion checks on the normal NPC death event. Results distinguish Ghost (no visible witnesses), Clean (witnesses saw the incident but not the player) and Exposed (at least one witness could identify the player).
- Rewards and career progress are written to the player's persistent data; the client cannot award itself credits or claim a contract completion.
- This is the initial vertical slice. Advanced target routines, full suspicion/alert simulation, authored story missions, equipment planning and extended dossier details remain future work.

## 0.19.0 — Lasting injuries and limp recovery

- Added a persistent, synchronized post-impact injury state for non-lethal hits; severity and recovery time are based on health actually lost after vanilla armour and resistance processing.
- Injured civilians temporarily move 12–26% slower and show a subtle, impact-side-biased limp that fades as they recover, rather than returning to a perfectly normal gait immediately after standing up.
- Repeated impacts refresh the bounded recovery window without allowing its timer to grow indefinitely; injury state is saved in entity NBT and restored safely in old and new worlds.
- Applied the slowdown as a transient attribute modifier so civilian personality speeds, police movement values and other base attributes are not overwritten. The modifier is reconstructed after save/reload.
- Kept the normal living-entity death lifecycle unchanged; Huhumn still does not replace Visceral's corpse, ragdoll or dismemberment handling.

## 0.18.0 — TaCZ gunfire awareness

- Added optional runtime integration with TaCZ's successful server-side shot event; Huhumn has no hard TaCZ dependency and still loads normally without it.
- Nearby civilians can hear successful shots, including shots that miss, and react according to personality: nervous/friendly people sprint away, calm people withdraw, bold people step back and watch, while lazy/curious people react more slowly.
- Added a short, local flee-and-look response that yields to direct combat and knockdowns; repeated shots are throttled per shooter and per civilian to avoid crowd-wide chat spam and expensive scans.
- Kept gun damage, projectiles, wounds, death and corpse handling with TaCZ, Minecraft and Visceral rather than duplicating those systems in Huhumn.

## 0.17.0 — Surrender and arrests

- Police now issue a direct stop warning when they identify a suspect.
- A player can surrender by putting away both held items, crouching and staying within four blocks and line of sight of an officer for two seconds.
- Officers hold fire during a valid surrender; the arrest briefly restrains and marks the player, then releases them automatically without deleting inventory or teleporting them.
- Nearby officers end the pursuit after a successful arrest; disconnected, dead or expired suspects no longer leave officers stuck in an active chase.
- Fixed a reload issue where saved police officers kept their uniform but lost their boosted movement and attack attributes.

## 0.16.0 — Police dispatch and pursuit

- Added an operator-controlled police system: `/huhumn police on|off|status` toggles automatic response for the current server session.
- Witnessed assaults, robberies, threats and murders can dispatch up to two uniformed officers who pursue the identified player for up to 60 seconds.
- Added per-suspect dispatch cooldowns and a six-officer local cap to prevent repeated hits or large crowds from generating unlimited police.
- Added manual `/huhumn police dispatch [count]` (1–6) and `/huhumn police clear` commands for city building and scenario setup.
- Police use the existing player-like NPC model with a separate navy uniform skin, badge, shoulder patches and service cap; their role persists through save/reload.

## 0.15.0 — Local crime rumours

- First-hand witnesses can share a short account with one nearby civilian they already know, using a clear line of sight and a small eight-block radius.
- Rumours are bounded to three additional bystanders per incident, explicitly exclude the victim, and never chain from hearsay recipients, preventing city-wide instant knowledge or unbounded propagation.
- Listeners retain the crime type and offender identity across save/reload, use distinct "I heard..." dialogue and receive smaller trust/fear penalties than eyewitnesses.
- A recent first-hand memory is never downgraded to hearsay; older saves default safely to direct-memory behaviour.

## 0.14.0 — Persistent offender recognition

- Witnesses now remember what they saw (assault, robbery or provocation), not just a generic fear of the player.
- On a later conversation, the same player receives a crime-specific accusation for up to three in-game days; this memory survives world saves and reloads.
- Different incidents apply different trust and fear penalties. Repeated witnessed crimes can make civilians fearful enough to avoid the offender.
- Existing NBT remains backward compatible: older player memories load with no recorded crime type.

## 0.13.0 — Witnessed crime reactions

- Added localized witness callouts when civilians clearly see an assault, robbery or provocation; nervous and friendly people panic, bold and calm people call out the aggressor, while curious and laid-back people react with shock.
- Limited each witness to one recorded reaction per player every eight seconds, with a hard cap of two spoken reactions per incident so repeated hits do not flood chat.
- Persisted the witness incident cooldown in NPC NBT, preserving the behaviour across world saves and reloads.
- Kept the existing three-responder intervention cap and line-of-sight requirements; witnesses behind walls do not identify or react to an unseen attacker.

## 0.12.0 — Controlled city population

- Disabled automatic ambient NPC spawning by default. Fresh worlds no longer generate human crowds unless the server owner opts in through the common config.
- Raised the default urban construction threshold from 18 to 48 blocks, reducing false positives around small cabins and isolated builds.
- Clarified that spawn-egg placement is the primary way to populate a world; ambient passers-by are an optional city-server feature.
- Updated the urban population documentation and README to explain the opt-in behaviour.

## 0.11.0 — Social life, conversations and group strolls

- Reworked acquaintance behaviour: familiar civilians now approach, stop face-to-face and exchange short, localized conversations instead of silently standing together.
- Added six conversation themes (weather, the city, local news, plans, friendship and disagreement), with a second response line visible to nearby players.
- Added persistent per-pair rapport: positive conversations strengthen bonds, disagreements create tension, and strongly negative pairs gradually stop approaching one another.
- Added loose group strolls for two to four familiar civilians, with separate nearby waypoints to reduce entity stacking and path collisions.
- Social activities run only during each NPC's existing active hours and yield to panic, combat, knockdowns, player-follow orders and other danger reactions.
- Saved rapport and conversation cooldowns in NBT; old worlds safely default to neutral relationships.

## 0.10.0 — Urban crowds and ambient population

- Added common-config ambient NPC population for built-up, well-lit areas in the Overworld.
- Population detection counts nearby constructed blocks rather than beds, so NPCs can populate streets, plazas and city builds without being assigned homes.
- Added local NPC caps, staggered spawn checks, bounded candidate attempts, safe-ground/light checks and spacing from existing NPCs.
- Ambient passers-by are marked in NBT and cleaned up after players leave; spawn-egg NPCs remain persistent and unaffected.
- Added configuration for population enablement, spawn radius, local cap, scan interval, urban-density threshold and cleanup distance.

## 0.9.2 — Clear witness identification and body variety

- Witnesses can grieve for a nearby civilian without falsely identifying an attacker they cannot see; criminal memory and retaliation require a clear view of the killer.
- Assault witnesses now need a clear view of both the player and the civilian being threatened; nearby residents no longer react to crimes through walls.
- Acquaintance familiarity now grows only when civilians can actually see one another, preventing social bonds from accumulating through solid terrain.
- Activated five subtle identity-based body-width presets and applied the same scale to rendering and entity dimensions, so visuals and collision bounds stay aligned.
- Clamped persisted height scale to a finite safe range so malformed or edited NBT cannot create invalid NPC dimensions.

## 0.9.1 — Witness voices and lasting murder memory

- Added localized death-scene lines: witnesses can mourn a familiar resident, accuse the killer, panic or react in shock. No more than two civilians speak per fatality to keep nearby chat readable.
- Witnesses who see a player-caused death persistently remember the victim's name, sharply lose trust and gain fear toward the killer.
- Later conversations with the killer can reference the specific victim for up to three in-game days instead of falling back to generic fear dialogue.
- Acquaintances now retain the deceased civilian's name beside their bounded grief value; strong grief can surface in later conversations and gradually fades with the existing in-game decay.
- Added matching Russian and English translation validation and extended the manual witness/persistence test matrix.

## 0.9.0 — Cinematic knockdowns and recovery

- Added a server-authoritative knockdown response to heavier damage. Strong impacts are likely to drop a civilian; sprinting attacks, airborne strikes and axes increase the chance.
- Civilians enter the vanilla swimming/prone pose with a reduced hitbox for about 1.7–3 seconds, stop navigating and cannot attack while down.
- The downed timer and pose state synchronize to clients and are saved in entity NBT, preventing a reload from cancelling a knockdown.
- Civilians stand up after the recovery window and resume the existing AI/retaliation state; water restores the normal swimming pose instead of forcing a standing pose underwater.
- Added a restrained breathing/settling motion and aligned vanilla outer skin layers to the final arm, leg and body animation transforms.
- Knockdown does not replace the mob, invoke death early or interfere with the normal LivingDeathEvent used by Visceral for actual deaths.

## 0.8.9 — Vanilla player models and Visceral-ready compatibility

- Replaced the generic humanoid render model with Minecraft's standard `PlayerModel`, including the vanilla hat, jacket, sleeve and trouser overlay geometry. NPCs now deterministically mix classic Steve-width and slim Alex-width arms.
- Removed the separate custom 3D hair mesh from the active renderer; hair and clothing variation now live in the standard 64×64 player skin layers.
- Kept the standard player silhouette and arm/leg proportions instead of stretching the body width; NPC height variation is now subtle.
- Raised the minimum build/runtime Forge target to 47.3.10 to match Visceral: Ragdoll & Gore for Minecraft 1.20.1. Huhumn does not add a hard dependency on Visceral and leaves death handling to the normal living-entity lifecycle.
- Existing appearance seeds still generate deterministic skins, so already-spawned NPCs keep their identity after world reloads.

## 0.8.8 — Crowd brawls and directional hit reactions

- Expanded local crowd intervention from two to three additional civilians, while keeping a hard cap so a single incident cannot recruit an endless mob.
- Made witness intervention personality-driven: Bold civilians are most likely to fight, Calm and Curious civilians may join, and even Friendly or Nervous civilians can defend a familiar neighbour.
- Familiarity with the victim increases the chance that a witness steps in; frightened civilians still prefer to flee.
- Added synchronized hit direction and impact strength so the recoil pose twists away from side hits and scales with the force of the blow.
- Applied the same capped group-response rule to fatal incidents, so nearby witnesses can join the fight without unbounded escalation.

## 0.8.7 — Death witnesses and civilian grief

- Added a server-side death-witness event: nearby civilians with line of sight react when another civilian is killed.
- Familiarity changes the emotional impact. NPCs who knew the deceased build a bounded, persistent grief value tied to that acquaintance; grief fades gradually over subsequent in-game days.
- Nervous and Friendly witnesses flee the scene at a sprint; other personalities pause and look toward the death location, while Bold civilians may confront the attacker.
- Kept local intervention capped at two additional responders and ensured a fatal hit does not cancel a witness who had already started fighting.
- Added a dedicated AI priority for the brief shock response so panic, avoidance and active combat always take precedence.

## 0.8.6 — Trust-based civilian follow behaviour

- Added a fourth configurable interaction key (K by default) to ask a familiar civilian to accompany the player; pressing it again dismisses the civilian.
- Follow requests require prior interaction, sufficient personality-based trust and low fear; civilians can decline or report that they are already following someone.
- Added a two-minute escort window, persistent follow state, distance limits and a dedicated follow AI goal.
- Following yields to combat, panic, armed-player avoidance and witness escape; the NPC runs to catch up when it falls behind.
- Added Russian and English translations and localization checks for the new action.

## 0.8.5 — Corner interaction hints and sprinting escapes

- Replaced the large interaction HUD panel with three compact, shadowed key/action hints in the upper-left corner; no background panel or centre-screen prompt is drawn.
- Increased civilian escape navigation speed and distance for panic, monster avoidance and armed/threatening-player avoidance.
- NPCs visibly sprint while fleeing, with a forward-leaning run pose and opposing arm motion; witness flight also receives a short sprint burst.
- Renamed interaction prompts to neutral contextual action wording in Russian and English.

## 0.8.4 — More consistent AI priorities and social memory decay

- Prevent monster avoidance and armed-player avoidance goals from interrupting an NPC that is actively retaliating against a player.
- Stop social-approach behaviour from starting or continuing while an NPC has a combat target or is retaliating.
- Forget an acquaintance after seven in-game days without another meeting; the existing eight-contact cap remains in place.

## 0.8.3 — Prevent queued menu key actions

- Consume Talk, Provoke and Rob key clicks before checking whether a world is loaded.
- Prevent a key press made at the title screen or while disconnected from being replayed unexpectedly after joining a world.

## 0.8.2 — Bounded client texture cache

- Replaced the unbounded NPC skin texture map with a 512-entry least-recently-used cache.
- Release the evicted DynamicTexture through Minecraft's texture manager so long-running worlds do not retain every civilian skin indefinitely.
- Kept generated appearance deterministic; a skin recreated after eviction uses the same saved appearance seed and gender.

## 0.8.1 — More expressive civilian faces

- Added ten deterministic face-detail styles, including neutral, friendly, tired, stern, worried, glasses, freckles and surprised looks.
- Kept facial marks inside the standard 8×8 front-face UV; expressions derive from the existing saved appearance seed.

## 0.8.0 — More distinct civilian clothing

- Added 16 deterministic pixel-art clothing motifs, including shirts, zip jackets, hoodies, vests, coats, sweaters, polo shirts, utility jackets, scarves, cardigans, service uniforms and graphic tops.
- Kept every motif inside the front torso UV face of the standard 64×64 player skin layout; no external textures or dependencies were added.
- Clothing style is derived from the NPC's saved appearance seed, so outfits remain stable after world reloads.

## 0.7.2 — Ready-to-play polish and audit fixes

- Added the missing spawn egg item model and extended localization validation to check the model resource.
- Moved the interaction HUD above the hotbar and made key/action spacing adapt to the actual bound key label.
- Added a persistent 30-second per-player robbery cooldown per NPC to stop emerald farming by repeated key presses; both failed and successful attempts trigger it.
- Fixed an escaped literal newline in the README feature list.

## 0.7.1 — Visible hit reaction

- Added a dedicated humanoid civilian model that layers a short flinch pose (torso, head and both arms) over walking and attack animations while hurtTime is active.
- Kept the standard Minecraft hurt tint and knockback, without adding artificial vertical hopping or changing damage values.

## 0.7.0 — Combat behaviour and bounded group response

- Replaced the generic melee goal with a server-authoritative civilian combat loop: approach, visible wind-up, contact-time range/line-of-sight validation, strike and recovery.
- Added personality-specific combat pacing and pursuit speed so Bold, Calm, Nervous, Friendly, Lazy and Curious civilians do not all attack identically.
- Added a short attack telegraph with an arm swing and sound cue; hits still use Minecraft's native humanoid hurt animation and knockback handling.
- Direct assaults can provoke a counterattack from Bold civilians and, less often, Calm or Curious civilians; other personalities retain their panic/flight tendency.
- Prevented the panic goal from overriding an NPC's active retaliation, removing the conflicting run-away-and-attack behaviour.
- Capped local witness intervention at two additional Bold responders per incident area, counting already-engaged responders and processing the nearest witnesses first.
- Revalidated distance and line of sight at the actual strike moment so a player can avoid a delayed hit by stepping away or breaking sight.
- Kept trust/fear memories bounded and persistent; no unbounded crime log or per-tick world scan was added.

Build status and in-game verification are tracked separately. A successful automated build confirms compilation and packaging, not animation feel, pathfinding quality or dedicated-server runtime behaviour.

# Changelog

## 0.2.0 — Civilian memory and dialogue

- Added six personality-specific conversation styles.
- Added first-meeting, repeat-meeting, armed-player, trusted-player, fearful and distrustful replies.
- Added English and Russian localization for all 27 dialogue lines, plus the civilian entity and spawn egg names.
- Added per-NPC, per-player trust and fear memory keyed by player UUID.
- Persisted social memory in entity NBT and capped it at 12 remembered players per NPC.
- Limited relationship changes to one update per player every 100 game ticks.
- NPCs are persistent world inhabitants and avoid players they have learned to fear; selected personalities also avoid visibly armed players.
- Direct and projectile attacks are attributed to the player, where the projectile exposes its owner.
- Improved automated build documentation and regression checklists.

The automated build confirms compilation and packaging. Client rendering, pathfinding, save/reload behaviour and multiplayer interactions still require in-game verification.


## 0.3.0 — First daily routine

- Added personality-specific activity windows, from shorter routines for Lazy and Nervous civilians to longer daytime activity for Curious and Bold civilians.
- Civilians look toward nearby residents, adding a basic social-awareness cue.
- Casual walks stop outside each NPC's activity window; panic and threat responses remain active.
- This lays the groundwork for later home, work, sleep and relationship schedules; those systems are not yet implemented.


## 0.4.0 — NPC acquaintance memory

- Added bounded NPC-to-NPC acquaintance records, keyed by persistent entity UUID.
- Civilians periodically notice up to three nearest residents within ten blocks.
- Server scans are staggered by entity UUID and run every 100 game ticks to reduce synchronized work.
- Both sides remember familiarity and encounter count; an encounter is counted again only after at least 30 seconds apart.
- Acquaintance memory is saved in NBT, capped at eight records per civilian, and safely defaults for older saves.
- Existing player trust/fear memory, dialogue and personality-based schedules remain intact.

The build validates translations and compiles/packages the mod. Runtime performance, social behaviour, and save/reload compatibility still require in-game testing with multiple civilians.

- Added a low-frequency social approach goal: familiar civilians can walk toward remembered acquaintances during active hours.
- Social approaches have cooldowns and deterministic pair ownership to prevent NPCs from repeatedly chasing one another.


## 0.5.0 — Direct civilian interactions

- Added an in-world interaction prompt while aiming at a civilian within six blocks.
- Added three configurable key mappings in Controls: Talk, Provoke and Rob.
- Added a server-validated interaction packet with entity, distance, alive-state and line-of-sight checks.
- Provoke temporarily makes the civilian retaliate with a melee attack; civilian attack damage and knockback are explicitly configured.
- Robbery uses personality and remembered fear to determine whether the civilian gives in. Successful intimidation yields 1–3 emeralds and makes the civilian flee; failure triggers an angry response.
- Added Russian and English strings for all prompts, key names and outcomes.
- The automated localization validator now checks the new interaction UI and response keys.

The build can validate code and packaging, but the HUD layout, key conflicts, combat feel and server-side behaviour still require in-game testing.


## 0.6.0 — Witness reactions

- Added local witnesses for assaults, direct provocations and robberies.
- Civilians within 12 blocks with line of sight remember the player as a threat.
- Witnesses lose trust and gain fear; nervous and friendly personalities attempt to flee.
- Witness reactions use the existing bounded, persistent player-memory data.
- The witness query runs only when a crime event occurs, avoiding a continuous world scan.

In-game checks still needed: confirm line-of-sight witness selection, group reactions, pathfinding around obstacles, and save/reload persistence.
