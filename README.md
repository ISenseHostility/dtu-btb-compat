# Draggle-Tail Utils x Beyond the Bond Compat

A small NeoForge 1.21.1 mod that lets [Draggle-Tail Utils](https://www.curseforge.com/minecraft/mc-mods/draggle-tail-utils) and [Book of Dragons: Beyond the Bond](https://www.curseforge.com/minecraft/mc-mods/beyond-the-bond) run together. Without it, the game crashes at startup when both are installed.

Made for the [Dragon's Edge](https://www.curseforge.com/minecraft/modpacks/dragons-edge-riders-of-berk) modpack, but it works in any pack with both mods.

## The problem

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

## What this mod does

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
- Beyond the Bond's handler is no longer the one it knows (see [Updating](#updating)). Rather than guess, it leaves the handler alone and logs an error asking for a newer version of this mod.

Its log lines are under `DTU x BtB Compat`. Report problems on the [issue tracker](https://github.com/ISenseHostility/dtu-btb-compat/issues).

## Tested with

- Minecraft 1.21.1, NeoForge 21.1.268
- Beyond the Bond 0.1.4
- Draggle-Tail Utils 2.4.1
- Book of Dragons 1.4.2, FAUNA Engine 1.3

Tested on a dedicated server with these mods alone and in the full Dragon's Edge pack. The mixin output was checked to confirm that `travelTimed` calls Draggle-Tail Utils' redirect and then this mod's check.

## Other Minecraft versions

Only Minecraft 1.21.1 on NeoForge needs this mod.

- **1.20.1 (Forge):** both mods have 1.20.1 versions, and they already work together there. On 1.20.1, Beyond the Bond does not redirect the call. It changes the value `isQteActive()` returns while `travelTimed` runs, and that chains with Draggle-Tail Utils' redirect. Tested with Beyond the Bond 0.1.4, Draggle-Tail Utils 2.4.1, Book of Dragons 1.4.2 and FAUNA Engine 1.3 on Forge 47.4.32: the server starts, and both mods' changes are in `FaunaBase`.
- **26.x:** neither mod has a 26.x version yet, nor do Book of Dragons and FAUNA Engine. Once both mods are out for it, it is worth checking whether they conflict there.

## Installing

Put the jar in the `mods` folder on the client and the server. MixinSquared is included in the jar, so nothing else is needed.

## Building

Needs Java 21.

```bash
./gradlew build
```

The jar is written to `build/libs/`. The first build downloads Minecraft and NeoForge, which takes a few minutes. Beyond the Bond, Book of Dragons and FAUNA Engine are fetched from CurseForge through [CurseMaven](https://www.cursemaven.com) for compiling only. They are not included in the jar.

## Updating

When Beyond the Bond or Draggle-Tail Utils updates:

1. Start the game or a server with both, and look for `DTU x BtB Compat` in the log.
2. If it reports that the two no longer conflict, the compat mod is not needed any more.
3. If it reports that Beyond the Bond's redirect is not the one it knows, compare the new `btb$keepFlying` handler (in `RiderMixin`) with `KNOWN_BTB_HANDLER` in [`ConflictCheck.java`](src/main/java/dev/dragonsedge/dtubtbcompat/ConflictCheck.java). Then update the list and the check in [`TravelTimedMixin.java`](src/main/java/dev/dragonsedge/dtubtbcompat/mixin/TravelTimedMixin.java) so they match, and bump `mod_version` in `gradle.properties`.

## License

MIT, see [LICENSE](LICENSE). This mod contains no code from Beyond the Bond, Draggle-Tail Utils, Book of Dragons or FAUNA Engine; those mods belong to their authors. [MixinSquared](https://github.com/Bawnorton/MixinSquared) by Bawnorton is MIT licensed and ships inside the jar with its license.
