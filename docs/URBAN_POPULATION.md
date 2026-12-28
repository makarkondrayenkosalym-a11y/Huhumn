# City Population Hubs

Huhumn's ambient city population is controlled by a craftable **City Population Hub** block. The system does not scan around every player or spawn at arbitrary player-centred random points.

## Setting up a district

Craft the hub with four iron ingots, two redstone dust and one glass block. Place it in the middle of a built-up district, preferably near streets and sidewalks. It starts active and can be turned off/on with a right-click. The green status lamp means the hub is active; a red lamp means it is paused.

Nothing creates ambient civilians until a hub is placed. The common config option `urban_population.anchor_blocks_enabled` defaults to `true`; set it to `false` to disable all hubs. Administrators can also use `/huhumn natural on`, `/huhumn natural off` and `/huhumn natural status`. The status command reports effective hub radius, local NPC cap, hub interval, both global cooldowns and density multiplier. Command overrides last only for the current server session.

The old `urban_population.enabled` setting is retained in the config spec only so older config files remain readable. It no longer enables a free-roaming player-centred spawn system.

## How arrivals are scheduled

Each hub uses Minecraft's saved scheduled-block-tick queue. With the default density multiplier of **2**, a newly placed hub waits **100–219 ticks** (5–11 seconds), staggered by its position, before the first check. Later checks default to **120 ticks** (6 seconds) plus a small position-based stagger. Re-enabled hubs schedule their next check after a short **20–59 tick** delay. A hub has no always-running block-entity ticker and does no search while waiting for its next scheduled check.

A check first confirms that the hub is active and that a real player is within the district's activation range. A shared scan limiter bounds expensive district checks. The default `global_scan_cooldown_ticks=2` means only one hub may begin a full local population scan every two game ticks (10 per second). This gate applies before querying nearby NPCs and before sampling streets. Hubs that encounter a busy scan slot retry after a randomized 20–39 ticks. The shared successful-spawn cooldown is effectively **40 ticks** (2 seconds) at density 2. Each scheduled hub check still creates at most one resident; candidate sampling has increased from five to eight street positions at the default density. The global scan limiter is deliberately unchanged so more residents do not turn into unbounded work per tick.

## Where NPCs may appear

The effective default hub radius is **48 blocks** (base config value 40 plus the density adjustment). Candidates are distributed around the hub, not beside the player. A valid location must:

- Be in already-loaded chunks; Huhumn never force-loads or generates terrain for population checks.
- Have a sturdy dry floor, two clear blocks of headroom, daylight brightness of at least 8 and open sky.
- Have at least 48 nearby constructed blocks in an 11×11 street-sized area. Natural terrain, logs, leaves, dirt, sand and stone do not count.
- Be at least 22 blocks from every nearby player, and within 72 blocks of at least one player.
- Be at least 8 blocks from another Huhumn NPC and outside the 10-block hostile-mob clearance.

Visibility matters: if a candidate is in the player's forward view, Huhumn ray-tests the line to the NPC's head. An unobstructed line of sight rejects that position. It may use a candidate behind the player or behind a building, so people arrive naturally rather than popping up directly in front of the camera.

## Population and cleanup

At the default density multiplier of **2**, each hub allows up to **24 living Huhumn NPCs** in its district (base config value 12 multiplied by two). This includes manually placed NPCs, so hub-generated passers-by do not overcrowd a hand-populated neighbourhood. Overlapping hubs see the same existing NPCs and therefore share the practical local cap.

Hub-created civilians are marked as temporary ambient population. They remain while a player is within the configured cleanup distance (80 blocks by default) and are removed after the area is no longer near players. Spawn-egg civilians are not marked ambient and keep their persistent behaviour.

## Configuration

After the first launch, edit `config/huhumn-common.toml`:

| Setting | Default | Meaning |
|---|---:|---|
| `anchor_blocks_enabled` | `true` | Allow active City Population Hubs to create passers-by |
| `spawn_density` | `2` | Density multiplier: 1=normal, 2=busy city, 3=dense city |
| `spawn_radius` | `40` base | Base hub radius; +8 blocks per multiplier step, maximum 96 |
| `max_npcs_per_anchor` | `12` base | Base living NPC cap; multiplied by density, maximum effective cap 48 |
| `spawn_interval_ticks` | `240` base | Base per-hub interval; divided by density, minimum effective interval 40 |
| `attempts_per_check` | `5` base | Base candidate count; +3 per multiplier step, maximum 16 |
| `minimum_built_blocks` | `48` | Required nearby constructed blocks |
| `despawn_distance` | `80` | Player distance used to clean up temporary passers-by |
| `global_spawn_cooldown_ticks` | `80` base | Base shared delay between arrivals; divided by density, minimum effective delay 10 |
| `global_scan_cooldown_ticks` | `2` | Shared minimum delay between expensive district scans (10 per second by default) |

The old base values remain in use so existing server owners keep their tuning; the new `spawn_density` key is added to existing config files automatically and scales those saved values too. Set density to **1** to keep the former population behavior, **2** for the more active default city, or **3** for the densest supported population. More than one hub is still best used across separate neighbourhoods rather than stacked together.

## Verification notes

Static regression checks enforce anchor-only spawning, saved scheduled ticks, density-scaled limits and intervals, chunk-loaded checks, the view/line-of-sight filter, per-district and global limits, the successful-spawn cooldown, the expensive-scan limiter, recipes, loot, custom 16×16 textures and translations. CI also compiles the mod and starts a dedicated Forge server. The remaining in-game tests are visibility from first/third person, multi-hub balance, unloaded/reloaded chunk scheduling and live server tick cost.
