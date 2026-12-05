# Easy Attribute (Fabric, Minecraft 1.21.1, Java 21)

Swap any two hotbar slots with one key. Client-side only; configurable in-game.

## Build on Windows
1. Install JDK 21 (e.g. Eclipse Temurin 21) and confirm: `java -version` shows 21.
2. Open Command Prompt in this folder and run:
       gradlew.bat build
   (first run downloads Gradle, Minecraft and Fabric: needs internet, takes a few minutes)
3. The mod is created at `build\libs\easy-attribute-1.0.0.jar`
   (ignore `...-sources.jar`).

## Install
1. Install Fabric Loader for 1.21.1 (https://fabricmc.net/use/installer/) and create the profile.
2. Download Fabric API for 1.21.1 (Modrinth) and put it in `%appdata%\.minecraft\mods`.
3. Copy `easy-attribute-1.0.0.jar` into `%appdata%\.minecraft\mods`.
4. Start the Fabric 1.21.1 profile.

## Use / test
- Open the menu: press **U** (rebindable under Options > Controls > Easy Attribute) or type `/easyattribute`.
- Defaults: G = 1<->9, H = 2<->8, J = 3<->7, K = 4<->6.
- Put a sword in slot 1, an ender pearl in slot 9, close all screens, press G: they swap and
  a green message appears above the hotbar.
- In the menu: click a Slot button to cycle 1-9 (Shift+click goes backwards); click the key
  button then press a key (Esc cancels, Backspace unbinds); ON/OFF enables a combo; X removes it;
  "+ Add Combination" adds unlimited more (paged). Everything saves instantly to
  `%appdata%\.minecraft\config\easyattribute.json`.
- Duplicate keys, and keys used by Minecraft controls, are rejected with a red message.

## Fair play / server notes
- Uses the normal inventory click (SWAP, the same as hovering a slot and pressing a number key).
  No extra packets, no exploits. Works on vanilla servers and in singleplayer.
- Server-side anti-cheat plugins may dislike inventory clicks while the inventory is closed
  and could block or flag them; the mod cannot detect that. Servers that ban mods may ban it.
- Swaps only fire with no screen open (not in chat/inventory/containers) and not in spectator mode.
- If you later bind a Minecraft control to a key that a combo uses, both will trigger; rebind one.
