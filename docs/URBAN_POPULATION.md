# Urban ambient population

Huhumn now has a lightweight population layer for city builds and other visibly constructed places.

## How it works

The system is disabled by default. No NPCs are automatically created in a new world unless the server owner explicitly enables `urban_population.enabled` in `config/huhumn-common.toml`. When enabled, the server periodically checks a few candidate positions around each active player in the Overworld. A candidate is accepted only when it is on sturdy, dry ground, has two clear blocks of headroom, enough light, and open sky. The surrounding 11×11 street-sized area must contain at least 48 solid constructed blocks by default. This is intentionally stricter than the previous threshold: a small cabin or isolated outpost should not be enough to create a crowd.

The construction check is deliberately generic: it works with vanilla and modded building materials and does not depend on a particular city-generation mod, structure name, bed, villager POI or profession. This is a built-area heuristic, not a city detector with knowledge of a specific city mod.

## Population rules

- The default local cap is 10 Huhumn NPCs within the configured radius of a player. Hand-placed spawn-egg NPCs count toward this cap, preventing an already populated location from becoming overcrowded.
- At most three candidate positions are checked during one population interval for each player.
- Candidates must be at least 12 blocks from the player and 8 blocks from another Huhumn NPC.
- The manager never force-loads chunks and avoids spawning near hostile monsters.
- The default population interval is 100 game ticks (5 seconds). Only one passer-by is added per successful check.
- Ambient passers-by are marked in entity NBT. They are removed once no player remains within the configured cleanup distance.
- NPCs created with the spawn egg are not marked as ambient and keep their original persistent behaviour.

These are passers-by, not assigned residents. They do not need beds, claim houses or receive a home. For a controlled roleplay world, leave this system disabled and place the people yourself with the spawn egg. A later update can add preferred hangouts, work routes and group outings without forcing a one-NPC-per-bed simulation.

## Configuration

After the first launch, edit `config/huhumn-common.toml`:

| Setting | Default | Meaning |
|---|---:|---|
| `enabled` | `false` | Toggle ambient population (off by default) |
| `spawn_radius` | `40` | Maximum spawn distance from a player |
| `max_npcs_near_player` | `10` | Local cap, including spawn-egg NPCs |
| `spawn_interval_ticks` | `100` | Check interval per player |
| `attempts_per_check` | `3` | Candidate positions checked per interval |
| `minimum_built_blocks` | `48` | Construction density required for an urban area |
| `despawn_distance` | `80` | Distance beyond which ambient passers-by are cleaned up when no player is nearby |

Set `enabled = true` only when you want temporary crowds in a player-built city. Keep it `false` for manually populated worlds. Existing spawn-egg NPCs are unaffected either way.

## Verification still required in Minecraft

The build checks compilation and packaging. In-game testing is still needed for different city palettes, modded blocks, multiplayer population balance, server tick cost, and save/reload behaviour after ambient NPC cleanup.
