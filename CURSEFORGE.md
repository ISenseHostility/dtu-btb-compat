# CurseForge listing

Copy each block into the matching field on the CurseForge project page.

## Title

```
Draggle-Tail Utils x Beyond the Bond Compat
```

## Summary

```
Lets Draggle-Tail Utils and Book of Dragons: Beyond the Bond run together without crashing.
```

## Settings

| Field | Value |
|:--|:--|
| Avatar | `branding/icon.png` |
| Main category | Addons |
| Other categories | Utility & QoL, Mobs |
| License | MIT |
| Source | https://github.com/ISenseHostility/dtu-btb-compat |
| Issues | https://github.com/ISenseHostility/dtu-btb-compat/issues |

### Each file

| Field | Value |
|:--|:--|
| Release type | Release |
| Game version | 1.21.1 for the `neoforge` jar, 1.20.1 for the `forge` jar |
| Mod loader | NeoForge for the `neoforge` jar, Forge for the `forge` jar |
| Environment | Client and Server |
| Java | Java 21 for the `neoforge` jar, Java 17 for the `forge` jar |
| Related projects | *Required Dependency*: Beyond the Bond, Draggle-Tail Utils, Book of Dragons and FAUNA Engine |

## Description

Paste this into the description editor's source-code view (the `<>` button).

The images load from this repository's `branding/` folder, which only works
while the repository is public. If it is private, upload the files from
`branding/` in the editor instead, in the order they appear.

Each badge gives a width as well as a height: CurseForge drops an image's height but keeps its width.

```html
<p><img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/banner.gif" alt="DTU x BtB Compat" width="800"></p>
<p style="text-align: center;"><img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/badges/minecraft.png" alt="Minecraft 1.21.1" width="154" height="50"> <img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/badges/neoforge.png" alt="NeoForge 21.1.x" width="146" height="50"> <img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/badges/side.png" alt="Install on client and server" width="250" height="50"> <a href="https://github.com/ISenseHostility/dtu-btb-compat"><img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/badges/github.png" alt="Source on GitHub" width="158" height="50"></a></p>
<p><strong>Lets Draggle-Tail Utils and Book of Dragons: Beyond the Bond run together.</strong></p>
<p>With both mods installed, the game crashes while loading. Install this mod next to both of them and the crash goes away. Both mods' flight changes then work: <a href="https://www.curseforge.com/minecraft/mc-mods/draggle-tail-utils">Draggle-Tail Utils</a>' handling of ridden dragons caught in its nets, and <a href="https://www.curseforge.com/minecraft/mc-mods/beyond-the-bond">Beyond the Bond</a>'s flight QTE.</p>
<p>Made for the <a href="https://www.curseforge.com/minecraft/modpacks/dragons-edge-riders-of-berk">Dragon's Edge</a> modpack, but it works in any pack with both mods.</p>
<p><img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/crash.gif" alt="The Crash" width="800"></p>
<p>Without this mod, the log ends with:</p>
<pre>InjectionError: Critical injection failure: Redirector btb$keepFlying(...)Z in beyondthebond.mixins.json:RiderMixin from mod beyondthebond failed injection check, (0/1) succeeded.</pre>
<p>Both mods change the same line of FAUNA Engine's flight code (<code>isQteActive()</code> in <code>FaunaBase.travelTimed</code>) with a mixin <code>@Redirect</code>, and only one redirect can own a call. The two changes do not actually disagree. Draggle-Tail Utils switches the QTE off while a ridden dragon is caught in a net, and Beyond the Bond switches it off while its own flight QTE runs.</p>
<p><img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/fix.gif" alt="The Fix" width="800"></p>
<p>This mod takes the redirect off Beyond the Bond's handler and adds the same check back in a way that runs after Draggle-Tail Utils' redirect. Both checks then apply.</p>
<ul><li>This part does nothing unless both mods are installed and still conflict. If one of them fixes the conflict in an update, it logs that it is no longer needed.</li><li>If Beyond the Bond changes this part of its code, the compat mod does not guess. It leaves Beyond the Bond alone and logs an error under <code>DTU x BtB Compat</code> asking for a newer version.</li></ul>
<p><img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/more.gif" alt="What Else It Does" width="800"></p>
<ul><li><strong>Dragon Eye:</strong> The server no longer stands still while a Dragon Eye looks for a lair. Building a lair in the world is faster too.</li><li><strong>Eggs from chests:</strong> A Beyond the Bond egg from a chest never hatched in survival. Now it does, with a wild dragon's traits.</li><li><strong>Draggle-Tail Utils' chests:</strong> Chests in dragon hunter camps, outposts and ships and the race track rewards were empty, because some loot tables did not load. Now they have their loot, with Beyond the Bond's dragon eggs among it.</li><li><strong>Prowess lesson:</strong> It counts bites made while riding, but the attack key only breathed fire. While that lesson runs, the attack key bites.</li><li><strong>For datapacks:</strong> The advancement trigger <code>dtu_btb_compat:dragon_bond</code> lets quest books and datapacks see games, baths, lessons, raised stats and hatched eggs. Its conditions are listed on GitHub.</li></ul>
<p>These parts are separate from the crash fix. If an update changes the code one of them hooks into, it is skipped and the game still starts.</p>
<p><img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/install.gif" alt="Installing" width="800"></p>
<p>Put the jar in the <code>mods</code> folder on the client and the server, next to Beyond the Bond and Draggle-Tail Utils. MixinSquared is included in the jar, so there is nothing else to install.</p>
<p><img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/tested.gif" alt="Tested With" width="800"></p>
<ul><li><strong>Minecraft</strong> 1.21.1, <strong>NeoForge</strong> 21.1.268</li><li><strong>Beyond the Bond</strong> 0.1.4</li><li><strong>Draggle-Tail Utils</strong> 2.4.1</li><li><strong>Book of Dragons</strong> 1.4.2, <strong>FAUNA Engine</strong> 1.3</li></ul>
<p>Tested on a dedicated server with these mods alone and in the full Dragon's Edge pack, and in the game itself.</p>
<p><img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/versions.gif" alt="Other Minecraft Versions" width="800"></p>
<ul><li><strong>1.20.1 (Forge):</strong> the two mods already start together there, so there is no crash to fix. There is a Forge file with the other four fixes: the Dragon Eye, eggs from chests, Draggle-Tail Utils' chests and the Prowess lesson.</li><li><strong>Fabric and 26.x:</strong> neither mod has a version for them yet.</li></ul>
<p><img src="https://raw.githubusercontent.com/ISenseHostility/dtu-btb-compat/main/branding/headers/credits.gif" alt="Licence and Credits" width="800"></p>
<p>MIT licensed. Source code, the full explanation and the issue tracker are on <a href="https://github.com/ISenseHostility/dtu-btb-compat">GitHub</a>. <a href="https://github.com/Bawnorton/MixinSquared">MixinSquared</a> by Bawnorton is MIT licensed and ships inside the jar.</p>
<p><em>Beyond the Bond, Draggle-Tail Utils, Book of Dragons and FAUNA Engine belong to their authors. This is an unofficial compatibility patch and contains none of their code.</em></p>
```
