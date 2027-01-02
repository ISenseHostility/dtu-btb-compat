<p align="center">
  <img src="branding/banner.gif" alt="DTU x BtB Compat: Draggle-Tail Utils and Beyond the Bond, flying together without a crash" width="100%">
</p>

<p align="center">
  <a href="https://www.minecraft.net"><img src="branding/badges/minecraft.png" alt="Minecraft 1.21.1" height="50"></a>
  <a href="https://neoforged.net"><img src="branding/badges/neoforge.png" alt="NeoForge 21.1.x" height="50"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/draggle-tail-utils-x-beyond-the-bond-compat/files"><img src="branding/badges/version.png" alt="Version 1.2.0" height="50"></a>
  <a href="#installing"><img src="branding/badges/side.png" alt="Install on client and server" height="50"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/draggle-tail-utils-x-beyond-the-bond-compat"><img src="branding/badges/curseforge.png" alt="Get it on CurseForge" height="50"></a>
  <a href="LICENSE"><img src="branding/badges/licence.png" alt="MIT licence" height="50"></a>
</p>

<p align="center">
  A small NeoForge 1.21.1 mod that lets <a href="https://www.curseforge.com/minecraft/mc-mods/draggle-tail-utils">Draggle-Tail Utils</a> and <a href="https://www.curseforge.com/minecraft/mc-mods/beyond-the-bond">Book of Dragons: Beyond the Bond</a> run together.<br>
  Without it, the game crashes at startup when both are installed. It also fixes a few smaller things between them.<br>
  For Minecraft 1.20.1 on Forge, where the two do not crash, there is a <a href="#other-minecraft-versions">version with just the smaller fixes</a>.
</p>

<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/draggle-tail-utils-x-beyond-the-bond-compat/files"><b>Download</b></a> ·
  <a href="#installing">Install</a> ·
  <a href="#the-fix">How it works</a> ·
  <a href="#also-fixed">What else it does</a> ·
  <a href="#building">Build</a> ·
  <a href="CHANGELOG.md">Changelog</a> ·
  <a href="https://github.com/ISenseHostility/dtu-btb-compat/issues">Report a problem</a>
</p>

<br>

