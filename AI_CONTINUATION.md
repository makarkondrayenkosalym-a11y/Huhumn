## Huhumn 0.76.4 — implementation committed; CI pending



- Added `HumanNpcModel.applyUpperBodyLook(entity, netHeadYaw, limbSwingAmount)`. It shares a bounded fraction of the existing interpolated head-look angle with torso and both shoulders; head retains the vanilla target-facing angle.

- Follow-through is slightly stronger while walking or speaking; body lean is clamped. Gaze sources remain existing LookAtPlayerGoal, social partner LookControl, ambient greeting LookControl and idle random-look behavior.

- No new AI goals, ticking scans, synchronized entity fields, packet fields, NBT, model geometry, appearance seeds or dependencies. Protocol remains 12.

- 0.76.3 stride/foot-clearance/sprint timing and 0.76.2 population cap/rate changes remain in the release.

- Validate upper-body look markers and version checks, then full CI including dedicated-server smoke-test. Manual client visual review needed for target gaze, head/body alignment, walking turns and special poses.



> Previous handoff and release history follow.

