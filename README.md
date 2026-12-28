# Sheeply

Sheeply is a Fabric mod for Minecraft 1.16.5. It adds configurable water-entry
splashes, underwater movement bubbles, and rain splashes. Press **N** in-game
to open the settings, where each effect and its particle density can be changed.
Settings are saved in `config/sheeply.properties`.

The optional no-attack-cooldown setting removes the attack-strength recharge and
the delay after a missed attack. In singleplayer it applies to the integrated
server. In multiplayer, the server controls combat damage: install Sheeply on
the server and configure its own `config/sheeply.properties` as well. Existing
damage immunity and other server rules still apply.

## Installation

Install Fabric Loader 0.15.11 or newer for Minecraft 1.16.5, then put the
Sheeply JAR and [Fabric API](https://modrinth.com/mod/fabric-api/version/0.42.0+1.16)
for 1.16.5 in the game's `mods` folder.

## Building

Use JDK 17 to build with `./gradlew build` (or `gradlew.bat build` on Windows).
The distributable mod is `build/libs/sheeply-1.0.0.jar`.

## Current limitations

Wet-ground gloss, sun rays, shader-like rendering, and additional player
animations are not yet implemented. Particle effects add rendering work, and
no FPS improvement over Sodium is promised. Sheeply does not attempt to detect
all mod conflicts or deliberately crash when one occurs. Visual effects have
not yet been verified in gameplay.
