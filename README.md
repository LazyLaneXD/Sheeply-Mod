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

## Vanilla tweaks

The following experimental tweaks use `config/sheeply-vanilla.properties`,
created on first launch. Changes take effect after restarting the game or
server. For multiplayer, install Sheeply on the server and clients and keep
the climbing setting consistent.

| Setting | Default | Effect |
| --- | --- | --- |
| `adaptiveEyes` | `true` | Gradually increases lightmap gamma in darkness without exceeding vanilla's maximum. |
| `eyeAdjustmentPercent` | `20` | Maximum gamma increase, from 0 to 30 percent. |
| `smartOutline` | `true` | Lightens the targeted outline for common interactable blocks and ores in low light. |
| `smoothThirdPersonCamera` | `true` | Eases the third-person camera back out after an obstruction clears. |
| `soundDucking` | `true` | Gradually reduces repeated nearby rain, portal, piston, water and villager ambient sounds. |
| `soundDuckingPercent` | `30` | Maximum reduction, from 0 to 50 percent. |
| `fastLadderSlide` | `true` | Sneak while climbing to slide down; scaffolding retains vanilla behavior. |
| `reachAroundPlacement` | `true` | While sneaking, aim down at the far edge of the full block underfoot to place against its side. |
| `itemFireBuffer` | `true` | Protects a dropped item briefly after its first fire damage. |
| `itemFireBufferTicks` | `60` | Protection duration, from 0 to 200 ticks. |
| `miningPickupAssist` | `true` | Gently pulls nearby drops toward the player after mining a block in front of them. |
| `miningDropClumping` | `true` | Runs vanilla's item-merging checks on nearby drops after mining, with a per-block limit. |
| `mountedHorseSwimming` | `true` | Prevents water from automatically dismounting horse riders. |
| `smootherBoatTurning` | `true` | Reduces boat steering inertia. |
| `fasterPoweredMinecarts` | `true` | Raises the movement speed limit on active powered rails. |
| `poweredMinecartSpeedPercent` | `150` | Powered-rail limit relative to vanilla, from 100 to 200 percent. |

Item protection is a one-time window per dropped entity, persists across
unloads, and does not protect against non-fire damage. Minecarts retain
vanilla acceleration and limits away from active powered rails. Horse water
movement otherwise remains vanilla.
Reach-around uses the vanilla block-interaction packet and normal placement
checks; server protection or anti-cheat plugins may reject the adjusted hit.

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
