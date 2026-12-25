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
