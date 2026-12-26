# Modrinth listing

Copy each block into the matching field on the Modrinth project page.

## Name

```
Draggle-Tail Utils x Beyond the Bond Compat
```

## URL

```
dtu-btb-compat
```

The README's Modrinth links point to `https://modrinth.com/mod/dtu-btb-compat`. If you pick another URL, change them too.

## Summary

```
Lets Draggle-Tail Utils and Book of Dragons: Beyond the Bond run together without crashing.
```

## Settings

| Field | Value |
|:--|:--|
| Icon | `branding/icon.png` |
| Categories | Utility, Mobs |
| Environment | Client and server, required on both |
| License | MIT |
| Source | https://github.com/ISenseHostility/dtu-btb-compat |
| Issues | https://github.com/ISenseHostility/dtu-btb-compat/issues |

### Each version

| Field | Value |
|:--|:--|
| Version number | the `mod_version` in `gradle.properties`, e.g. `1.1.0` |
| Channel | Release |
| Loaders | NeoForge for the `neoforge` jar, Forge for the `forge` jar |
| Game versions | 1.21.1 for the `neoforge` jar, 1.20.1 for the `forge` jar |
| Dependencies | *Required*: Draggle-Tail Utils (`draggle-tail-utils`), Book of Dragons (`book-of-dragons`) and FAUNA Engine (`fauna-engine`) |

Beyond the Bond is not on Modrinth, so it cannot be added as a dependency. The description says it is needed and links to its CurseForge page.

## Description

Paste this into the description editor. Modrinth takes Markdown with some HTML.

The images load from this repository's `branding/` folder, which only works
while the repository is public. If they do not show, upload the files from
`branding/` to the project's gallery and use those image links instead.

```markdown
![DTU x BtB Compat](https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/banner.png)

<p align="center">
  <img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/badges/minecraft.png" alt="Minecraft 1.21.1" width="154" height="50">
  <img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/badges/neoforge.png" alt="NeoForge 21.1.x" width="146" height="50">
  <img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/badges/side.png" alt="Install on client and server" width="250" height="50">
  <a href="https://github.com/ISenseHostility/dtu-btb-compat"><img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/badges/github.png" alt="Source on GitHub" width="158" height="50"></a>
</p>

**Lets [Draggle-Tail Utils](https://modrinth.com/mod/draggle-tail-utils) and [Book of Dragons: Beyond the Bond](https://www.curseforge.com/minecraft/mc-mods/beyond-the-bond) run together.**

With both mods installed, the game crashes while loading. Install this mod next to both of them and the crash goes away. Both mods' flight changes then work: Draggle-Tail Utils' handling of ridden dragons caught in its nets, and Beyond the Bond's flight QTE.

> **Needs Beyond the Bond**, which is only on [CurseForge](https://www.curseforge.com/minecraft/mc-mods/beyond-the-bond), so Modrinth cannot install it for you. Get it there. The other mods it needs, Draggle-Tail Utils, [Book of Dragons](https://modrinth.com/mod/book-of-dragons) and [FAUNA Engine](https://modrinth.com/mod/fauna-engine), are on Modrinth and listed as dependencies.

Made for the [Dragon's Edge](https://www.curseforge.com/minecraft/modpacks/dragons-edge-riders-of-berk) modpack, but it works in any pack with both mods.

![The Crash](https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/crash.png)

Without this mod, the log ends with:

    InjectionError: Critical injection failure: Redirector btb$keepFlying(...)Z in beyondthebond.mixins.json:RiderMixin from mod beyondthebond failed injection check, (0/1) succeeded.

Both mods change the same line of FAUNA Engine's flight code (`isQteActive()` in `FaunaBase.travelTimed`) with a mixin `@Redirect`, and only one redirect can own a call. The two changes do not actually disagree. Draggle-Tail Utils switches the QTE off while a ridden dragon is caught in a net, and Beyond the Bond switches it off while its own flight QTE runs.

![The Fix](https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/fix.png)

This mod takes the redirect off Beyond the Bond's handler and adds the same check back in a way that runs after Draggle-Tail Utils' redirect. Both checks then apply.

- This part does nothing unless both mods are installed and still conflict. If one of them fixes the conflict in an update, it logs that it is no longer needed.
- If Beyond the Bond changes this part of its code, the compat mod does not guess. It leaves Beyond the Bond alone and logs an error under `DTU x BtB Compat` asking for a newer version.

![What Else It Does](https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/more.png)

- **Dragon Eye:** The server no longer stands still while a Dragon Eye looks for a lair. Building a lair in the world is faster too.
- **Eggs from chests:** A Beyond the Bond egg from a chest never hatched in survival. Now it does, with a wild dragon's traits.
- **Prowess lesson:** It counts bites made while riding, but the attack key only breathed fire. While that lesson runs, the attack key bites.
- **For datapacks:** The advancement trigger `dtu_btb_compat:dragon_bond` lets quest books and datapacks see games, baths, lessons, raised stats and hatched eggs. Its conditions are listed on GitHub.

These parts are separate from the crash fix. If an update changes the code one of them hooks into, it is skipped and the game still starts.

![Installing](https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/install.png)

Put the jar in the `mods` folder on the client and the server, next to Beyond the Bond and Draggle-Tail Utils. MixinSquared is included in the jar, so there is nothing else to install.

![Tested With](https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/tested.png)

- **Minecraft** 1.21.1, **NeoForge** 21.1.268
- **Beyond the Bond** 0.1.4
- **Draggle-Tail Utils** 2.4.1
- **Book of Dragons** 1.4.2, **FAUNA Engine** 1.3

Tested on a dedicated server with these mods alone and in the full Dragon's Edge pack, and in the game itself.

![Other Minecraft Versions](https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/versions.png)

- **1.20.1 (Forge):** the two mods already start together there, so there is no crash to fix. There is a Forge file with the other three fixes: the Dragon Eye, eggs from chests and the Prowess lesson.
- **Fabric and 26.x:** neither mod has a version for them yet.

![Licence and Credits](https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/credits.png)

MIT licensed. Source code, the full explanation and the issue tracker are on [GitHub](https://github.com/ISenseHostility/dtu-btb-compat). [MixinSquared](https://github.com/Bawnorton/MixinSquared) by Bawnorton is MIT licensed and ships inside the jar.

*Beyond the Bond, Draggle-Tail Utils, Book of Dragons and FAUNA Engine belong to their authors. This is an unofficial compatibility patch and contains none of their code.*
```
