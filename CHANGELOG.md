# Changelog

## 0.2.0 — Civilian memory and dialogue

- Added six personality-specific conversation styles.
- Added first-meeting, repeat-meeting, armed-player, trusted-player, fearful and distrustful replies.
- Added English and Russian localization for 27 dialogue keys.
- Added per-NPC, per-player trust and fear memory keyed by player UUID.
- Persisted social memory in entity NBT and capped it at 12 remembered players per NPC.
- Limited relationship changes to one update per player every 100 game ticks.
- NPCs now avoid players they have learned to fear; selected personalities also avoid visibly armed players.
- Improved automated build documentation and regression checklists.

The automated build confirms compilation and packaging. Client rendering, pathfinding, save/reload behaviour and multiplayer interactions still require in-game verification.
