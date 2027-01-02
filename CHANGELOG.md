# Changelog

## 1.2.0

- **Draggle-Tail Utils' chests have their loot.** Some of its loot tables did not load, so the game treated them as empty. They are now corrected while the game loads them:
  - On NeoForge 1.21.1, 12 tables. They fill the treasure and supply chests in dragon hunter camps, outposts and ships, and the race track rewards. Most were still written for Minecraft 1.20.1.
  - On Forge 1.20.1, 3 tables: dragon eggs in the best treasure chests, unfertilized eggs in the meat chests, and the extra drops of a Hideous Zippleback.
- **Dragon eggs in treasure chests.** Draggle-Tail Utils lists eggs that Book of Dragons does not have. With Beyond the Bond installed, its eggs take their place, and they hatch. Without it, there are no eggs.

The unfertilized eggs do not exist in Draggle-Tail Utils 2.4.1, so they are left out and the rest of the chest is filled.

Chances and amounts are the ones Draggle-Tail Utils sets. A table that is already right, such as one a datapack replaces, is not changed. Chests that were already opened stay as they are.

Tested with Beyond the Bond 0.1.4, Draggle-Tail Utils 2.4.1, Book of Dragons 1.4.2 and FAUNA Engine 1.3 on NeoForge 21.1.269 and Forge 47.4.32.

## 1.1.1 for Forge 1.20.1

- **A clear message with Book of Dragons 1.4.3.** Beyond the Bond 0.1.4 and Draggle-Tail Utils 2.4.1 do not work with Book of Dragons 1.4.3 or FAUNA Engine 1.4 yet, but both let you install them, and the game then crashes while loading. With this version, Forge says that this mod only supports Book of Dragons below 1.4.3 and FAUNA Engine below 1.4. Go back to Book of Dragons 1.4.2 and FAUNA Engine 1.3.

Only for Forge 1.20.1. It is the same change NeoForge got in its 1.1.1, and nothing else has changed since 1.1.0. A later version will take the limit out when both mods support Book of Dragons 1.4.3.

Tested with Beyond the Bond 0.1.4, Draggle-Tail Utils 2.4.1, Book of Dragons 1.4.2 and FAUNA Engine 1.3 on Forge 47.4.32.

## 1.1.1

- **A clear message with Book of Dragons 1.4.3.** Beyond the Bond 0.1.4 and Draggle-Tail Utils 2.4.1 do not work with Book of Dragons 1.4.3 or FAUNA Engine 1.4 yet, but both let you install them, and the game then crashes while loading. With this version, NeoForge says which mods do not fit and which versions to go back to: Book of Dragons 1.4.2 and FAUNA Engine 1.3.

Only for NeoForge 1.21.1. Nothing else has changed since 1.1.0. A later version will take the limit out when both mods support Book of Dragons 1.4.3.

Tested with Beyond the Bond 0.1.4, Draggle-Tail Utils 2.4.1, Book of Dragons 1.4.2 and FAUNA Engine 1.3 on NeoForge 21.1.268.

## 1.1.0 for Forge 1.20.1

The first version for Minecraft 1.20.1. The two mods already start together there, so it has no crash fix. It has the three smaller fixes from the NeoForge version:

- **No more freeze when a Dragon Eye looks for a lair.** Only the lair's size is read, not the whole lair.
- **Dragon eggs from chests hatch in survival.** They get a wild dragon's traits when a player sets them down.
- **The Prowess lesson works.** While that lesson runs, the attack key bites. When it ends, the key breathes fire again.

The advancement trigger `dtu_btb_compat:dragon_bond` is only in the NeoForge version. Nothing else has to be installed.

Tested with Beyond the Bond 0.1.4, Draggle-Tail Utils 2.4.1, Book of Dragons 1.4.2 and FAUNA Engine 1.3 on Forge 47.4.32.

## 1.1.0

For players:

- **No more freeze when a Dragon Eye looks for a lair.** The game used to load the whole lair, two million blocks, just to learn how big it is. Now only its size is read. Building a lair in the world is also faster.
- **Dragon eggs from chests hatch in survival.** Beyond the Bond's eggs only carry a young dragon when a dragon laid them, so an egg from a loot table stayed an egg. It now gets a wild dragon's traits when a player sets it down, as it already did in creative mode.
- **The Prowess lesson works.** It counts bites made while riding, but with Book of Dragons 1.4.2 the attack key only breathes fire. While that lesson runs, the attack key bites. When it ends, the key breathes fire again.

For datapacks and modpacks:

- A new advancement trigger, `dtu_btb_compat:dragon_bond`, reports games, baths, barrel rolls, lessons, raised stats and hatched eggs. The README lists its conditions.

These parts are separate from the crash fix. If an update to a mod changes the code one of them hooks into, that part switches itself off and the game still starts.

Tested with Beyond the Bond 0.1.4, Draggle-Tail Utils 2.4.1, Book of Dragons 1.4.2 and FAUNA Engine 1.3 on NeoForge 21.1.268.

## 1.0.0

First release.

- Lets Draggle-Tail Utils and Book of Dragons: Beyond the Bond run together on Minecraft 1.21.1 (NeoForge). Without it, the game crashes while loading with `Critical injection failure: Redirector btb$keepFlying ... failed injection check`.
- Both mods' flight changes work: Draggle-Tail Utils' handling of ridden dragons caught in its nets, and Beyond the Bond's flight QTE.
- Does nothing unless both mods are installed and still conflict. It logs why under `DTU x BtB Compat`, including when an update to either mod has made it unnecessary.
- If Beyond the Bond changes the code this mod relies on, it does not guess. It leaves Beyond the Bond alone and logs an error asking for a newer version.
- MixinSquared 0.3.9 is included in the jar, so there is nothing else to install.
- Install on the client and the server.

Tested with Beyond the Bond 0.1.4, Draggle-Tail Utils 2.4.1, Book of Dragons 1.4.2 and FAUNA Engine 1.3 on NeoForge 21.1.268.
