# Test Report

## 2026-06-19

- Created local modified BlockShipsRU project from BlockShips upstream source.
- Adapted build metadata for local Java 25 / Paper 26.2 workflow.
- Built successfully with `.\scripts\gradle-local.ps1 clean build`.
- Installed `BlockShipsRU.jar` to `D:\Documents\Minecraft\server-dev\plugins\BlockShipsRU.jar`.
- Installed full ProtocolLib `5.4.0` release jar to `D:\Documents\Minecraft\server-dev\plugins\ProtocolLib.jar`.
- Verified local server startup and shutdown on `D:\Documents\Minecraft\server-dev`; `BlockShipsRU v0.1.0` enabled and disabled cleanly.

Verified command sequence:

```powershell
.\scripts\gradle-local.ps1 clean build
.\scripts\install-server-dev.ps1
```

Observed startup notes:

- ProtocolLib `5.4.0` warns that Minecraft `26.2.0` has not been tested yet.
- BlockShipsRU registered steering with `STEER_VEHICLE` fallback because `PLAYER_INPUT` was not exposed by the installed ProtocolLib build.
- No `ERROR`/`SEVERE` entries remained in the final startup check.

Manual gameplay validation still needed: `/blockships help`, `/blockships give ship_wheel`, custom ship assembly, boarding, WASD steering, passenger behavior with a friend, and disassembly.

## Unreleased Fix Notes

- Fixed `/blockships give custom`: it should give a ship wheel for custom block-built ships.
- Old invalid `custom` kits should now show guidance instead of repeated "unknown ship type" errors.
- Common wood/color placeholders should now render as Russian names while preserving internal recipe keys.
- Visible action bars for speed and ship health should now be Russian.
- Ship storage container titles from scanned custom ships should now be Russian.
