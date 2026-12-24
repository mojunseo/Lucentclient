<p align="center"><img src="branding/lucent-icon.svg" width="96" alt=""></p>

# Lucent Client

**English** | [한국어](README.md) | [日本語](README.ja.md)

A Fabric client mod for Minecraft: Java Edition, with its own desktop launcher.

This repository holds the downloads and this guide only. Report problems and ideas in [Issues](https://github.com/mojunseo/Lucentclient/issues).

## Features

Press **Right Shift** in game to open the menu. Click a module's switch to turn it on or off, or the rest of its row to see its settings next to the list. Find a module with the search field at the top, or jump to a category on the left.

- **HUD**: FPS, coordinates, keystrokes, CPS, armor and durability, status effects, ping, TPS, server address, clock, game time, session time, stopwatch (**J**), speed, compass, saturation, item counter, inventory, block info, resource packs, memory. Drag them anywhere with the layout editor, and change text color, background, shadow and size per module.
- **PvP**: reach and combo display, cooldowns, TNT timer, snaplook (hold **V** to see yourself from behind), toggle sprint and sneak, zoom (scroll to change it while zoomed), FOV changer with separate amounts for walking, sprinting, Speed and flying.
- **Visuals**: crosshair, hit color, block outline, a clear view past fire, shields and pumpkins, hand position, own nametag, fullbright, time changer, no fog.
- **Waypoints** (**B**): save places, and the spot where you died, and see them in the world.
- **Performance**: entity and block entity culling by distance, fewer particles, hide rain and snow, hide decorations such as armor stands.
- **Other**: chat (timestamps, repeated messages in one line, longer history), scoreboard, ping in the tab list, boss bar, Discord Rich Presence.
- **Cosmetics**: cloth capes with moving pictures, wings from feathers and dragon skin to ice and clockwork, hats and halos. Flames, auroras and halos glow in the dark. For now only you can see yours.

## Install

### Mod

Supports Minecraft **1.21.4 and 26.1 to 26.3**.

1. Install [Fabric Loader](https://fabricmc.net/use/) 0.19.5 or newer and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Download the jar for your Minecraft version from [Releases](https://github.com/mojunseo/Lucentclient/releases) and put it in your `mods` folder.

| Minecraft | File |
|---|---|
| 1.21.4 | `lucentclient-<version>+1.21.4.jar` |
| 26.1, 26.1.1, 26.1.2 | `lucentclient-<version>+26.1.2.jar` |
| 26.2 | `lucentclient-<version>+26.2.jar` |
| 26.3 | `lucentclient-<version>+26.3.jar` |

### Launcher

Download it from [Releases](https://github.com/mojunseo/Lucentclient/releases): the `.exe` or `.msi` for Windows, or the `.AppImage`, `.deb` or `.rpm` for Linux.

The launcher signs in with your Microsoft account, then installs the game, Fabric, Java and Lucent Client on its own. Pick any Minecraft version from 1.19 on, and add mods from Modrinth: your mod list is shared by every version, and the right file for each version is downloaded when you play. Servers added to the game's multiplayer screen get a button above Play that goes straight into them.

On the Servers screen you can host a Minecraft server (vanilla or Fabric) on your own computer, without forwarding any ports. When you open it to friends, the launcher checks your network. If they can get in directly, it opens and closes the port on your router by itself; friends then connect to your internet address (IP), so give it only to people you know. If they can't, the server opens through a relay instead, under an address like `name.puritymc.kr`. The server is open while the launcher is running.

> The launcher isn't code-signed yet: on Windows choose "More info, Run anyway".

## License

[All rights reserved](LICENSE). You are free to install and use the official releases, but not to modify or redistribute them without permission. Versions up to v0.1.10 were released under Apache-2.0.
