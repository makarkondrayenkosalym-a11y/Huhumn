# Resident Social Life — Conversations and Bench Rest

Huhumn 0.60.0 adds occasional bench-rest behaviour to **permanent civilian residents**. This is separate from the City Population Hub: it does not create residents, change hub spawn rates or alter the existing routine system.

## Short conversations between acquaintances

Huhumn 0.61.0 adds a visible pause to the existing acquaintance behaviour. It does not create another social-memory store or add a new recurring neighbourhood scan.

- Only permanent civilian residents participate. Ambient passers-by and police are excluded.
- The initiating resident must be in its normal daily activity window, idle and outside combat, following, smoking, bench-resting, panic or injury states. It chooses a nearby resident whose existing acquaintance record has familiarity of at least 25.
- Candidate selection is limited to the existing 10-block vicinity. UUID ordering means only the lower UUID may initiate the pair; both NPCs must be available, have line of sight and be within the approach range.
- The initiator approaches at a walking speed. At conversational distance both residents stop and face one another for 100–179 ticks (about 5–9 seconds). Their synced talking flag drives a subtle head/hand gesture; sparse happy-villager particles provide a visible speech cue. A completed exchange slightly increases both residents' familiarity.
- Ordinary walking, destination travel, bench rest, smoking and strolling yield during a conversation. The exchange ends on timeout, damage, combat, panic/death-shock, surrender/knockdown, following a player, losing line of sight, moving apart or leaving the active routine window.
- The pair link and timer are transient and are not saved to NBT. A chunk/world reload therefore clears the temporary talking pose instead of leaving a stale partner reference. Network protocol remains **8**.

This feature does not yet show text dialogue over residents. The particles and gestures are visual cues; actual dialogue variety and group conversations remain future work.

## When a resident may rest

- The resident must be a persistent, non-police civilian. Temporary ambient passers-by are excluded.
- The resident's deterministic daily routine must be active and currently select the `MEETING` destination.
- The AI goal must not be interrupted by combat, a target, following a player, injury/knockdown, surrender, sprinting, a recent panic response or nearby hostile monsters.
- A resident only attempts to visit occasionally: there is a one-in-three admission roll after a 2,400–4,800 tick cooldown. First searches are staggered by UUID so a newly loaded crowd does not all scan at once.

## Bench search and seat safety

The search checks a 10-block radius around the resident and only reads already-loaded chunks. It does not force-load chunks. A candidate must be an existing Huhumn bench, have a clear approach side with a sturdy floor and headroom, and have a collision-free resident position. The AI checks whether another resident is resting at the same bench and whether a player is already sitting on its passenger anchor. A short hostile-mob exclusion prevents civilians from choosing a bench beside immediate danger.

Among the three nearest available benches, one is selected. The resident walks to the clear side, sits for 180–419 ticks (about 9–21 seconds), and uses a synchronized seated animation. Afterward the resident gets up at the approach position. Player bench interaction also refuses a seat currently occupied by a resting civilian.

## Saving and limitations

A resting civilian remains its own `HumanNpcEntity`; no disposable passenger entity is attached. The save records a `BenchResting` marker and a safe approach position. On load, the temporary no-gravity/seated state is cleared and the resident is restored on the ground in front of the bench, avoiding a floating NPC after restart.

Bench use is an optional low-frequency idle activity, not a pathfinding guarantee. It may not occur when there are no benches, no suitable approach surface, no loaded candidate chunks, no nearby free seats or when the resident's routine is outside its social hours. The code is covered by a static regression validator and dedicated-server startup smoke-test; actual pose alignment and multiplayer appearance still require in-game testing.

Network protocol remains **8**. No mandatory config options or dependencies were added.

