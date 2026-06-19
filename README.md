# BlockShipsRU

Локальная modified-версия [BlockShips](https://github.com/def9a2a4/BlockShips) для тестов на Paper/Purpur 26.2.

Это не оригинальный BlockShips и не официальный релиз автора upstream. Исходный проект распространяется под `BLOCKSHIPS NON-COMMERCIAL LICENSE v1.0`; лицензия сохранена в `LICENSE.txt`.

## Что умеет

- Корабли и дирижабли из блоков без клиентских модов.
- Сборка кастомной конструкции через штурвал.
- Плавное движение через display entities.
- Места для пассажиров на ступеньках.
- Сундуки, бочки и часть функциональных блоков на корабле.
- Пушки из раздатчика с обсидианом сзади.
- Коллизии, здоровье корабля, persistence и восстановление после загрузки чанков.

## Важно

- Для нормального WASD-управления нужен ProtocolLib.
- Проект upstream помечен как pre-alpha. Перед тестом на важном мире делай backup.
- Эта версия предназначена для локального `server-dev`; production не трогать без отдельного запроса.

## Build

```powershell
cd D:\Documents\Minecraft\BlockShipsRU
.\scripts\gradle-local.ps1 clean build
```

Jar:

```text
D:\Documents\Minecraft\BlockShipsRU\build\libs\BlockShipsRU-0.1.0.jar
```

## Install To Local Dev

```powershell
.\scripts\install-server-dev.ps1
```

Скрипт копирует jar сюда:

```text
D:\Documents\Minecraft\server-dev\plugins\BlockShipsRU.jar
```

Для WASD-управления также нужен полноценный серверный `ProtocolLib.jar` в:

```text
D:\Documents\Minecraft\server-dev\plugins\ProtocolLib.jar
```

Не используй маленький Maven-артефакт `net.dmulloy2:ProtocolLib:5.4.0` как серверный jar: он подходит для compileOnly, но не содержит runtime-зависимости ProtocolLib.

## Commands

```text
/blockships help
/blockships info
/blockships give ship_wheel
/blockships give custom
/blockships give smallship
/blockships give bigship
/blockships give smallairship
/blockships recipes [player]
/blockships dismount
/blockships reload
```

## Quick Manual Test

1. Install `BlockShipsRU.jar` and ProtocolLib into `server-dev\plugins`.
2. Start the local Paper/Purpur server.
3. Run `/blockships give custom` or `/blockships give ship_wheel`.
4. Build a small wood platform, place the wheel on it, right-click the wheel.
5. Use the menu to detect and assemble the ship.
6. Board it and test WASD movement with a friend as passenger.

Ожидаемые предупреждения в локальном `server-dev`:

- ProtocolLib `5.4.0` пишет, что Minecraft `26.2.0` ещё не протестирован.
- BlockShipsRU может перейти на `STEER_VEHICLE` fallback, если ProtocolLib не отдаёт `PLAYER_INPUT`.
