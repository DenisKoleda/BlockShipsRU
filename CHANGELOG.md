# Changelog

All notable changes to this local BlockShipsRU fork are recorded here.

## Unreleased

- Treat `/blockships give custom` as an alias for a ship wheel instead of creating an invalid prefab kit.
- Hide technical `ships.custom` from prefab-kit handling and tab completion.
- Show guidance instead of repeated "unknown ship type" errors when an old invalid custom kit is used.
- Localize common wood and color names in item display names and lore.
- Keep internal variant keys in item metadata so localized balloon names still craft airships correctly.
- Localize visible ship health/speed action bars and ship storage inventory titles.
- Show Russian labels next to technical IDs in `/blockships give`.

## 0.1.0 - 2026-06-19

### Added

- Local modified fork based on BlockShips `0.0.15` by def9a2a4.
- Java 25 / Paper-Purpur 26.2 local build flow.
- Russian first-pass translation for main commands, menu labels, items, and documentation.
- Local install script for `D:\Documents\Minecraft\server-dev\plugins\BlockShipsRU.jar`.
- Runtime verification notes for local `server-dev`.

### Changed

- Artifact name changed to `BlockShipsRU-0.1.0.jar`.
- Plugin name changed to `BlockShipsRU`.
- Upstream bStats metrics were removed for this modified fork.
- Server version detection now handles local Paper version strings such as `26.2.build.23-alpha`.

### License

- The upstream BlockShips non-commercial license is retained in `LICENSE.txt`.
