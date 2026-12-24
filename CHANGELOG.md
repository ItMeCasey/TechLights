# Changelog

## 2026.12.9 (every build except fabric-1.21.1 and neoforge-1.21.1)

- Much lower memory use on Minecraft 26.1.2 to 26.4: the LED Light Bar had 479,232 block states and now has 19,968. Bars already placed keep their color, effect and direction.
- On those versions a bar's effect is part of its block entity data, so `/setblock` and `/fill` set it with `techlights:tech_bar[color=cyan]{effect:"pulse"}`. `[effect=pulse]` and `[conn_left=true]` no longer work there.
- Fixed: on Minecraft 1.19.2, 1.19.4 and 1.20.1, the recipes that recolor a light did not work.
- On Forge 26.1.2 and later, the mod's messages use Forge's current network registration.
- Replaced calls that Forge has deprecated.

## 2026.12.8

- Placed lights can be turned: hold a Screwdriver, look at the light and press R, or Shift+R for the other way. Works on every style, including LED light bars.
- The placement ghost now has an arrow showing which way the light points.
- The rotate key can be changed in Controls.
- Lights and switches turn with structures that are rotated or mirrored.
- Fixed: the outline of corner strips and floodlights on ceilings was on the wrong side.
- Much faster startup and lower memory use on Minecraft 1.19.2 to 1.21.1.
- Fixed: Forge 1.19.2 to 1.21.1 and NeoForge 1.21.1 dedicated servers crashed on startup.
- Fixed: none of the crafting recipes worked on Minecraft 1.21.1.

## 2026.12.7

- Fixed: the built-in colored light drew on top of OptiFine shader packs. It now turns itself off like it does for Iris and Oculus.
- Fixed: LED light bars had no colored light with Shimmer installed.

## 2026.12.6

- Lights now color everything they light up, not just a small patch around the lamp, with a smooth round falloff.
- Colored light no longer shows through walls; walls cast shadows.
- New `fallbackColorStrength` setting in `config/techlights.json` sets how deep the color is (0 to 3, default 1.8).
- Lights keep their color out to 160 blocks. The new `fallbackColorDistance` setting changes that (16 to 512).
- Much better frame rate with many lights placed.
- Fixed: worlds would not open with the mod installed on 1.19.2 and 1.19.4, and the color-changing recipes did not work on 1.20.1.
- Fixed: no colored light at all on Forge 1.19.2, 1.19.4 and 1.20.1.
- Fixed: colored light from the Overworld followed you into other dimensions.
- Fixed: colored light stayed behind when a wall was broken, and was missing from a wall built next to a light.
- The built-in colored light turns itself off when Shimmer is installed, so the two don't stack.

## 2026.12.5

- Brightened the colored glow cast by lights onto nearby surfaces.
- Added a ghost preview when placing a light. Press R to rotate it around the targeted face or Shift+R to rotate it the other way.
- Fixed Rainbow Run so the gradient travels in the selected direction on every long face of the strip.

## 2026.12.4

- Restored the soft colored glow on nearby surfaces for Minecraft 26.2–26.4 on Forge, Fabric, and NeoForge, replacing the translucent boxes around lights.

## 2026.12.3

- Faster game loading: the LED Light Bar no longer adds a minute or more to the loading screen.

## 2026.12.2

- Fixed: the combined jars did not work on most Minecraft versions. There is now one jar for each mod loader and Minecraft version.
- Fixed: on Forge, the mod's textures, models and other files were not loaded.
- Fixed: on Minecraft 26.3 and later, left click did not work in the mod's screens.
- Fixed: the LED Light Bar used so much memory while loading that the game could run out on 1.21.1.
