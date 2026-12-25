# Huhumn

A Forge mod for Minecraft 1.20.1 focused on living, varied human NPCs.

## Target environment
- Minecraft 1.20.1
- Minecraft Forge 47.2.0
- Java 17

## Design goals
- One universal NPC spawn egg; each spawned NPC receives a persistent, independently generated identity and appearance.
- Player-like Minecraft models with configurable height and body proportions.
- Male and female NPC appearance presets with broad variation in face, hair, skin texture, and clothing.
- Curated, locally cached skin assets with a safe fallback; runtime appearance must not depend on a live skin website.
- Expandable systems for personality, civilian routines, dialogue, and reactions to threats.

## Development approach
The project is being built in tested stages. The first milestone is a clean Forge project scaffold and a stable NPC entity foundation. Later milestones add appearance generation, rendering, animation, and civilian AI.

## Asset and licensing policy
Only use skin textures whose source and usage terms can be checked. Keep attribution and license/source notes with imported assets. Do not scrape arbitrary skin sites or assume that a publicly viewable skin is automatically licensed for redistribution.


## Current implementation status

Initial project scaffold is in place:
- Forge 1.20.1 / Forge 47.2.0 / Java 17 Gradle configuration.
- Registered human NPC entity and one universal spawn egg.
- Per-entity persistent random identity seed, gender flag, and height scale.
- Basic wandering, player-looking, and idle-looking goals.
- Initial humanoid renderer using a vanilla fallback texture.
- GitHub Actions build workflow.

The first milestone is not considered complete until the automated build succeeds and the NPC can be spawned and visually verified in a client.
