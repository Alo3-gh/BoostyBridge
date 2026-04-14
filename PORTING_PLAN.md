# BoostyBridge Fabric Port Plan

Target stack:
- Minecraft 26.1
- Fabric Loader 0.18.6
- Fabric API (matching MC version)

## Goal
Migrate Bukkit plugin behavior to a server-side Fabric mod with feature parity.

## Milestones

1. Build and runtime migration
- [x] Replace Bukkit/Paper build pipeline with Fabric Loom.
- [x] Add `fabric.mod.json` and mod entrypoint.
- [x] Move Fabric code into a dedicated source tree and keep legacy Bukkit code as reference.

2. Core services port
- [x] Port Boosty auth/token refresh manager.
- [x] Port blog/subscribers API manager.
- [x] Port config/messages loading with hot reload.
- [x] Port sync scheduler (periodic async sync + admin force sync).

3. Data layer parity
- [x] Port SQLite/MySQL storage and schema.
- [x] Keep link model and level update semantics.
- [x] Keep active subscribers metric query for placeholders/status.

4. Gameplay/admin features parity
- [x] `/boosty link <name>` with ownership verification flow.
- [x] `/boosty info`, `/boosty reload`.
- [x] `/boosty admin info|unlink|forcelink|forcesync`.
- [x] Reward give/take command execution from server console.
- [x] Global congratulation messages.

5. Integrations and extras
- [ ] Fabric-side placeholder integration (or compatible API bridge).
- [ ] Optional metrics integration.
- [x] Keep Discord webhook hook path (if enabled in config).

6. Validation
- [x] Build mod jar successfully.
- [ ] Run dedicated server smoke test.
- [ ] Verify all command paths and sync scenarios.
- [x] Document migration and config differences.