Made for the [Dragon's Edge](https://www.curseforge.com/minecraft/modpacks/dragons-edge-riders-of-berk) modpack, but it works in any pack with both mods.

<a name="the-crash"></a>
<img src="branding/headers/crash.gif" alt="The Crash" width="100%">

Both mods change the same line of FAUNA Engine's flight code: the `isQteActive()` call in `FaunaBase.travelTimed`. Both use a mixin `@Redirect`, and only one `@Redirect` can own a call. The second one fails, and because both mods mark their mixins as required, the game stops:

```
@Redirect conflict. Skipping beyondthebond.mixins.json:RiderMixin from mod beyondthebond->@Redirect::btb$keepFlying(...)Z with priority 1000, already redirected by draggletailutils.mixins.json:FaunaBaseMixin from mod draggletailutils->@Redirect::travelTimed(...)Z with priority 1000
InjectionError: Critical injection failure: Redirector btb$keepFlying(...)Z in beyondthebond.mixins.json:RiderMixin from mod beyondthebond failed injection check, (0/1) succeeded.
```

The two changes do not actually disagree. Both only switch the QTE off in a situation of their own:

| Mod | Switches the QTE off |
|:--|:--|
| Draggle-Tail Utils | while the dragon is caught in a net with a rider |
| Beyond the Bond | while its own flight QTE runs |

<a name="the-fix"></a>
<img src="branding/headers/fix.gif" alt="The Fix" width="100%">

1. Before Mixin applies anything, it reads both mods' mixins from their jars and checks that both still `@Redirect` that call.
2. It removes the `@Redirect` annotation from Beyond the Bond's handler, using [MixinSquared](https://github.com/Bawnorton/MixinSquared). Nothing else in Beyond the Bond changes, including the other two injections in the same mixin class.
3. It adds Beyond the Bond's check back as a MixinExtras `@ModifyExpressionValue`, which gets the value after Draggle-Tail Utils' redirect:

   ```java
   return qteActive && !((Object) this instanceof DragonBase dragon && ((RideControl) dragon).btb$flightQte());
   ```

Both checks then apply, as each mod intends.

It does nothing, and logs why, when:

- only one of the two mods is installed;
- either mod stops redirecting that call, for example after fixing the conflict on its side. This mod can then be removed;
- Beyond the Bond's handler is no longer the one it knows (see [When the mods update](#updating)). Rather than guess, it leaves the handler alone and logs an error asking for a newer version of this mod.

Its log lines are under `DTU x BtB Compat`. Report problems on the [issue tracker](https://github.com/ISenseHostility/dtu-btb-compat/issues).

<a name="also-fixed"></a>
<img src="branding/headers/more.gif" alt="What Else It Does" width="100%">

| | Before | With this mod |
|:--|:--|:--|
| **Dragon Eye** | The server stands still while a Dragon Eye looks for a lair: the game loads the whole lair, two million blocks, to learn its size. | Only the size is read from the file. Building a lair in the world is faster too. |
| **Eggs from chests** | Beyond the Bond's eggs carry a young dragon only if a dragon laid them. One from a loot table never hatches in survival. | It gets a wild dragon's traits when a player sets it down, as it already did in creative mode. |
| **Draggle-Tail Utils' chests** | Some loot tables do not load, so chests in dragon hunter camps, outposts and ships and the race track rewards are empty. On Forge 1.20.1 only the eggs and a Hideous Zippleback's extra drops are missing. | The tables are corrected while the game loads them. Dragon eggs in them are Beyond the Bond's, if it is installed. |
| **Prowess lesson** | The lesson counts bites made while riding, but with Book of Dragons 1.4.2 the attack key only breathes fire. | The attack key bites while that lesson runs. |

Each part needs only the mod it is about: the Dragon Eye and the chests Draggle-Tail Utils, the others Beyond the Bond. They are separate from the crash fix. If an update changes the code one of them hooks into, it is skipped and the game still starts.

### For datapacks: `dtu_btb_compat:dragon_bond`

Beyond the Bond has no advancements of its own. This advancement trigger lets a datapack or a quest book see what a player does with a dragon:

```json
{
  "criteria": {
    "lesson": {
      "trigger": "dtu_btb_compat:dragon_bond",
      "conditions": { "event": "stat", "kind": ["con"], "rank": ["A", "S"] }
    }
  }
}
```

| Condition | Meaning |
|:--|:--|
| `event` | Required. `activity`, `lesson` (the obedience lesson, all four steps), `stat` (a stat raised by a point, or already as high as training takes it) or `hatch` |
| `kind` | For an activity: `tag`, `fetch`, `plush`, `race`, `spar`, `bath`, `rest_together`, `fly`, `acrobatics` or `live_prey`. For a stat: `con`, `ath`, `agi`, `prw`, `pot` or `vig` |
| `rank` | For a stat: the rank it is at now, `D`, `C`, `B`, `A` or `S` |
| `species` | The dragon's species, such as `deadly_nadder` |
| `found` | For a hatched egg: `true` if it came from a chest, `false` if a dragon laid it |
| `species_hatched` | For a hatched egg: how many species this player has hatched, as a number or `{ "min": 3 }`. Counting starts with version 1.1.0 |
| `player` | The usual conditions on the player |

`kind`, `rank` and `species` are lists, and any one of the values will do. Leave a condition out to allow anything.

<a name="tested-with"></a>
<img src="branding/headers/tested.gif" alt="Tested With" width="100%">

- Minecraft 1.21.1, NeoForge 21.1.268
- Beyond the Bond 0.1.4
- Draggle-Tail Utils 2.4.1
- Book of Dragons 1.4.2, FAUNA Engine 1.3

Tested on a dedicated server with these mods alone and in the full Dragon's Edge pack. The mixin output was checked to confirm that `travelTimed` calls Draggle-Tail Utils' redirect and then this mod's check. The Dragon Eye, eggs from chests, all six stat lessons, fetch and bathing were also tried in the game itself.

<a name="other-minecraft-versions"></a>
<img src="branding/headers/versions.gif" alt="Other Minecraft Versions" width="100%">

Only Minecraft 1.21.1 on NeoForge has the crash.

- **1.20.1 (Forge):** both mods have 1.20.1 versions, and they already start together there. They still have the problems in [What Else It Does](#also-fixed), so there is a Forge version of this mod with those four fixes. It has no crash fix, because there is no crash, and it does not have the `dtu_btb_compat:dragon_bond` trigger. It needs nothing else installed. Its code is in [`forge-1.20.1/`](forge-1.20.1).

  Tested on Forge 47.4.32 with Beyond the Bond 0.1.4, Draggle-Tail Utils 2.4.1, Book of Dragons 1.4.2 and FAUNA Engine 1.3, on a dedicated server and with a client joined to it. A Dragon Eye search that has to load a lair took about 2 seconds before and under half a second with this mod.

  There is no crash because on 1.20.1 Beyond the Bond does not redirect the call. It changes the value `isQteActive()` returns while `travelTimed` runs, and that chains with Draggle-Tail Utils' redirect.
- **1.20.1 (NeoForge):** NeoForge's own 1.20.1 version stops at 47.1.106, and Book of Dragons, FAUNA Engine and Beyond the Bond need Forge 47.4 or newer. They do not start there.
- **Fabric:** neither mod has a Fabric version.
- **26.x:** neither mod has a 26.x version yet, nor do Book of Dragons and FAUNA Engine. Once both mods are out for it, it is worth checking whether they conflict there.

<a name="installing"></a>
<img src="branding/headers/install.gif" alt="Installing" width="100%">

Put the jar in the `mods` folder on the client and the server, next to Beyond the Bond and Draggle-Tail Utils. MixinSquared is included in the jar, so nothing else is needed.

The file name says what it is for: `neoforge-1.21.1` or `forge-1.20.1`.

<a name="building"></a>
<img src="branding/headers/build.gif" alt="Building" width="100%">

Needs Java 21, and Java 17 for the Forge version.

```bash
./gradlew build
```

The NeoForge jar is written to `build/libs/` and the Forge jar to `forge-1.20.1/build/libs/`. To build only one of them, use `./gradlew :build` or `./gradlew :forge-1.20.1:build`. The first build downloads Minecraft, NeoForge and Forge, which takes a few minutes. Beyond the Bond, Book of Dragons and FAUNA Engine are fetched from CurseForge through [CurseMaven](https://www.cursemaven.com) for compiling only. They are not included in the jar.

The banner, headers, badges, icon and in-game logo are pixel art drawn by the code in `branding/src/`. The ones that move are GIFs, each next to a PNG of its first frame. The badges show the versions in `gradle.properties`, so draw them again after changing `mod_version` there. This needs Node, Playwright, gifenc and pngjs:

```bash
node tools/build_branding.js
```

<a name="updating"></a>
<img src="branding/headers/update.gif" alt="When the Mods Update" width="100%">

**Book of Dragons 1.4.3 and FAUNA Engine 1.4 do not work yet.** They removed classes that Beyond the Bond 0.1.4 and Draggle-Tail Utils 2.4.1 build on. Stay on Book of Dragons 1.4.2 and FAUNA Engine 1.3. This mod refuses the newer ones with a message instead of a crash, on both NeoForge and Forge. When both mods support 1.4.3, take the `bookofdragons` and `faunaengine` entries out of [`neoforge.mods.toml`](src/main/templates/META-INF/neoforge.mods.toml) and [`mods.toml`](forge-1.20.1/src/main/templates/META-INF/mods.toml).

When Beyond the Bond or Draggle-Tail Utils updates:

1. Start the game or a server with both, and look for `DTU x BtB Compat` in the log.
2. If it reports that the two no longer conflict, the compat mod is not needed any more.
3. If it reports that Beyond the Bond's redirect is not the one it knows, compare the new `btb$keepFlying` handler (in `RiderMixin`) with `KNOWN_BTB_HANDLER` in [`ConflictCheck.java`](src/main/java/dev/dragonsedge/dtubtbcompat/ConflictCheck.java). Then update the list and the check in [`TravelTimedMixin.java`](src/main/java/dev/dragonsedge/dtubtbcompat/mixin/TravelTimedMixin.java) so they match, bump `mod_version` in `gradle.properties`, and add the version to [`CHANGELOG.md`](CHANGELOG.md).

The mixins behind [What Else It Does](#also-fixed) are in `mixin/bond`, `mixin/lair` and `mixin/loot`, and the Forge version has its own copies in the same folders under `forge-1.20.1/`. One that no longer fits is skipped without an error, so after an update try them in the game: look through a Dragon Eye, set down an egg from a chest, and finish a Prowess lesson. For the chests, look for `Couldn't parse element` with `draggletailutils` in the log: there should be none.

<a name="licence"></a>
<img src="branding/headers/credits.gif" alt="Licence and Credits" width="100%">

MIT, see [LICENSE](LICENSE). This covers the code and the art in `branding/`.

This mod contains no code from Beyond the Bond, Draggle-Tail Utils, Book of Dragons or FAUNA Engine; those mods belong to their authors. [MixinSquared](https://github.com/Bawnorton/MixinSquared) by Bawnorton is MIT licensed and ships inside the jar with its licence.

The pixel art code in `branding/src/` is shared with Dragon's Edge. The pixel fonts in `branding/src/fonts/` (Jersey 10, Tiny5, Silkscreen and Monocraft) are under the SIL Open Font Licence, included next to them.
