## Huhumn 0.76.5 — implementation committed; CI pending

- Added HumanNpcModel.applyNaturalIdleMotion: low-amplitude weight shifting, shoulder settle and head tilt for calm standing residents.
- Motion phase uses the existing appearance seed; residents do not move in sync. The blend fades with movement and yields to social conversation, smoking, sprinting, injury and hit reactions.
- Corpse/knockdown, surrender, bench-resting and other dedicated pose branches remain earlier returns and are not modified.
- Client-side model math only: no AI goals, scans, tick loops, synced data, packet/NBT, geometry, seed rolls or dependencies. Protocol remains 12.
- 0.76.4 is verified: run #582 passed validators, build, dedicated-server smoke-test and artifact upload. JAR hash: 2a4df704f2926f6622d032c43b7c5bfb7ae44c0daf41e63c1c2ca9b857635801.
- Validate the new idle markers and version checks, then full CI including dedicated-server smoke-test. Manual client visual review is still needed for idle crowd movement and state transitions.

> Previous handoff and release history follow.
