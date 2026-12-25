# Huhumn social life (0.11.0)

Huhumn civilians are ordinary human passers-by and residents, not villagers. This system does not assign beds, homes, jobs, village POIs or professions.

## How social behaviour works

- NPCs retain up to eight acquaintance records. Familiarity is gained only when two civilians can see one another nearby.
- A pair is owned by the lower UUID for conversation scheduling, preventing both NPCs from trying to start the same exchange.
- After becoming familiar, a pair may approach, face one another and exchange two localized lines. Nearby players hear the conversation; distant players do not receive chat spam.
- Topics include weather, city activity, local news, plans, friendship and disagreement. Warm exchanges improve rapport; arguments reduce it.
- Rapport and the last conversation time are stored in the existing social-memory NBT. Existing worlds default to neutral rapport and can be loaded without migration.
- A friendly conversation may start a short stroll. Up to two additional familiar civilians may join, for a group maximum of four. Each person receives a slightly offset waypoint so they do not all path to the exact same block.
- Group walks and conversations are temporary. They do not replace the ordinary wandering goal and stop when an NPC is hurt, threatened, knocked down, drawn into combat, or ordered to follow a player.
- Activities are initiated inside each personality's existing daytime activity window. Panic, monster avoidance, player avoidance, combat, knockdown and follow behaviour retain higher priority.

## Manual test matrix

1. Spawn at least four civilians in a safe built-up area and let them observe one another for several minutes.
2. Check that one pair approaches and faces each other, with two different chat lines visible to a nearby player.
3. Move more than 24 blocks away and verify distant conversations no longer appear in chat.
4. Allow several encounters; confirm some pairs become warmer and occasional disagreements appear without forcing melee combat.
5. Check whether a friendly pair can start a loose group stroll and whether a third/fourth familiar NPC can join without stacking.
6. Hit one participant during a conversation or stroll; ensure danger/combat takes priority and the social activity stops.
7. Save and reload: rapport and encounter history should persist, while an in-progress conversation or walk may safely restart later.
8. Repeat on a dedicated server and check that all lines are localized on the receiving client.

Automated CI validates Java compilation, resource packaging and language-file parity. It does not prove client animation, pathfinding quality, crowd feel or multiplayer behaviour; those require the in-game tests above.
