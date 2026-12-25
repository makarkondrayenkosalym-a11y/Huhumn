# Huhumn

A Forge mod for Minecraft 1.20.1 focused on living, varied human NPCs.

## Target environment
- Minecraft 1.20.1
- Minecraft Forge 47.2.0
- Java 17

## Design goals
- One universal NPC spawn egg; each spawned NPC receives a persistent, independently generated identity and appearance.
- Player-like Minecraft models with configurable height and body proportions.
- Male and female NPC appearance presets with broad variation in face, hair, skin texture and clothing.
- Personality-driven movement and first-pass reactions to danger.
- Persistent, player-specific social memory and contextual conversations.
- Expandable foundations for civilian routines, relationships, dialogue and crime response.

## Current implementation

- Forge entity registration, attributes and a single universal spawn egg. Spawned civilians are persistent world inhabitants and do not naturally despawn.
- Server-generated identity seed, gender, height and one of six personality archetypes.
- Deterministic generated first and last names.
- Procedural 64x64 player-layout skins with a bounded 512-entry client-side dynamic texture cache.
- A separate 3D hair layer with 12 deterministic procedural hairstyle silhouettes.
- Ten deterministic facial-detail variants add varied expressions and details such as glasses and freckles.
- Sixteen deterministic clothing motifs add recognizable shirts, jackets, hoodies, vests, coats, sweaters and service outfits.
- Personality-specific movement speed and daily activity windows.
- Civilians look toward nearby residents and maintain bounded, persistent acquaintance memories.
- Personality-specific daily activity windows control when civilians initiate casual strolls; danger reactions remain active outside those windows.
- Nearby civilians gradually build familiarity records with one another, saved per NPC and limited to eight acquaintances.
- Familiar civilians may occasionally approach one another during daytime hours, creating small groups without constant following. Acquaintance memories fade after seven in-game days without a new meeting.
- Hostile-monster avoidance for selected personalities, and avoidance of armed or previously threatening players.
- Sprinting escape behaviour after damage, witnessed crime, or dangerous player/monster proximity; fleeing civilians run farther and use a visible forward-leaning sprint pose.
- Compact contextual hints appear in the upper-left corner when aiming at a civilian within six blocks; they show the actual bound keys and action descriptions without a panel or centre-screen HUD. A fourth hint explains the follow/dismiss action.
- Four configurable key mappings appear in Minecraft Controls; actions are sent to the server and validated for range and line of sight.
- Provoke starts a short-lived melee retaliation; robbery can yield 1–3 emeralds if intimidation succeeds, otherwise the civilian becomes enraged. A successful victim runs away.
- Nearby civilians with a clear view of an assault or robbery witness the crime, lose trust and gain fear toward the player. Up to three may join the fight based on personality and familiarity with the victim; nervous or frightened witnesses usually flee, while Bold, Calm and Curious civilians may fight back.
- Civilians also react when another civilian dies nearby: nervous and friendly witnesses flee, other personalities briefly stop and look toward the scene, and Bold witnesses may confront the attacker. Existing acquaintances remember the loss through a bounded grief value saved in NBT and gradually reduced over time.
- A dedicated server-side combat goal provides a readable wind-up, line-of-sight/range recheck at contact, personality-specific attack pacing and a recovery window; direct assaults can trigger limited counterattacks.
- The humanoid civilian model adds directional, impact-weighted hit reactions: side impacts twist the torso and head, with stronger blows producing a larger flinch while preserving the normal walk/attack animation.
- Corner interaction hints adapt their action label position to the currently bound key name and do not cover the hotbar.
- Robbery attempts have a per-player, per-NPC 30-second cooldown that persists across save/reload, preventing emerald farming by key-spam.
- Trusted civilians can be asked to follow the player for up to two minutes; the same key dismisses them. Acceptance depends on prior conversations, personality-based trust and fear, and the request never overrides active danger or combat.
- Right-click conversations with personality-based dialogue, localized in English and Russian.
- Persistent per-player trust, fear and encounter memory, capped at 12 remembered player UUIDs per NPC. NPCs flee from players they have learned to fear.
- Relationship changes are throttled to one update per five seconds per player to prevent rapid trust farming.
- A Java 17 GitHub Actions build that produces a distributable mod JAR.

## Development and testing

The automated workflow validates compilation and packaging. It does not replace client testing. Before calling a feature fully verified, test it in Minecraft 1.20.1 / Forge 47.2.0, including save/reload and dedicated-server scenarios.

## Asset and licensing policy

Only use skin textures whose source and usage terms can be checked. Keep attribution and license/source notes with imported assets. Do not scrape arbitrary skin sites or assume that a publicly viewable skin is automatically licensed for redistribution.
