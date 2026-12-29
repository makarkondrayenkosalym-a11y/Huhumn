## Current release: 0.76.5

Huhumn 0.76.5 adds an individualized idle weight shift for residents who are standing calmly. Subtle body, shoulder, leg and head-settling movements use different deterministic phases derived from each NPC's existing appearance seed, so a group no longer sways in perfect unison. The motion fades smoothly as walking begins and stays out of conversations, smoking, sprinting, injury and damage reactions. Existing gaze tracking remains visible.

This is client-side model animation only: no new AI goal, recurring scan, tick loop, entity-data field, packet, NBT value, model geometry, appearance-seed roll or dependency is added. Network protocol remains **12**. Huhumn 0.76.4 upper-body gaze follow-through, 0.76.3 gait, 0.76.2 City Population Hub density changes and 0.76.0 clothing materials/ambient greetings remain included.

**Build status:** CI verification pending. Automatic validators, Java 17 Gradle build, dedicated Forge server startup and JAR upload must all pass before 0.76.5 is considered ready.

**Manual client review required:** watch groups of idle residents from front and side, approach them to check the fade into walking, and confirm conversation, smoking, injury, damage, surrender, knockdown and seated poses remain unchanged. Dedicated-server startup does not exercise client animation rendering.

## Previous release: 0.76.4 — Natural torso and shoulder follow-through

Huhumn 0.76.4 shares a restrained fraction of the existing smoothed head-look angle with the torso and shoulders while keeping the head aimed at the target. Walking and active conversation subtly strengthen the body follow-through. No AI scan, tick loop, network, NBT, geometry or dependency changes were added; protocol remains **12**.

**Verified:** GitHub Actions run #582 (https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52570815201) passed all validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload. Artifact 18165234239, huhumn-0.76.4.jar, 435,986 bytes; SHA-256 2a4df704f2926f6622d032c43b7c5bfb7ae44c0daf41e63c1c2ca9b857635801.

Manual client visual review of target gaze, head/body alignment and special poses is still required; dedicated-server startup does not render animations.


## Current release: 0.76.3

Huhumn 0.76.3 improves the visible human gait while retaining the vanilla humanoid animation as its base. A dedicated gait layer adds a restrained pelvis bounce, alternating foot clearance, small stride-dependent leg lift, shoulder counter-swing and a head that resists torso rotation. Sprint arm pumping now follows the actual movement phase rather than an unrelated wall-clock oscillation. The existing injury limp, conversation gestures, sitting, surrender, knockdown and recoil layers remain intact.

Version 0.76.2 city-population improvements and the 0.76.1 clothing/ambient-speech and movement layers remain included. No model geometry, synchronized entity data, packets, NBT fields, identity seeds or required dependencies changed; network protocol remains **12**.

**Build status:** CI verification pending. Automatic validators, Java 17 Gradle build, dedicated Forge server startup and artifact upload must all pass before this release is considered ready.

**Manual client review required:** inspect walk/run cycles from front and side, transitions into and out of movement, foot-ground contact, injury limp, clothing layers, and seated/social/surrender/knockdown priorities. Dedicated-server startup does not exercise client animation rendering.

## Current release: 0.76.2

Huhumn 0.76.2 makes the City Population Hub fill districts more actively without turning it into an unbounded player-centred spawner. Fresh configs use a base local cap of 16 residents, an 180-tick hub check interval and eight candidate attempts per check. At density 3 the effective local cap reaches **48 NPCs** and each hub evaluates up to **16 candidate positions**.

The density formulas also strengthen older saved configs: the cap receives a small density-based allowance, attempts increase with density, and the effective interval is shortened by a further 25%. A pre-existing config with density 3 therefore benefits even when Forge preserves its older base values. Existing safety rules remain: hubs only scan loaded chunks, require a built-up district, avoid nearby residents/monsters, keep spawn positions out of the player's immediate area and forward view, and share the global scan/spawn throttles.

Version 0.76.1 movement improvements and 0.76.0 clothing materials/ambient speech remain. Network protocol is still **12**; no entity-data, packet, NBT, appearance-seed or dependency changes were made.

**Build status:** CI verification pending. All validators, Java 17 Gradle build, dedicated Forge server startup and JAR upload must pass before this release is considered ready.

**Manual checks:** activate a City Population Hub in a dense built district with a fresh config and an older `huhumn-common.toml`; compare arrival rate and local cap, confirm that no NPC appears in view or inside unsafe terrain, and watch server tick time as the district approaches 48 residents.

## Current release: 0.76.1

Huhumn 0.76.1 keeps the 0.76.0 all-side clothing materials and ambient speech bubbles, and adds a more natural movement layer over Minecraft's normal humanoid walk cycle. NPCs now have subtle hip/shoulder weight transfer, a steadier head, small foot-impact motion and seed-phased breathing while standing. Existing seated, surrender, knockdown, injury, social gesture and sprint poses remain separate and retain priority.

The spawn/render registration checks now explicitly cover the NPC spawn egg, living-entity attributes, the client-only renderer event, and the base/hair/headwear model layers. This is a regression audit, not a substitute for testing the actual Minecraft client with the user's crash report.

Network protocol remains **12**. No new packet fields, appearance rolls, persistent NBT values or required dependencies were added. Existing worlds and NPC identities remain compatible.

**Build status:** CI verification pending. Automatic validators, Java 17 Gradle build and dedicated Forge server startup must pass before this release is considered ready.

**Manual client review required:** test the spawn egg in a fresh world and an existing world, then inspect walking, sprinting, idle breathing, sitting, surrendering and knocked-down NPCs. Dedicated-server startup does not exercise the client renderer.

## Current release: 0.76.0

Huhumn 0.76.0 adds a material-aware finish to the generated 64×64 NPC skin. The finish is applied independently to the torso front/back/sides, both sleeves and their outer layers, and all four trouser-leg surfaces. Denim receives a restrained diagonal twill, knitwear gets fine ribs, coated outerwear gets a directional grain, and uniforms use a tighter weave. Transparent pixels, exposed skin and the separate 3D footwear atlas are left untouched. Existing appearance seeds and UV layout are preserved.

Residents can now occasionally greet or comment on a visible player who walks nearby. The overhead bubble reuses the established personality, first/return meeting, trust, fear, suspicion, crime-memory and disguise dialogue; it does not send unsolicited chat messages. NPCs only do this while calm, standing and able to see the player, with a per-resident 90–180 second cooldown. Crouching, combat, panic, social conversations, smoking and other active behaviours suppress the greeting.

Network protocol remains **12**: the update reuses the existing synchronized talk-bubble data and adds no packet fields, required dependencies or persistent NBT fields. The new cooldown is transient and old worlds keep their existing appearance identities.

**Build status:** CI verification pending. Automatic validators, Java 17 Gradle build and dedicated Forge server startup must pass before this release is considered ready.

**Manual client review required:** inspect every clothing surface on classic and slim NPCs from front, back and both profile angles; check texture readability at normal game distance, headwear/hair overlap, and confirm the new walk-by bubbles do not appear during combat or spam a stationary player. Dedicated-server startup does not test live client rendering.

