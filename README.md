# Smart Moving

[![CurseForge downloads](https://cf.way2muchnoise.eu/1899378.svg)](https://www.curseforge.com/minecraft/mc-mods/smart-moving-modern)

Smart Moving and Smart Render from Minecraft 1.7.10, ported to 1.20.1 (Forge, Fabric) and 1.21.1, 26.1.2, 26.2, 26.3
and 26.4 (NeoForge, Fabric). It adds climbing, crawling, sliding, swimming, diving, flying and more jumps, with the
animations that go with them. Smart Render is built in. Install the mod on the client and the server. The Fabric
versions also need Fabric API. On 26.4, NeoForge needs to be 26.4.0.9-beta or later.

## Moving
The default keys are **Grab** on Left Ctrl, **F9** to change the settings set, and **O** and **I** to raise and lower
your speed.

- **Climb:** hold Grab and walk into a ledge or a gap in a wall. Ladders and vines need no Grab. A flat wall with
  nothing to hold cannot be climbed.
- **Climb into a one-block gap:** hold Sneak as well.
- **Crawl:** hold Grab and Sneak while standing.
- **Slide:** hold Grab and Sneak while sprinting or running.
- **Charged jump:** hold Sneak, then jump.
- **Head jump:** hold Grab while jumping out of a sprint.
- **Side and back jumps:** tap a direction twice.
- **Wall jump:** next to a wall, click Jump twice and hold it.

Holding the sprint key is Smart Moving's sprint. Tapping forward twice is the game's usual run.

F9 goes through Easy, Medium (the default), Hard and off in survival and adventure, and on or off in creative.

## Settings
`smart_moving_options.txt` in the game folder holds the same `move.*` options as the 1.7.10 mod. On a server, the
same file in the server folder also sets who may change them, and can set them for everyone.

## Differences from 1.7.10
- Scaffolding, powder snow and cave, weeping and twisting vines climb as they do in the game.
- Smart Moving steps aside while you are a spectator, riding, sleeping, gliding with an elytra or in a riptide spin.
- Slow falling, levitation and gravity changes still apply.
- On 26.2 and later the game opens its Friends screen with O. While Smart Moving's speed keys work (creative mode by
  default), O changes your speed instead.
- Support for old mods (PlayerAPI, RedPower, Better Than Wolves, Ropes+, Carpenter's Blocks and others) is gone with
  them.

## Building
`tools/build.sh all` builds every version and puts the jars in `dist/dev/`. `tools/build.sh 26.2` builds one.

## Credits and license
Smart Moving and Smart Render are by Divisor. This port starts from [makamys's 1.7.10 fork](https://github.com/makamys/SmartMoving).
Ported to newer Minecraft versions by Iambda in 2026.

GPL-3.0-or-later, like the original. See `LICENSE` and `COPYING`.
