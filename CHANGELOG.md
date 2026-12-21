# Changelog

## 1.0.0

First release.

- Lets Draggle-Tail Utils and Book of Dragons: Beyond the Bond run together on Minecraft 1.21.1 (NeoForge). Without it, the game crashes while loading with `Critical injection failure: Redirector btb$keepFlying ... failed injection check`.
- Both mods' flight changes work: Draggle-Tail Utils' handling of ridden dragons caught in its nets, and Beyond the Bond's flight QTE.
- Does nothing unless both mods are installed and still conflict. It logs why under `DTU x BtB Compat`, including when an update to either mod has made it unnecessary.
- If Beyond the Bond changes the code this mod relies on, it does not guess. It leaves Beyond the Bond alone and logs an error asking for a newer version.
- MixinSquared 0.3.9 is included in the jar, so there is nothing else to install.
- Install on the client and the server.

Tested with Beyond the Bond 0.1.4, Draggle-Tail Utils 2.4.1, Book of Dragons 1.4.2 and FAUNA Engine 1.3 on NeoForge 21.1.268.
