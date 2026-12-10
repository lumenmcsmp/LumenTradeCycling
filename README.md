# Lumen Trade Cycling

![Lumen Trade Cycling](docs/thumbnail.png)

**Report issues to:** https://github.com/lumenmcsmp/LumenTradeCycling/issues

Automatically rerolls a villager's trades until a chosen enchantment and level
shows up. A client-side Fabric mod for Minecraft 26.3 (Java 25).

> **Fork / improvement of [Trade Cycling](https://github.com/henkelmax/trade-cycling).**
> Trade Cycling lets you refresh a villager's trades for free, one click at a
> time. Lumen Trade Cycling builds on that: it drives Trade Cycling's reroll
> packet automatically and stops when the offer you want appears, so you no
> longer have to mash the cycle button and read every offer yourself.
> It does not bundle or copy Trade Cycling's code. It requires Trade Cycling
> to be installed and uses its network packet.

Same end goal as [LibrarianTradeFinder](https://github.com/Greeenman999/LibrarianTradeFinder),
but the reroll is done through Trade Cycling instead of the lectern
break/place trick.

> **Renamed from Trade Reroll Finder (TradeCyclingFinder) in 0.3.0.** New mod id
> `lumentradecycling`, package `dev.lumenmc.tradecycling`, jar `lumentradecycling-*.jar`.
> Remove the old `trade-cycling-finder` jar. The mod has no config file, so nothing
> to migrate; positions of the screen button saved under the old id are reset.

## What it adds over Trade Cycling

- Automatic repeated rerolling instead of one manual click per reroll
- Search for a specific enchantment, minimum level, and max emerald price
- In-trade-screen button and enchantment picker, plus `/lumentradecycling` commands
- Stops on a match with a chat message and sound, and on closing the screen
  or when the trader can no longer be cycled for free
- One reroll at a time: the next is sent only after the server answered the last,
  at least 250ms apart

## How it works

Trade Cycling adds a free, no-XP-cost way to regenerate an open merchant's
offers: it sends a `CycleTradesPacket` to the server, which calls
`villager.setOffers(null)` and regenerates the trade list (the same thing
its own in-GUI cycle button does, and what Easy Villagers used to do).

This mod is a thin client-side driver on top of that: while you have a
trade screen open, it repeatedly sends that same packet (only after the
previous one was answered, and at least 250ms later) and checks the returned offers for the
enchanted book you asked for. No lectern breaking, no axe durability loss,
no villager teleporting - just the vanilla trade GUI, rerolled as fast as
the server reasonably allows.

**Trade Cycling and [LumenUI](https://github.com/lumenmcsmp/LumenUI) (0.3.0 or newer) are hard dependencies** - install all three. Works for any
villager profession, not just librarians (whatever trade slot can hold the
enchanted book you're after).

## Usage

Chat can't be opened at all while a merchant screen is up, so the main way
in is a small button added to the top-left of the trade window:

- Click it while idle to open the enchantment picker - scroll/click an
  enchantment, set the level and max price (in emeralds) you want, hit
  "Start search". The screen closes and the reroll loop starts.
- Click it again while searching to stop immediately (it turns red/"X").

While searching, an action bar overlay shows the reroll count. On a match
you get a chat message, a level-up sound, and the search stops automatically
on the matching slot. If the trader has banked XP (so Trade Cycling can't
cycle it for free) or you close the trade screen, the search stops and
tells you why.

There are also client commands:

```
/lumentradecycling search <enchantment> [level] [maxPrice]
/lumentradecycling stop
/lumentradecycling status
```

`/lumentradecycling` (and the legacy `/traderollfinder`) alias to the same commands (`/lumentradecycling`
is the short form). Note these can't actually be typed while the trade
screen has focus - use the in-GUI button for that case.

## Changelog

### 0.3.1

- Fix: on a slow connection the wanted trade could be found and then replaced by a reroll that was already on its way.
- Stops with a message if the server does not have Trade Cycling or does not answer.

## Building

```
./gradlew build
```

Output jar lands in `build/libs/`. Requires Java 25 and network access on
first run (Loom needs to fetch Minecraft 26.3, Fabric API, and the Trade
Cycling jar from Modrinth's maven).

## Project layout

Single Fabric module (client environment only - no server-side code needed,
since Trade Cycling already provides the server logic):

- `LumenTradeCyclingMod` - client mod entrypoint; registers commands, the
  tick loop, and injects `RerollButton` into every opened `MerchantScreen`.
- `RerollFinder` - the actual search/reroll/match state machine (now with
  a time-based 250ms cooldown between reroll packets).
- `Commands` - `/lumentradecycling search|stop|status` using Brigadier + `ResourceArgument`
  for enchantment lookup.
- `HudUtils` - small chat/action-bar helpers.
- `mixin/AbstractContainerScreenAccessor` - exposes `leftPos`/`topPos` (both
  protected on vanilla `AbstractContainerScreen`) so `RerollButton` can
  position itself relative to the trade window, same trick Trade Cycling
  uses for its own cycle button.
- `gui/RerollButton` - the small in-trade-screen button; opens the picker
  or stops an active search.
- `gui/EnchantRerollScreen` - the enchantment/level/max-price picker,
  LibrarianTradeFinder-style but simplified to a single target at a time.
- `gui/EnchantmentSelectList` - scrollable, clickable list of every
  registered enchantment backing that screen.

## Credits and license

- [Trade Cycling](https://github.com/henkelmax/trade-cycling) by Max Henkel:
  the upstream project this mod extends, and a required dependency.
- [LibrarianTradeFinder](https://github.com/Greeenman999/LibrarianTradeFinder)
  by Greeenman999: inspiration for the enchantment search workflow.

Lumen Trade Cycling's own code is released under the [MIT License](LICENSE).
Trade Cycling is a separate project under its own terms.
