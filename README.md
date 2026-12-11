# PvP Client (Fabric, Minecraft 1.21.11)

Client-side HUD mod: FPS, CPS (left | right), ping, coordinates, keystrokes (WASD, LMB/RMB with CPS, Space).

## Build
1. Install JDK 21 and Gradle 9.x (or copy these files into the official Fabric example mod for 1.21.11, which includes the Gradle wrapper).
2. `gradle wrapper` (once), then `./gradlew build`
3. Jar is in `build/libs/pvpclient-1.0.0.jar`. Drop it in `.minecraft/mods` with Fabric Loader 0.18.4+ and Fabric API for 1.21.11.

## Use
Right Shift toggles the HUD (rebindable under Controls > PvP Client).
