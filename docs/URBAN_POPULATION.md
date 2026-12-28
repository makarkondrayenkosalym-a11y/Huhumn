# City Population Hubs

Huhumn's ambient city population is controlled by a craftable **City Population Hub** block. The system no longer scans around every player or spawns from arbitrary player-centred random points.

## Setting up a district

Craft the hub with four iron ingots, two redstone dust and one glass block. Place it in the middle of a built-up district, preferably near streets and sidewalks. It starts active and can be turned off/on with a right-click. The green status lamp means the hub is active; a red lamp means it is paused.

Nothing creates ambient civilians until a hub is placed. The common config option `urban_population.anchor_blocks_enabled` defaults to `true`; set it to `false` to disable all hubs. Administrators can also use `/huhumn natural on`, `/huhumn natural off` and `/huhumn natural status`. The status command reports the active state, hub radius, local NPC cap, hub interval and both global cooldown values. Command overrides last only for the current server session.

The old `urban_population.enabled` setting is retained in the config spec only so older config files remain readable. It no longer enables a free-roaming player-centred spawn system.

## How arrivals are scheduled

Each hub uses Minecraft's saved scheduled-block-tick queue. On placement it waits 200–439 ticks (10–22 seconds), staggered by its position, before the first check. Later checks default to 240 ticks (12 seconds) plus a small position-based stagger. A hub has no always-running block-entity ticker and does no search while waiting for its next scheduled check.

A check first confirms that the hub is active and that a real player is within the district's activation range. A second global limiter now bounds expensive district checks. The default `global_scan_cooldown_ticks=2` means only one hub may begin a full local population scan every two game ticks (10 per second). This gate applies before querying nearby NPCs and before sampling streets. Hubs that encounter a busy scan slot retry after a randomized 20–39 ticks (`20 + RandomSource.nextInt(20)`). Random jitter breaks the old fixed per-position retry phase and reduces the chance that neighbouring hubs keep colliding on the same scan ticks. This is a scheduling improvement, not a measured guarantee against starvation under heavy load. The separate `global_spawn_cooldown_ticks=80` still limits successful arrivals to one every four seconds. After obtaining the scan token, the manager applies the local population limit and tries at most five candidate street positions.

## Where NPCs may appear

The default hub radius is 40 blocks. Candidates are picked around the hub rather than directly around the player. A valid location must:

- Be in already-loaded chunks; Huhumn never force-loads or generates terrain for population checks.
- Have a sturdy dry floor, two clear blocks of headroom, daylight brightness of at least 8 and open sky.
- Have at least 48 nearby constructed blocks in an 11×11 street-sized area. Natural terrain, logs, leaves, dirt, sand and stone do not count.
- Be at least 22 blocks from every nearby player, and within 72 blocks of at least one player.
- Be at least 8 blocks from another Huhumn NPC and outside the 10-block hostile-mob clearance.

Visibility matters: if a candidate is in the player's forward view, Huhumn ray-tests the line to the NPC's head. An unobstructed line of sight rejects that position. It may use a candidate behind the player or behind a building, so people arrive naturally rather than popping up directly in front of the camera.

## Population and cleanup

Each hub allows up to 12 living Huhumn NPCs in its district by default. This includes manually placed NPCs, so hub-generated passers-by do not overcrowd a hand-populated neighbourhood. Overlapping hubs see the same existing NPCs and therefore share the practical local cap.

Hub-created civilians are marked as temporary ambient population. They remain while a player is within the configured cleanup distance (80 blocks by default) and are removed after the area is no longer near players. Spawn-egg civilians are not marked ambient and keep their persistent behaviour.

## Configuration

After the first launch, edit `config/huhumn-common.toml`:

| Setting | Default | Meaning |
|---|---:|---|
| `anchor_blocks_enabled` | `true` | Allow active City Population Hubs to create passers-by |
| `spawn_radius` | `40` | Maximum candidate distance from the hub |
| `max_npcs_per_anchor` | `12` | Living NPC cap within one hub's district |
| `spawn_interval_ticks` | `240` | Per-hub interval between checks |
| `attempts_per_check` | `5` | Candidate positions checked per interval |
| `minimum_built_blocks` | `48` | Required nearby constructed blocks |
| `despawn_distance` | `80` | Player distance used to clean up temporary passers-by |
| `global_spawn_cooldown_ticks` | `80` | Shared minimum delay between successful arrivals |
| `global_scan_cooldown_ticks` | `2` | Shared minimum delay between expensive district scans (10 per second by default) |

Keep the hub blocks spaced through districts rather than placing dozens next to each other. A single hub is enough to create a small steady trickle of passers-by; hubs in separate neighbourhoods can each build up their own local crowd, while the shared cooldown limits the overall rate.

## Verification notes

Static regression checks enforce anchor-only spawning, saved scheduled ticks, chunk-loaded checks, the view/line-of-sight filter, per-district limits, the successful-spawn cooldown, the expensive-scan limiter, recipes, loot, custom 16×16 textures and translations. CI also compiles the mod and starts a dedicated Forge server. The remaining in-game tests are visibility from first/third person, multi-hub balance, unloaded/reloaded chunk scheduling and live server tick cost.
