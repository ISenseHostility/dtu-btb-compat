# CurseForge project

Text and settings for the CurseForge project page. The description below can be pasted into the page editor as Markdown.

## Settings

| Field | Value |
|:--|:--|
| Name | Draggle-Tail Utils x Beyond the Bond Compat |
| Summary | Lets Draggle-Tail Utils and Book of Dragons: Beyond the Bond run together without crashing. |
| Main category | Addons |
| Other categories | Miscellaneous |
| License | MIT |
| Source | https://github.com/ISenseHostility/dtu-btb-compat |
| Issues | https://github.com/ISenseHostility/dtu-btb-compat/issues |

### Each file

| Field | Value |
|:--|:--|
| Release type | Release |
| Game version | 1.21.1 |
| Mod loader | NeoForge |
| Environment | Client and Server |
| Java | Java 21 |
| Related projects | Beyond the Bond: *Required Dependency*. Draggle-Tail Utils: *Required Dependency* |

## Description

**Lets Draggle-Tail Utils and Book of Dragons: Beyond the Bond run together.**

With both mods installed, the game crashes while loading with `Critical injection failure: Redirector btb$keepFlying ... failed injection check`. Install this mod next to both of them and the crash goes away. Both mods' flight changes then work: Draggle-Tail Utils' handling of ridden dragons caught in its nets, and Beyond the Bond's flight QTE.

**What causes the crash**

Both mods change the same line of FAUNA Engine's flight code (`isQteActive()` in `FaunaBase.travelTimed`) with a mixin `@Redirect`, and only one redirect can own a call. This mod takes the redirect off Beyond the Bond's handler and adds the same check back in a way that works alongside Draggle-Tail Utils. Nothing else in either mod changes.

**Good to know**

- Only needed on Minecraft 1.21.1 (NeoForge). On 1.20.1 (Forge) the two mods already work together without it, and neither has a 26.x version yet.
- Install it on the client and the server.
- It does nothing unless both mods are installed and still conflict. If one of them fixes the conflict in an update, it logs that it is no longer needed.
- If Beyond the Bond changes this part of its code, the compat mod does not guess. It logs an error under `DTU x BtB Compat` and asks for a newer version.
- MixinSquared is included in the jar. Nothing else to install.

Tested with Beyond the Bond 0.1.4, Draggle-Tail Utils 2.4.1, Book of Dragons 1.4.2 and FAUNA Engine 1.3 on NeoForge 21.1.268.

Made for the [Dragon's Edge](https://www.curseforge.com/minecraft/modpacks/dragons-edge-riders-of-berk) modpack. Source and issue tracker on [GitHub](https://github.com/ISenseHostility/dtu-btb-compat).

*Beyond the Bond, Draggle-Tail Utils, Book of Dragons and FAUNA Engine belong to their authors. This is an unofficial compatibility patch and contains none of their code.*
