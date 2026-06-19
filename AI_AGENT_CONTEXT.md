# BlockShipsRU AI Agent Context

Use this file as portable context for AI agents working on this project.

## Project

- Project path: `D:\Documents\Minecraft\BlockShipsRU`
- Plugin name: `BlockShipsRU`
- Upstream: `https://github.com/def9a2a4/BlockShips`
- Upstream baseline: BlockShips `0.0.15`
- License: `BLOCKSHIPS NON-COMMERCIAL LICENSE v1.0`, retained in `LICENSE.txt`
- Target: Paper/Purpur Minecraft `26.2`
- Java: `25`
- Local dev server: `D:\Documents\Minecraft\server-dev`
- Local dev port: `25566`
- Production `/srv/minecraft` is out of scope unless explicitly requested.

## Build And Install

```powershell
cd D:\Documents\Minecraft\BlockShipsRU
.\scripts\gradle-local.ps1 clean build
.\scripts\install-server-dev.ps1
```

Built jar:

```text
D:\Documents\Minecraft\BlockShipsRU\build\libs\BlockShipsRU-0.1.0.jar
```

Installed local jar:

```text
D:\Documents\Minecraft\server-dev\plugins\BlockShipsRU.jar
```

## Runtime Notes

- ProtocolLib is needed for WASD steering and smoother packet-driven behavior.
- Use the full ProtocolLib release jar for the dev server, not the smaller Maven compileOnly artifact.
- Final local startup check on 2026-06-19 enabled `BlockShipsRU v0.1.0`; known warnings are ProtocolLib's untested `26.2.0` notice and `STEER_VEHICLE` fallback.
- This is a modified fork, not an official upstream BlockShips release.
- Keep attribution and `LICENSE.txt` intact.
- Main command remains `/blockships`; alias `/shipsru` is also registered.

## First Test Surface

- Give wheel: `/blockships give ship_wheel`
- Give kits: `/blockships give smallship`, `/blockships give bigship`, `/blockships give smallairship`
- Help: `/blockships help`
- Info: `/blockships info`
- Dismount: `/blockships dismount`