## Current release: 0.75.0

Huhumn 0.75.0 makes each contract reflect the target's actual nearby street activity. The board samples the loaded 24-block area around each offered resident, counts up to **12 nearby civilians**, and labels the street quiet, steady or busy. This is a bounded local query; it does not force-load chunks or scan the entire city.

Offers now receive one fixed complication based on the visible target role/personality and nearby crowd: **Crowded witnesses**, **Watchful target**, **Nearby patrol**, or standard conditions. The complication and activity count are stored when the contract is accepted and remain unchanged until it is completed or abandoned.

The three complications affect gameplay rather than just the briefing: crowded streets expand the witness-memory search from **64 to 80 blocks** and the visible-scene radius from **18 to 26 blocks**; watchful targets reduce the allowed suspicion during spyglass stakeout from **35 to 18**; patrol contracts require police to be at least **36 blocks** away during extraction instead of 24. Security-guard targets receive the patrol modifier; busy streets can receive the crowd modifier. Existing target grading, safe-extraction payout, rank tiers and optional bonus objectives remain server-authoritative.

The contract board and dossier now display local activity, nearby resident count and the complication before acceptance; the active contract keeps showing the selected risk. The contract-board packet adds these fields and network protocol becomes **12**, so client and server must both use Huhumn 0.75.0. Old saves without environment tags load as standard conditions and continue their current contract normally.

