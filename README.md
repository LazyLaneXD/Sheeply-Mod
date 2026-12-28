# Sheeply

Sheeply is a Fabric mod for Minecraft 1.16.5. It adds configurable water-entry
splashes, underwater movement bubbles, rain splashes, a wet-ground sheen, sun
rays, and a subtle player breathing animation. Press **N** in-game to open the
settings. Effects can be disabled individually; particle density and water
particle speed, wet-ground and sun-ray strength, wetting time, and animation
speed are adjustable. Settings are saved in `config/sheeply.properties`.

The sheen builds up over 35 seconds by default and fades when the rain stops.
It is a lightweight overlay on nearby, rain-exposed full blocks, not a physical
water simulation or reflective shader. The rays are a translucent sky effect,
not volumetric lighting. Higher density increases the number of nearby blocks
and particles processed; lower it or disable effects to reduce their cost.
Wet-ground surface checks are spread across client ticks to reduce spikes.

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

These effects are not a replacement for a shader pack or a performance renderer.
No FPS improvement over Sodium is promised. Sheeply reports failures in its
visual callbacks with a possible mod-conflict message and the original cause;
it cannot identify every conflict or prove another mod caused a failure.
