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