**Verified:** [GitHub Actions run #575](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52485123104), tested commit `c227ba1199affef88877cb277a166ec961678d81` — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.

**Artifact:** `18129761295`, `huhumn-0.75.0.jar`, **434,013 bytes**, SHA-256 `aa6d8071fa73639c7786ceb79192c5824c20d9a0b9562c070e993b6219687ef0`. ZIP SHA-256: `e3ec154104b44430e83c267ce2c19c385f8d3038dadc6fe4875391d05f113929`. JAR metadata confirms mod version **0.75.0**; Minecraft 1.20.1 / Forge 47.3.10 are the project build targets.

Manual checks remain necessary for live street counts, each complication, extraction clearance, crowd witness grading and small-screen UI.


### Previous verified release: 0.74.0 — Rank-unlocked contract tiers and bonus objectives

Huhumn 0.74.0 expands the contract career into four rank-unlocked tiers: **Street**, **Professional**, **Elite** and **Black**. Recruit and Runner ranks see Street contracts; Contractor and Operator unlock Professional; Specialist and Phantom unlock Elite; Legend unlocks Black. Tier rewards scale to **100%, 135%, 175% and 225%** of the base offer, with additional XP for higher tiers. The tier roll is stable for the player/NPC pair at a given career rank, so refreshing the board does not reshuffle an offer.

Every offer also carries one optional bonus objective: complete the full spyglass stakeout (**+25% reward, +15 XP**), act during the target's normal active hours (**+30%, +20 XP**), or achieve a Ghost result with no witnesses or alert (**+40%, +25 XP**). Missing an optional objective does not fail the contract or remove its main reward. Objective completion and its bonus are resolved on the server and saved with the pending extraction payout; the bonus is only awarded after a safe extraction.

The board and target dossier now show tier, objective and possible bonus before acceptance. The active-contract card preserves this information during the job. The existing extraction, clean streak, witness grading, target routines and rank progression are retained. The contract packet now carries offer and active-contract tier data; network protocol is **11**, so client and server must both use Huhumn 0.74.0. Older active contracts without a saved objective migrate as legacy contracts with no extra objective.

The dense-city defaults from 0.73.0 remain unchanged: fresh configs use density 3, local cap 42 residents and bounded hub-based spawning. Existing huhumn-common.toml values are preserved.

**Verified:** [GitHub Actions run #574](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52473872707), tested commit `b1be2e426efa069edf0689c9184a1d80d2f50470` — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.

**Artifact:** `18125281351`, `huhumn-0.74.0.jar`, **431,793 bytes**, SHA-256 `ea64d7fae64e9322ed385712f1b15ab1c1be76b355f4455f8c12d4f3b6bfad5a`. Artifact ZIP SHA-256: `3397c335b54e0be7d6c90f903308b573554c5d147b287176ce2f761058276609`. JAR metadata confirms Minecraft **1.20.1**, Forge **47.3.10**, mod version **0.74.0**.

**Manual gameplay review still required:** try one contract of each objective type, verify rank unlocks, miss an objective and confirm the base reward is kept, then complete safe extraction and confirm challenge payouts. Check compact-screen board/dossier layout and old-save active-contract migration. The dedicated-server smoke-test does not render the client UI or simulate a live city.

### Previous verified release: 0.73.0 — Killer career extraction and denser city districts

Huhumn 0.73.0 turns a successful contract into a two-stage operation. Taking down the contracted resident no longer pays out immediately: the player must leave the scene by at least **64 blocks** within **120 seconds** and have no police officer within **24 blocks**. Safe extraction then finalizes the contract and grants an extra **35 credits + 15 XP**. Failure by timeout, dimension change or death during extraction records a failed contract and breaks the clean streak. All pending state is saved in the player's career NBT.

Ghost and Clean contracts build a consecutive clean-operation streak. Every third successful contract adds **75 credits + 25 XP**; an exposed result, failure or abandonment resets the streak. The board now displays the streak and an extraction countdown/progress bar. The contract offer also displays the resident's routine hours, giving players a reason to study a target before accepting the job. Existing seven career ranks and perk thresholds remain; the board announces when earned XP promotes the player.

The city population default is raised to density **3 (dense city)**. With a fresh default configuration this scales a hub district to **42 residents**, a **56-block** radius, **80-tick (4-second)** hub checks and up to **12 candidate positions** per check. The global expensive-scan limiter remains at **2 ticks**, city hubs remain the only spawn anchors, and the manager still never force-loads chunks or runs a player-centred scanner.

**Important for existing installations:** Forge keeps values already saved in `huhumn-common.toml`. To use the dense profile, make sure `urban_population.spawn_density=3`. If an older file still has `max_npcs_per_anchor=12`, density 3 yields **36** local residents; a fresh config uses the new base value 14 and yields **42**. Other saved tuning values are also preserved.

The contract-board packet now carries extraction state, remaining time and clean streak. Network protocol is **10**; the client and server must both use Huhumn 0.73.0. Existing player career NBT receives safe defaults for the new fields; no new dependencies, blocks or items are required.

**Verified:** [GitHub Actions run #572](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52471078455), final tested source commit `d8d74d2ce91041a9cddfafbd3518ecc5acc71666` (feature commit `3aebcbf970ae7c02ca8bd9ea0e5933570264763c`) — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.

**Artifact:** `18123842278`, `huhumn-0.73.0.jar`, **429,167 bytes**, SHA-256 `e9f44388d113f8fae16244784b21eced379c613c6a230d259624136006225fa9`. Artifact ZIP SHA-256: `6038d0122b55969c10040fad1c00d047e819356a60cca5bebe44185d2de1679f`. JAR metadata confirms Minecraft **1.20.1**, Forge **47.3.10**, mod version **0.73.0**.

**Manual gameplay review still required:** try a complete contract from acceptance through spyglass surveillance, completion and extraction; check death, timeout, police proximity, dimension change and save/reload; complete three Ghost/Clean contracts and confirm the milestone payout; test exposed/failure streak resets and rank-up notification. In a built city, test a hub with a fresh config and an older `huhumn-common.toml`, verify the population cap and observe server tick performance. CI starts a dedicated server, but it does not simulate a live city or visually test the client UI.

### Previous verified release: 0.72.0

### Previous verified release: 0.72.0

Huhumn 0.72.0 expands conversations beyond generic greetings. After the first meeting, residents can bring up the current weather (rain, storm or clear skies), time of day, their own daily routine (work, home or meeting people), or how busy their street is. Each topic has separate dialogue for all six personalities: calm, friendly, nervous, bold, lazy and curious.

Residents remember the last small-talk topic and its context separately for each player. On a later visit they can make a one-time follow-up about that conversation, then move to another topic instead of repeating the same category. Topic memory and timestamps are stored in the resident's existing player-memory NBT; old saves load with safe defaults. Repeated clicks inside five seconds do not reroll topics or farm relationship gains. The short bubble remains tied to an actual player interaction.

The new context query is performed only when a player talks to a resident, not in the NPC tick loop. It samples nearby persistent residents while excluding ambient pedestrians and police. No new items, blocks, required dependencies or network packet/entity-data fields are introduced. Network protocol remains **9**.

**Verified:** [GitHub Actions run #569](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52468373149), final tested source commit `4cf1cce98258e9046b4c7f3252a5d5fa4fc9b6be` (feature commit `b4694ec9d605753e4e4d552f081c803b33d6153c`) — **success**. All seven validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.

**Artifact:** `18120909996`, `huhumn-0.72.0.jar`, **425,719 bytes**, SHA-256 `2a48697c51b75057aec6cc0371e06ba7b13c3965bf978050c701d576a8e3a13c`. Artifact ZIP SHA-256: `c7066be5bafc60b3b2a1b39e8910707da8aa351639f62c6f203779216e242ab0`. JAR metadata confirms Minecraft **1.20.1**, Forge **47.3.10**, mod version **0.72.0**.

**Manual client review still required:** try each personality and each topic during rain, thunder, clear weather and different day periods; compare busy and quiet streets; leave and revisit an NPC to test one-time follow-up; save/reload and confirm topic memory survives; test old worlds and RU/EN text. CI verifies dedicated-server startup and compilation, not graphical rendering or in-world dialogue balance.

### Previous verified release: 0.71.0

The 0.71.0 city-career update added a reusable burner phone. Using it opens the existing server-authoritative contract board from the player's current location; the phone reuses the established rate-limited board request and is available through the gear shop for 120 credits. It does not duplicate contract logic or bypass server-side validation. A legacy 16px clothing-icon validation was also retained for compatibility.

**Verified:** [GitHub Actions run #567](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52466975237) — all seven validators, Java 17 build, dedicated Forge server startup and JAR upload passed.

### Previous verified release: 0.70.0

Huhumn 0.70.0 adds short, localized speech bubbles above residents when the player talks to them. The full response is still sent to the interacting player's chat with the resident's name. Bubbles are synchronized as translated chat components, shown for **70 game ticks (3.5 seconds)**, and cleared by the server; they are transient and are not written to resident NBT.

Greetings and comments use the existing resident memory and personality systems: first meeting vs. return visit, trust, fear, suspicion, distrust, remembered grief and recent witness information. Six personalities have separate short greeting variants. Residents can also comment on the player's weapon, urban mask/disguise set, gambler hat and city cap. Police and surrender interactions have their own brief lines. The chat message remains the full localized dialogue, while the overhead line is intentionally shorter.

The synchronized entity data schema changed, so the network protocol is now **9**. Both client and server must use the same release. The update adds no required dependencies, new network packet types or persistent speech-bubble save fields.

**Verified:** [GitHub Actions run #565](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52465130178), tested source commit `e48d3015f2d712cc5c33fbd5173a9de5e46f2392` — **success**. All seven resource/regression validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.

**Artifact:** `18120623667`, `huhumn-0.70.0.jar`, **416,011 bytes**, SHA-256 `98ba3e3173c201a85f8b68dd63a3a8a22e938edce793aab6f02559d9d7a39e1b`. JAR metadata confirms Minecraft **1.20.1**, Forge **47.3.10**, mod version **0.70.0**. Artifact ZIP SHA-256: `e0106b9295f6fead2dfad084fd2e597e4d7c225ab85b68324171864061ff9155`.

**Manual client review still required:** check speech-bubble placement and clipping at different GUI scales and camera distances; test classic/slim residents, hats and hair; check first/repeat greetings and all memory priorities; test RU/EN text and a two-player session (only the talking player should get the chat line, while nearby clients see the synchronized bubble); confirm bubbles expire and do not return after save/reload. CI verifies dedicated-server startup, not the actual client renderer.

### Previous verified release: 0.69.0

The 0.69.0 city-life and wardrobe update added four seed-stable civilian outfit styles, more detailed 3D scarf/tie/bracelet accessories, the undercover jacket and cargo trousers, and the witness-envelope interaction for second-hand murder rumours. The envelope cannot erase a resident's first-hand identification. **Verified:** [GitHub Actions run #561](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52463884139) — success, including Java 17 build and dedicated Forge server startup.

### Previous verified release: 0.68.0

The 0.68.0 city-population update makes the **City Population Hub** fill player-built districts more actively. A new `urban_population.spawn_density` setting defaults to **2 (busy city)** and scales the existing saved base-config values. Existing worlds receive the increase even when an older `huhumn-common.toml` still contains the previous limits. Density can be set to 1 (normal), 2 (busy) or 3 (dense).

At the default density of 2, the effective radius grows from 40 to **48 blocks**, the district cap grows from 12 to **24 living NPCs**, each hub checks for arrivals every **120 ticks (6 seconds)** instead of 240, candidate samples increase from five to **eight**, and the global successful-spawn cooldown falls from 80 to **40 ticks (2 seconds)**. The first arrival delay is shortened to 100–219 ticks (5–11 seconds). The global expensive-scan limiter remains at two ticks, and each scheduled hub check still adds at most one NPC.

The system remains anchor-only: no player-centred world scanner, no force-loaded chunks, no visible pop-in, no spawning in natural wilderness and no automatic removal of hand-placed NPCs. Existing city-build validation, daylight/open-sky requirements, player spacing, hostile-mob clearance, hidden-from-view checks, ambient despawn behaviour and saved scheduled block ticks remain in place. `/huhumn natural status` now also reports the effective density multiplier.

**Verified:** [GitHub Actions run #555](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52370818056), source commit `cc14390c465ff5f38cada854098669bdfac87622` — **success**. All seven regression/resource validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.

**Artifact:** `18081787802`, `huhumn-0.68.0.jar`, **402,207 bytes**, SHA-256 `94d1f6b9ba6a6016f1516c463754d3d007a78178dcc1186fe045938fbff4bd67`. JAR metadata confirms Minecraft **1.20.1**, Forge **47.3.10** and mod version **0.68.0**. GitHub artifact ZIP SHA-256: `7970baa47b6439eb53404429965c76034c1781f987cff874f50258826c7af4b4`.

**Manual tests still required:** place a hub in an established city district, observe arrival rate and final crowd size, try density values 1 and 3, check that NPCs appear outside the camera view, verify that nearby hubs do not create bursts, and measure server tick time with a busy district. CI starts a dedicated server but does not build a live city or measure long-running population performance.

### Previous verified release: 0.67.0

Version 0.67.0 rebuilt the NPC hair silhouette with a rounded crown, separate forelocks, sculpted side locks and three rear locks, using a dedicated 128×128 directional hair atlas. All 18 hairstyle IDs and saved appearance seeds remained unchanged.

**Verified:** [GitHub Actions run #553](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52367561758) — **success**.

**Artifact:** `18080906890`, `huhumn-0.67.0.jar`, **401,608 bytes**, SHA-256 `508db4de73032abceaf5a06deb9a0be5d0577c351e35e77d8b3b73e6c15de700`.

### Previous verified release: 0.66.0

Version 0.66.0 attached the existing seed-stable 3D footwear layer to Huhumn's persistent corpse renderer. A corpse retains the same shoe style as its source resident and the footwear follows the settled prone leg pose. Visceral's separate ragdoll renderer is not modified.

**Verified:** [GitHub Actions run #549](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52358033391) — **success**.

**Artifact:** `18077695127`, `huhumn-0.66.0.jar`, **399,887 bytes**, SHA-256 `9219e620073f8fafec79648d40c2b83abbf09d5366ee85f6317ef5029614bb85`.

### Previous verified release: 0.65.0

Version 0.65.0 introduced the five seed-stable 3D shoe styles on living residents: sneakers, leather shoes, work boots, high-tops and running shoes. The raised upper/sole geometry and seed-matched 64×64 material atlas remain unchanged in 0.66.0.

**Verified:** [GitHub Actions run #545](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52337489721), source commit `6bbf069bf1d1aa8866c5cf2baa8b70fee6959268` — **success**.

**Artifact:** `18067782174`, `huhumn-0.65.0.jar`, **399,765 bytes**, SHA-256 `a873bc10b7c17565412ad8824f77834a97e2cea23360972427c82abbc95a6908`.

### Previous verified release: 0.64.0

The 0.64.0 appearance polish replaced the noisy eye algorithms with a consistent two-pixel eye on the live 8×8 face UV: one warm off-white sclera pixel and one seed-selected iris-colour pixel. Extra pupil/highlight specks, random moles/freckles, nose marks and scattered blush were removed. Dossier portraits use the same seed-derived eye colour and a matching larger eye design.

Hair atlases use directed highlights for straight/long styles, compact curls, diagonal braid ribbons, bun wraps and short crops. Clothing UVs use a subtle diagonal weave rather than sparse random speckles. Face, hairstyle, outfit and headwear IDs and saved appearance seeds remain unchanged.

**Verified:** [GitHub Actions run #543](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52334642403) — **success**. All seven validators, Java 17 Gradle build, dedicated server startup and artifact upload passed. Artifact `18065818986`, `huhumn-0.64.0.jar`, **394,654 bytes**, SHA-256 `a7a727350be2a17702bad4de3a2d5292bba7797e50256bd754c78583fea207f8`.

### Previous verified release: 0.63.0

The 0.63.0 appearance update adds a client-side 3D outfit-detail layer over the existing deterministic 64×64 NPC skin system. Selected outfits have raised geometry instead of relying only on painted pixels: tailored coats/blazers receive angled lapels, collars, a tie and buttons; zip/fleece/cardigan looks gain collars, raised pockets and zipper details; hoodies gain a rear hood shell, drawstrings and a kangaroo pocket; workwear gains utility pockets, shoulder tabs, a radio and reflective bands; police uniforms gain epaulettes, a collar and a raised front placket.

The layer selects details from the already-saved `outfitVariant` and uses each NPC's existing generated skin texture, so its fabric colours stay matched to that resident. Geometry copies the animated torso transform and is registered only on the client. Existing appearance seeds, 64 outfit IDs, hairstyles, face variants, headwear, accessories, NBT data, packets, network protocol and required dependencies are unchanged.

The 0.62.0 personality-driven conversation system remains included, as do the 0.61.0 paired conversations and 0.60.0 bench-rest routines. The city-hub retry fairness and `/huhumn natural status` diagnostics remain included. Protocol remains **8**.

**Verified:** [GitHub Actions run #540](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52328506171), tested source commit `51c5bbf128f20e2ae0fc337812fed47c354d8943` — **success**. All seven regression/resource validators, Java 17 Gradle build, dedicated Forge server startup smoke-test and JAR upload passed.

**Artifact:** `18065180232`, `huhumn-0.63.0.jar`, **394,955 bytes**, SHA-256 `d20fb77c395a5fedacd56004c30c7c5348fa01492d3fad21b14a1651955cd244`. JAR metadata confirms Minecraft **1.20.1**, Forge **47.3.10** and mod version **0.63.0**.

**Manual tests still required:** inspect the new 3D details in the actual client from front, side and back; confirm lapels, tie, pockets, hood and radio remain attached while walking, looking, sitting and falling; check intersections with backpacks, necklaces and body types; compare slim/classic arms; and verify multiplayer client rendering. CI verifies registration, compilation and dedicated-server startup but cannot display the client renderer or catch all visual clipping.

### Previous verified release: 0.53.0

The 0.53.0 city-life update expands murder witness logic into a probability model. A witness now needs a line of sight and a useful viewing distance; darkness, a shooter far from the victim, and the urban mask/hoodie reduce direct identification. A complete disguise still carries a small chance of recognition at close range, while a distinctive gambler hat or city cap remains memorable. An unidentified incident can still lead to an anonymous police investigation.

Civilian deaths now leave a persistent, prone body with the resident's generated skin, clothing and identity. Residents can discover a body later, panic and raise an anonymous report. Rare sanitation workers in reflective vests approach discovered bodies and remove them after a short cleanup task. Bodies disappear automatically after five in-game minutes if nobody cleans them.

Residents now have deterministic young-adult, adult, middle-aged and senior profiles. The old narrow height values are migrated to a wider seed-based range; existing residents retain their identity seed, while height, body width and grey hair create more visible differences. Death dialogue and corpse-discovery callouts now have multiple localized variations.

The update preserves protocol **8**, existing contract packets, career data and required dependencies. No existing item ID or network packet layout is changed.

**Verified:** [GitHub Actions run #504](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52245743936), tested source commit `36ec9e6473b30fe975a5c1c8e42b375e16c92e91` — **success**. Passed RU/EN localisation, PNG integrity, career/witness/corpse regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact `18029079083` contains `huhumn-0.53.0.jar`, **341,629 bytes**, SHA-256 `9cd911c51c465cb42aaecfb991c0364fe0e9c7d6ef828c57ab29defb6c45a7e2`. JAR metadata confirms Minecraft **1.20.1** and Forge **47.3.10**.

**Still requires manual client testing:** inspect prone body alignment on classic/slim resident models, confirm how headwear sits on bodies, test witness probabilities in daylight/night and from long range, and verify sanitation worker approach/cleanup timing in a live world. CI confirms compilation and dedicated-server startup, not rendered client behaviour.

### Previous verified release: 0.52.0

### Previous verified release: 0.51.0

The 0.51.0 city-life update expands the deterministic civilian wardrobe from 60 to 64 styles. The four new outfits are a leather biker jacket, corduroy jacket, hooded winter parka and shirt with a tailored waistcoat. Their pixel details cover the front, back, sleeves and trouser UVs. The same clothing IDs are supported by dossier portraits and the contract-board packet decoder.

Three rare personal details are added to otherwise unburdened residents: a fabric city-ID lanyard, wristwatch and pendant necklace. Their seed-selected appearance is also represented in the resident's dossier portrait. Existing appearance decisions are preserved because the new random rolls are appended after the old rolls.

Two placeable street props join the city's furniture: a red fire hydrant and a parking meter. Both have custom block models and horizontal facing states, collision shapes, item models, survival recipes, loot tables, English/Russian names and short contextual right-click messages. They are registered in the mod's city block/item registry and creative tab.

The contract-board packet keeps its existing field layout and protocol remains **8**; only its accepted outfit ID range expands to 0–63. No new required mod dependencies or saved-data fields were added.

**Verified:** [GitHub Actions run #492](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52116021655), source commit 7ed4092db19976600e93d832d2dfaa51c1cef55f — **success**. Passed 416 matching RU/EN localisation keys, 27 PNG integrity checks, career/appearance and city-prop regression checks, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact **17978901497** contains huhumn-0.51.0.jar, **321,316 bytes**, SHA-256 da68820404cb64b3f490039b95fc7b8a5d7b367b4ea15131f2bcdf8974f89a4b. JAR metadata confirms Minecraft 1.20.1 and Forge 47.3.10.

**Still requires manual client testing:** inspect each new outfit and accessory on live NPCs and dossier portraits from front/back/side views; check the parka hood and sleeve UVs; confirm the lanyard, watch and pendant do not clip; inspect hydrant and parking-meter models from all directions and verify collision/placement in-game. CI compiles and starts a dedicated server but does not render the Minecraft client. The first two player-wearable streetwear pieces are now present in development version 0.52.0; their in-client fit and appearance still require manual testing.

### Previous release: 0.49.0

The 0.49.0 appearance update fixes the wearable Gambler Hat's texture layout and silhouette. The player model now uses one continuous brim instead of disconnected brim segments, a complete 128×64 armour texture atlas with matching felt/ribbon on every side, and a separate raised brass clasp. NPC Gambler Hats also use non-overlapping crown, band and brim UV islands.

Resident faces are more varied without changing the saved appearance rolls: nine iris colours and six seed-selected eye shapes, plus clearer brows/lids, expression details, freckles, moles and rare nose studs. The dossier portrait uses the same seed-derived eye colour/shape as the corresponding resident. Clear-lens glasses and sunglasses now have separate 3D frames/bridges/temples, and rare residents can wear small metal earrings with varied metal colours.

The appearance changes are deterministic from the existing identity seed. No new packet fields or required dependencies were added; network protocol remains **8**. The update also expands regression checks for the 88-part headwear geometry, eye/portrait variants, accessory seed rolls and the wearable hat's UV dimensions.

**Verified:** [GitHub Actions run #485](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52101386826), source commit 8a590f5f4297ffa1afba8136ae91a41eae15a35d — **success**. Passed 408 matching RU/EN localisation keys, 27 CRC-correct PNG assets and hat UV dimension checks, career/appearance regression, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact 17972623247: huhumn-0.49.0.jar, **312,385 bytes**, SHA-256 b460b478400ca65aa12068b2b0fdbb364264696b50843cc2d8f0ac2e6051ec23. JAR metadata confirms Minecraft 1.20.1 and Forge 47.3.10.

**Still requires manual client testing:** inspect the wearable hat from front/back/left/right on a player, check its fit while walking and turning, and inspect civilian hats/glasses/earrings on classic and slim NPCs. Confirm that the eyes remain distinct at normal game distance and that the portrait matches live faces. CI confirms compilation and dedicated-server startup, not client-side rendering.

### Previous release: 0.48.0

The 0.48.0 dossier update added deterministic 64×64 target portraits from each NPC's saved appearance seed. Wide dossiers show a 48×48 portrait and compact dossiers a 32×32 portrait. The portrait uses matching skin tone, facial details, hairstyle, clothing and headwear without creating a fake preview entity. The appearance seed was added to the contract-board packet, so protocol 8 requires the client and server to run the same release.

**Verified:** [GitHub Actions run #478](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52089001077), source commit 10ff6492a5e2901a1eda9137068309715e0322d4 — success. Artifact 17966969382: huhumn-0.48.0.jar, 309,682 bytes, SHA-256 a3bcefebcf7a3beeca51e80b32cd55f745a849d0a5f47e686ca8f28e7d420927. Manual portrait and multiplayer checks remain necessary.

### Previous release: 0.47.0

The 0.47.0 presentation update fixes clipped text throughout the target dossier and career armory. Compact dossier details now wrap into multiple lines and the scroll range is calculated from the actual translated content, including headwear, occupation, daily routine, behaviour and stakeout information. The larger dossier also measures its behaviour panel from wrapped text. Armory cards are taller, keep item names and descriptions readable, and place the buy button/status without covering the text.

Resident clothing now has a restrained seed-derived fabric weave. The four newest outfits have richer front, rear and sleeve details: hoodie drawcords and pouch, cardigan buttons and pockets, courier webbing/ID/cargo pockets, and the summer shirt's collar and leaf print. The new felt hats receive seed-selected felt colours, ribbons and bands. The wearable Gambler Hat's 64×32 armour texture was redrawn with a proper felt surface, ribbon, buckle, brim seams and feather details instead of the earlier stripe-heavy finish.

**Verified:** [GitHub Actions run #472](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52087011067), source commit `2f8512919f0cf655ae7adc71610c4dcc77c1719d` — **success**. Passed RU/EN localization, PNG integrity, career/appearance/UI regression checks, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact `17966388646`: `huhumn-0.47.0.jar`, 301,452 bytes, SHA-256 `a362149395e18fce66a58e2b63bc2cdbc5dc1812f62fcdc171c0e8f34fc3cddc`. Manual client checks remain necessary for very narrow screens, long localized descriptions, scroll interaction and rendered texture/UV appearance on classic/slim NPCs and the player.

The 0.44.0 contract-preparation update adds an optional stakeout objective: buy a vanilla spyglass from the career armory (65 credits, Runner rank / 60 XP), crouch, aim at the accepted target from 12–48 blocks and observe them during their ordinary daily activity while their suspicion remains low. The cumulative 5-second progress is saved with the player and displayed on the active contract board. Completing the contract after a successful stakeout grants +35 credits and +10 XP. The target dossier explains the objective; the career board packet was extended and the network protocol is now 6. The armory scroll wheel also works in either column layout whenever its cards exceed the visible area.

**Verified:** [GitHub Actions run #438](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52078207872) passed localization, PNG integrity, career regression checks, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact `17963692261`: `huhumn-0.44.0.jar`, 285,529 bytes, SHA-256 `87992b216c3bdc61ac3ee9c4d0aba7df3fb107e701ebd8d00abe9c338fce9269`. In-game spyglass timing, progression display and payout still need manual client testing.

The 0.43.0 gameplay update adds a damage-driven civilian surrender state with a synced hands-up pose, a personality/health/fear-based decision, saved look direction and persistent timer. It introduces a first-aid kit (7 health, treatment of Slowness/Weakness, brief Regeneration) and an adrenaline injector (Speed II, Jump Boost I and Haste I for 9 seconds, followed by Weakness I). Both appear in the main creative tab and the armory; the kit unlocks at 150 XP for 45 credits, the injector at 600 XP for 90 credits. Compact armory layouts now scroll instead of hiding later items. Career ranks also grant real contract-payout bonuses from +5% to +20%; sneaking unlocks cumulative reductions to indirect suspicion.

**Verified:** [GitHub Actions run #435](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52074666019) passed all checks, Java 17 Gradle build, dedicated Forge server startup and JAR upload. Artifact `17962271366`: `huhumn-0.43.0.jar`, 282,972 bytes, SHA-256 `92fa92dc1951ef6c75ec92a52cd64d271f97f92524e68a47850ad6cab6bf41d5`. Client-side pose and GUI appearance still need manual in-game inspection.

The 0.42.0 city-life polish adds a dedicated low-profile 3D city cap with a shaped crown, three-piece visor, dark underside and small front badge instead of the default cubic armor helmet. Cigarettes are now bought directly from the main armory alongside clothing and equipment; the duplicate creative cigarette tab and the separate supplies offer were removed. Smoking grants Speed I for 8 seconds, then Weakness I for 4 seconds. The cigarette's in-hand rotations were reversed so the lit/ash end points away from the mouth. The supplies counter is now only coffee and newspapers.

The appearance renderer also caches each NPC's immutable seed-derived appearance and reuses static hairstyle-part/palette arrays, avoiding repeated random generation and temporary array allocations per frame without reducing model detail, crowd size or render distance.

The 0.41.0 hairstyle update expands the catalogue from 12 to 18 seed-selected 3D looks: high ponytail, tied bun, voluminous curls, twin braids, long bob and textured crop. New geometry is reset before every render; headwear and hood rules prevent high-volume styles from clipping through accessories. A dedicated 64×64 hair-only material atlas keeps enlarged hair boxes away from face and clothing UVs, with seed-specific highlights and subtle diagonal strands. Existing appearance rolls are retained by appending the new hairstyle roll after the previous identity choices.

The 0.40.0 rendering fix gives all 3D headwear a dedicated 128×128 texture atlas and model layer, while keeping hair on the vanilla 64×64 skin. Wide hat crowns and side/back faces no longer sample beyond the skin edge or pull in face/clothing pixels. UV-bound regression checks cover all 61 headwear parts.

The headwear system now supports 24 wearable styles: the original rare hats/accessories, ten new civilian types (beret, fedora, newsboy cap, ushanka, cowboy hat, trucker cap, bicycle helmet, dockworker beanie, sports visor and chef toque) and a separate OVD police peaked cap. The new models use individual 3D crowns, brims, bands, ear flaps, mesh panels, helmet vents and badge details, with matching pixel-art detail in the dedicated 128×128 headwear atlas. The OVD cap has its own dark-blue crown, service band, visor and raised cockade.

The ten civilian styles are a separate rare outcome only among residents who were previously bare-headed. Existing 1–13 headwear outcomes, faces, hair, outfits and bag rolls remain stable.

The civilian wardrobe now contains **56 deterministic outfit styles**. About 20% of residents receive one of eight new, detailed looks: a wool overcoat, fleece zip jacket, quarter-zip knit, city-graphic sweatshirt, reflective commuter shell, carpenter overshirt, quilted bomber or smart blazer. Each style has its own restrained colour palette, front detailing and matching back/side/sleeve/trouser finishing on the vanilla 64×64 player-skin UV layout. Dossier clothing names and work-role labels match the generated outfit.

The previous 48 outfit styles remain available. The new style roll is appended after the old identity, headwear and bag rolls, so faces, hair, existing clothes and backpack/messenger-bag probabilities stay stable. The 3D backpack and messenger bag remain separate rare accessories, use eight subdued colour tints and are excluded from police.

All civilian skins and hat textures are original procedural pixel art; online references were used only to check the Minecraft 64×64 UV layout, not to copy other creators' skins.

The 0.35.1 hotfix resets every optional 3D hat/accessory part before rendering the resident's selected headwear, preventing multiple hats and headphone pieces from appearing on the same NPC. CI now guards this visibility reset.


> **Для продолжения разработки в другом чате:** сначала прочитай [AI_CONTINUATION.md](AI_CONTINUATION.md). В нём закреплены текущее состояние, правила работы только в `main`, архитектурные границы и следующие этапы.

A Forge mod for Minecraft 1.20.1 focused on living, varied human NPCs.

## Target environment
- Minecraft 1.20.1
- Minecraft Forge 47.3.10 through 47.x
- Java 17

## Design goals
- One universal NPC spawn egg; each spawned NPC receives a persistent, independently generated identity and appearance.
- Player-like Minecraft models with configurable height and body proportions.
- Male and female NPC appearance presets with broad variation in face, hair, skin texture and clothing.
- Personality-driven movement and first-pass reactions to danger.
- Persistent, player-specific social memory and contextual conversations.
- Six deterministic daily activity patterns derived from each civilian's existing identity, plus foundations for relationships, dialogue and crime response.

## Current implementation

- Persistent NPC suspicion stages (unaware, watchful, suspicious, alarmed, identified) with decay, first-hand recognition and server-side contract grading. Suspicion memory is saved with each NPC; visible gunfire/violent incidents can identify the player, while rumours and shots heard through walls only raise suspicion.
- Verified release 0.42.0: [GitHub Actions run #431](https://github.com/makarkondrayenkosalym-a11y/Huhumn/actions/runs/52071457847) — all validators, Java 17 Gradle build, dedicated-server startup and JAR upload passed. Artifact 17960567980; `huhumn-0.42.0.jar`, 270,188 bytes; SHA-256 `6fb1d97efa1e611fe8049c10910c2d561eb5b35c0f80af18c5d183324110786d`. Manual client-side render inspection remains outstanding.

- In 0.36.0, a post-headwear seed roll gave about 9% of civilians a 3D backpack. In 0.37.0, a second outcome adds a messenger bag to a separate 6% group while keeping the original backpack group unchanged. Both use the same deterministic wardrobe seed stream; police are excluded, no NBT or packet fields were added, and all optional geometry is reset hidden before rendering.
- Forge entity registration, attributes and a single universal spawn egg. Spawned civilians are persistent world inhabitants and do not naturally despawn.
- Server-generated identity seed, gender, height and one of six personality archetypes.
- Six deterministic daily schedules (early bird, day worker, late starter, night owl, wanderer and homebody) derived from existing appearance/personality data. They control the existing casual-walk and social-approach activity windows and need no save migration.
- In 0.27.0, persistent civilians also travel to nearby vanilla points of interest according to their daily schedule: beds (`HOME`), job-site blocks (`ACQUIRABLE_JOB_SITE`) and village bells (`MEETING`). Searches stay within 48 blocks, use loaded POI data without forcing chunks or reserving villager tickets, and avoid immediately repeating the last visit. Police and temporary ambient passers-by are excluded; random stroll remains the fallback when no relevant point exists.
- In 0.29.0, a deterministic minority of civilians (14%; never police) occasionally pauses to smoke. They visibly hold a cigarette, use a small hand-to-face pose and exhale smoke particles; danger, combat, follow and route goals take priority. The cigarette is a temporary prop: saving during the animation preserves the NPC's original held item.
- Players can buy an eight-cigarette pack for 22 career credits from the Armory's new **Supplies** screen.
- In 0.29.1, cigarette smoke for the player is sent from one authoritative server source, avoiding a second local particle copy. NPC smoking now outranks casual stroll; random strolling explicitly yields while the resident is smoking, and the career validator guards this AI priority order. Right-clicking a cigarette runs a four-second cosmetic smoking action, creates smoke particles and consumes one item; it grants no combat or health bonus.
- In 0.30.0, civilian wardrobe variety expands to **32 deterministic clothing styles** while keeping the original face, hair, body and skin seed sequence stable. New denim/bomber/varsity jackets, flannel and plaid shirts, raincoats, puffers, workwear, reflective vests, sweatshirts, trench coats, windbreakers and layered hoodies use the vanilla 64×64 player-skin UV layout. Residents can also receive seed-based caps, beanies, bucket hats, headphones and headbands; dossier labels match the rendered outfit.
- The Armory's Supplies counter now sells takeaway coffee for 12 credits and a reusable city newspaper for 5 credits, alongside cigarettes. Coffee applies Speed I for 25 seconds and leaves an empty paper cup; the newspaper displays one of eight localized fictional city bulletins for the current Minecraft day. Each item has its own vanilla-style pixel icon and generated model; purchases remain server-authoritative and reuse the existing packet (protocol 5 unchanged).

- Successful street robberies now award one server-side random reward: 40% chance of 6–18 career credits, 25% chance of 1–3 emeralds, 30% chance of common items (including cigarettes), or 5% chance of a gold ingot. Existing cooldown, fear/trust consequences, witnesses and police reactions are retained; inventory overflow drops item rewards rather than deleting them.
- Target dossiers disclose the target's routine and usual Minecraft-clock hours. The 0.26.0 source adds a compact, two-column, scrollable layout for smaller screens while preserving the original large-screen view. Completing the accepted contract during that active window grants a server-authoritative +40-credit timing bonus.
- Active contracts now resolve against the target's persistent UUID regardless of its current dimension. Older `ActiveDimension` NBT is cleaned up and no longer blocks a valid completion after a dimension transfer.
- Deterministic generated first and last names.
- Procedural 64x64 player skins with vanilla outer-layer UVs for hair, jackets, sleeves and trouser details, plus a bounded 512-entry client-side dynamic texture cache.
- Vanilla `PlayerModel` geometry with standard head, hat, jacket, sleeve and trouser layers; NPCs use the same overall player silhouette rather than a separate custom humanoid mesh. A deterministic mix of classic Steve and slim Alex arm geometry gives civilians two authentic player silhouettes.
- Five subtle identity-based body-width presets (slim, average, full, athletic and muscular) now affect both the rendered model and entity dimensions without exaggerated proportions.
- Ten deterministic facial-detail variants add varied expressions and details such as glasses and freckles.
- Forty-eight deterministic clothing styles add shirts, layered jackets, knitwear, outerwear, workwear and delivery uniforms, with optional seed-based headwear/accessories. Patterns use vanilla skin overlay UVs rather than a separate custom NPC mesh.
- Personality-specific movement speed and daily activity windows. Police movement attributes are reapplied consistently after NBT reload, preserving the officer's boosted speed.
- Civilians look toward nearby residents and maintain bounded, persistent acquaintance memories.
- Personality-specific daily activity windows control when civilians initiate casual strolls; danger reactions remain active outside those windows.
- Nearby civilians gradually build familiarity records with one another, saved per NPC and limited to eight acquaintances.
- Familiar civilians can stop for two-way conversations about the weather, city life, local news and plans; stronger bonds unlock warmer exchanges, while repeated disagreements create tension.
- Groups of two to four familiar civilians can take short shared strolls with loose spacing. Relationship rapport and conversation cooldowns persist across save/reload; temporary activities yield to danger and combat.
- Hostile-monster avoidance for selected personalities, and avoidance of armed or previously threatening players.
- Sprinting escape behaviour after damage, witnessed crime, or dangerous player/monster proximity; fleeing civilians run farther and use a visible forward-leaning sprint pose.
- Compact contextual hints appear in the upper-left corner when aiming at a civilian within six blocks; they show the actual bound keys and action descriptions without a panel or centre-screen HUD. A fourth hint explains the follow/dismiss action.
- Four configurable key mappings appear in Minecraft Controls; actions are sent to the server and validated for range and line of sight. NPC action packets are rate-limited server-side; contract accept/cancel packets share a short player-persistent cooldown.
- Provoke starts a short-lived melee retaliation; robbery can yield 1–3 emeralds if intimidation succeeds, otherwise the civilian becomes enraged. A successful victim runs away.
- Nearby civilians with a clear view of an assault, robbery or provocation witness the crime, identify the offender by player UUID and remember the specific incident across save/reload. When the same player returns, they use a contextual accusation for up to three in-game days; assault, robbery and provocation apply different trust/fear penalties. A witness can quietly tell one nearby acquaintance who already knows them; the crime victim is never treated as a rumour listener. At most three other civilians receive hearsay per incident, rumours do not chain onward, and listeners use separate "I heard..." dialogue with smaller relationship penalties. Repeated incidents can push fear high enough to make witnesses avoid the offender. Up to three may join the fight based on personality and familiarity with the victim; nervous or frightened witnesses usually flee, while Bold, Calm and Curious civilians may fight back. Up to two witnesses also shout a localized warning or panic line per incident; each witness remembers the incident cooldown across save/reload so repeated hits do not spam chat.
- Fatal damage is processed once: lethal hits skip the non-lethal assault path, leaving murder witness reactions, police dispatch and career completion to the death event without duplicate trust/fear penalties.
- Fatal incidents now have a readable witness layer: up to two nearby civilians shout a localized reaction (mourning a familiar resident, accusing the killer, panicking or reacting in shock). Witnesses who identify a player as the killer persistently remember the victim's name, lose trust and gain fear; later conversations can directly refer to that murder for up to three in-game days. Up to three existing acquaintances can also hear a bounded second-hand account; it adds suspicion and fear without revealing the killer's identity, and listeners never relay the rumour further.
- Acquaintances retain the deceased resident's name and a bounded grief value in NBT. When grief is strong enough, they can bring up that specific loss in later conversations; grief gradually fades over in-game days.
- A dedicated server-side combat goal provides a readable wind-up, line-of-sight/range recheck at contact, personality-specific attack pacing and a recovery window; direct assaults can trigger limited counterattacks.
- Optional TaCZ integration: successful gunfire alerts nearby civilians even when shots miss. Personalities react differently, with nervous/friendly NPCs sprinting away, calm residents withdrawing, bold residents stepping back to watch, and curious/lazy residents reacting more slowly. Huhumn does not require TaCZ and leaves projectile damage, wounds and corpse physics to the installed weapon and ragdoll mods.
- The humanoid civilian model adds directional, impact-weighted hit reactions: side impacts twist the torso and head, with stronger blows producing a larger flinch while preserving the normal walk/attack animation.
- Heavy hits can knock civilians down for roughly 1.7–3 seconds. Strong attacks, sprinting strikes and axe hits are more likely to cause a fall; the NPC uses a synchronized vanilla prone/swimming pose, temporarily cannot fight or move, then stands up and resumes behaviour. Knockdown time is saved so a world reload does not instantly cancel the fall.
- Non-lethal impacts now leave a temporary injury aftermath: civilians limp with an impact-side-biased gait and move 12–26% slower according to actual health lost after vanilla damage mitigation. The limp fades during the final 2.5 seconds of recovery; repeated hits refresh the bounded recovery window. Injury time and severity synchronize to clients and persist in entity NBT, while a transient movement modifier preserves personality/police base attributes and is safely reapplied after reload.
- Corner interaction hints adapt their action label position to the currently bound key name and do not cover the hotbar.
- Robbery attempts have a per-player, per-NPC 30-second cooldown that persists across save/reload, preventing emerald farming by key-spam.
- Trusted civilians can be asked to follow the player for up to two minutes; the same key dismisses them. Acceptance depends on prior conversations, personality-based trust and fear, and the request never overrides active danger or combat.
- Right-click conversations with personality-based dialogue, localized in English and Russian.
- Persistent per-player trust, fear and encounter memory, capped at 12 remembered player UUIDs per NPC. NPCs flee from players they have learned to fear.
- Relationship changes are throttled to one update per five seconds per player to prevent rapid trust farming.
- Runtime caches for police dispatch, contract-board refresh and gunfire shooter scans now have explicit LRU caps and are cleared at server shutdown. The procedural skin texture cache remains capped at 512 entries and releases evicted GPU textures.
- The contract board retains its last server-confirmed snapshot while refresh requests are cooling down, clears that snapshot on client logout, and preserves the active-contract cancel control when reopening from cached data.
- Knockdown and panic goals explicitly yield to each other: PanicGoal cannot continue while KnockdownGoal owns movement.
- Optional police response: operators can enable or disable automatic dispatch with `/huhumn police on|off`. When enabled, a witnessed assault, robbery, threat or murder can call up to two uniformed officers; a per-suspect cooldown and a six-officer local cap prevent endless reinforcements. Officers pursue the identified player for up to 60 seconds. A suspect can surrender by putting both held items away, crouching and staying close to an officer for two seconds; a successful arrest briefly restrains the player but never deletes inventory or teleports them. Police officers retain their boosted attributes after save/reload. Operators can manually dispatch 1–6 officers with `/huhumn police dispatch [count]`, inspect status, or remove officers within 128 blocks with `/huhumn police clear`.
- Optional urban ambient population: disabled by default, so no civilians appear automatically in a fresh world. If enabled in `huhumn-common.toml`, passers-by can appear only in well-lit areas with substantial nearby construction; a small cabin should not qualify as a town.
- Hand-placed spawn-egg NPCs are the intended way to populate a world and remain persistent. Ambient passers-by are a separate temporary layer that server owners can explicitly enable for established city builds.
- **0.34.0 visual and city-life polish:** dedicated `Huhumn` creative tab (street-cap icon) contains every mod item/block and the NPC egg; a separate `Cigarettes` tab contains the cigarette. Tactical trouser/boot PNGs were replaced, tactical armor palettes refined, and the new PNG validator checks chunk CRCs and zlib image data for every asset. Civilian clothing/hair palettes are more natural, face shading is improved, and the existing 3D hair layer is now registered in the renderer.
- The cigarette now uses an actual cuboid item model while retaining the existing eat-style hand-to-mouth animation and server-side smoke. Coffee leaves a **placeable** 3D empty paper cup; it remains recyclable in the city bin.
- Benches now seat one player via a temporary invisible server-side passenger anchor and automatically change end/middle models when matching benches are placed side by side. The trash-bin rim/tab no longer overlap. Gunfire response through optional TaCZ integration now scans farther, updates faster and makes all non-police personalities sprint away for a longer escape window.
- A Java 17 GitHub Actions build that produces a distributable mod JAR.

- **Contract career (0.25.4):** open the contract office with **P** (configurable in Controls). The board offers up to four persistent civilians with dossiers based on their actual generated appearance, now including each target's daily routine and usual activity hours. Accept, complete or abandon one job at a time; XP, credits and records persist across death/reload. Completing a contract in the target's usual active window earns +40 credits. Witness NPCs keep per-player suspicion and recognition in NBT: rumours and distant gunfire raise suspicion without automatically revealing identity, while directly witnessed crimes identify the player. Contract resolution also checks remembered witnesses up to 64 blocks away, so a witness who fled can still affect an Exposed rating; Clean remains tied to a nearby visible scene witness.

## Visceral compatibility

- Huhumn civilians are ordinary server-side living mobs rendered with Minecraft's standard player model and skin layout. Huhumn does not replace the death event or remove the entity early, allowing Visceral: Ragdoll & Gore to handle its normal mob death/ragdoll pipeline.
- Huhumn does not require Visceral as a dependency. For Minecraft 1.20.1, use Forge 47.3.10 through 47.x for both mods. The integration is designed around Visceral's automatic modded-mob handling; actual ragdoll and dismemberment behaviour still needs an in-game check with both mods installed.

## Development and testing

The automated workflow validates compilation and packaging. It does not replace client testing. Before calling a feature fully verified, test it in Minecraft 1.20.1 / Forge 47.3.10 through 47.x, including save/reload and dedicated-server scenarios. Test heavy-hit knockdowns, recovery, simultaneous melee, and confirm Visceral still handles actual deaths normally.

## Asset and licensing policy

Only use skin textures whose source and usage terms can be checked. Keep attribution and license/source notes with imported assets. Do not scrape arbitrary skin sites or assume that a publicly viewable skin is automatically licensed for redistribution.
