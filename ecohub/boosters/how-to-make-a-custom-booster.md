---
title: "How to Make a Booster"
sidebar_position: 1
---

A **booster** is a buyable reward that, once activated, applies an effect to every online player for a set **duration**, such as a sell multiplier or a resource boost. Each booster is one config file, and the file name is its **ID**. This page covers making one from scratch.

## Quick start

1. Open the `/boosters/` folder in the plugin's data directory.
2. Copy the bundled `_example.yml` to a new file, e.g. `sell_multiplier_1_5x.yml`. **The file name becomes the booster's ID.**
3. Edit the `name`, `duration`, and `effects` to taste (see the sections below).
4. Run `/boosters reload` in-game to load the change.
5. Give it to yourself with `/boosters give <you> sell_multiplier_1_5x`, then open `/boosters`; the booster should appear in the menu, ready to activate.

:::tip
`_example.yml` is included as a reference and is **never loaded**, so copy or rename it to make a real booster. You can also organise boosters into subfolders inside `boosters/`, and they'll still load.
:::

## Naming and IDs

The **file name (without `.yml`) is the booster's ID**. So `sell_multiplier_1_5x.yml` has the ID `sell_multiplier_1_5x`.

That ID is what you use in commands (`/boosters give <player> sell_multiplier_1_5x`), in [placeholders](placeholderapi), and in the `is_booster_active` condition. Boosters are not items: players own a stored count of each booster, shown in the `/boosters` menu.

:::warning ID rules
IDs may only contain **lowercase letters, numbers, and underscores** (`a-z`, `0-9`, `_`). No spaces, capitals, or hyphens, or the booster will not load.
:::

## The structure of a booster

A config has four logical parts, top to bottom:

| Part | What it controls |
| --- | --- |
| **Info** | The name, duration, category, merge behaviour, disabled worlds, and expiry warnings. |
| **Bossbar** | The optional on-screen timer. |
| **Effects** | Who can activate it, what runs on activation, increment, queue, and expiry, and what runs while active. |
| **GUI** | How the booster looks and where it sits in the `/boosters` menu. |

The rest of this page covers each part in detail. Here's a complete example with everything in place:

```yaml
# === Info: identity and duration ===
name: "1.5x Sell Multiplier" # The display name of the booster.
duration: 72000 # The duration in ticks, where 20 ticks is 1 second, so 72000 is 1 hour.
category: "sell_multipliers" # Optional. Boosters in the same category queue instead of running together.
merge-tag: "sell_multiplier_1_5x" # Optional. Boosters with matching tags merge to extend the duration instead of stacking.
disabled-in-worlds: [] # Optional. Worlds where this booster has no effect and its bossbar, messages and sounds are hidden.
expiry-warning: true # Optional. Set to false to send no expiry warnings for this booster. Defaults to true.

# === Bossbar: optional on-screen timer ===
bossbar:
  enabled: true # Whether to show the bossbar for this booster. Defaults to false if omitted.
  name: "&a1.5x Sell Multiplier &7(%time_remaining%)" # Defaults to the booster name if omitted.
  color: GREEN # One of PINK, BLUE, RED, GREEN, YELLOW, PURPLE, or WHITE. Defaults to WHITE.
  style: SOLID # One of SOLID, SEGMENTED_6, SEGMENTED_10, SEGMENTED_12, or SEGMENTED_20. Defaults to SOLID.

# === Effects: lifecycle messages and the active functionality ===
activation-conditions: [] # Conditions the activating player must meet. An empty list means anyone can activate it.
activation-effects: # Run when the booster is activated, once for every online player.
  - id: send_message
    args:
      messages:
        - " %activator%&f has activated a &a1.5x Sell Multiplier Booster&f!"
increment-effects: [] # Run when an active booster's duration is extended.
queue-effects: [] # Run when the booster is queued behind an active one in its category.
queue-increment-effects: [] # Run when a queued booster's duration is extended.
expiry-effects: [] # Run when the booster ends.
global-activation-effects: # Run once when the booster is activated, not once per player.
  - id: run_command
    args:
      command: "broadcast A 1.5x Sell Multiplier Booster is now active!"
global-increment-effects: [] # Run once when the duration is extended, not once per player.
global-queue-effects: [] # Run once when the booster is queued, not once per player.
global-queue-increment-effects: [] # Run once when a queued booster is extended, not once per player.
global-expiry-effects: [] # Run once when the booster ends, not once per player.
effects: # Run for the whole duration. This is the booster's functionality.
  - id: sell_multiplier
    args:
      multiplier: 1.5
conditions: [] # Conditions required for the effects to apply. An empty list means always.

# === GUI: how it appears in /boosters ===
gui:
  item: player_head texture:eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTM0YjI3YmZjYzhmOWI5NjQ1OTRiNjE4YjExNDZhZjY5ZGUyNzhjZTVlMmUzMDEyY2I0NzFhOWEzY2YzODcxIn19fQ== # The GUI item, from the Item Lookup System.
  name: "&d1.5x Sell Multiplier" # The name shown in the GUI.
  lore:
    - "&fGives everyone online a 1.5x Sell Multiplier"
    - "&fYou have: &a%amount%"
  position:
    page: 1 # The menu page to show it on.
    row: 2 # The row, from 1 to 6.
    column: 2 # The column, from 1 to 9.
```

### Info

The top-level fields that identify the booster and control how long it lasts.

```yaml
name: "1.5x Sell Multiplier" # The display name of the booster.
duration: 72000 # The duration in ticks, where 20 ticks is 1 second, so 72000 is 1 hour.
category: "sell_multipliers" # Optional. Boosters in the same category queue instead of running together.
merge-tag: "sell_multiplier_1_5x" # Optional. Boosters with matching tags merge to extend the duration instead of stacking.
disabled-in-worlds: [] # Optional. Worlds where this booster has no effect and its bossbar, messages and sounds are hidden.
expiry-warning: true # Optional. Set to false to send no expiry warnings for this booster. Defaults to true.
```

### Bossbar

An optional on-screen timer whose progress tracks the remaining duration and updates when the booster is incremented.

```yaml
bossbar:
  enabled: true # Whether to show the bossbar for this booster. Defaults to false if omitted.
  name: "&a1.5x Sell Multiplier &7(%time_remaining%)" # Defaults to the booster name if omitted.
  color: GREEN # One of PINK, BLUE, RED, GREEN, YELLOW, PURPLE, or WHITE. Defaults to WHITE.
  style: SOLID # One of SOLID, SEGMENTED_6, SEGMENTED_10, SEGMENTED_12, or SEGMENTED_20. Defaults to SOLID.
```

### Effects

The lifecycle blocks run effects at each point in the booster's life; the `effects` block is what the booster does while it is active, gated by `conditions`. `activation-conditions` are checked against the player who activates the booster: if they are not met, activation is refused and the booster is not used up.

```yaml
# %activator% is the player who activated the booster, and %player% is each player receiving the effect.
activation-conditions: [] # Conditions the activating player must meet. An empty list means anyone can activate it.
activation-effects: # Run when the booster is activated.
  - id: send_message
    args:
      messages:
        - " %activator%&f has activated a &a1.5x Sell Multiplier Booster&f!"
increment-effects: [] # Run when an active booster's duration is extended.
queue-effects: [] # Run when the booster is queued behind an active one in its category.
queue-increment-effects: [] # Run when a queued booster's duration is extended.
expiry-effects: [] # Run when the booster ends.

# Every lifecycle block above has a global- counterpart that runs a single time rather than once per online player.
# Use them for console commands, which would otherwise run once for every player online.
# No player is attached, so %player% is empty and player-specific effects such as send_message and give_item do not run.
global-activation-effects: # Run once when the booster is activated.
  - id: run_command
    args:
      command: "broadcast A 1.5x Sell Multiplier Booster is now active!"
global-increment-effects: [] # Run once when an active booster's duration is extended.
global-queue-effects: [] # Run once when the booster is queued.
global-queue-increment-effects: [] # Run once when a queued booster's duration is extended.
global-expiry-effects: [] # Run once when the booster ends.

effects: # Run for the whole duration. This is the booster's functionality.
  - id: sell_multiplier
    args:
      multiplier: 1.5
conditions: [] # Conditions required for the effects to apply. An empty list means always.
```

:::danger Effects are their own system
Effects, conditions, filters, mutators, triggers, and chains are a shared eco system, not specific to Boosters, with hundreds of options. They are **not** documented here, so see the dedicated guides:

- [Configuring an Effect](https://hub.auxilor.io/wiki/libreforge/configuring-an-effect) is the full effect, trigger, and condition reference.
- [Configuring an Effect Chain](https://hub.auxilor.io/wiki/libreforge/configuring-a-chain) strings multiple effects under one trigger for advanced boosters.
:::

### GUI

How the booster is rendered in the `/boosters` menu and where it sits.

```yaml
gui:
  item: player_head texture:eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTM0YjI3YmZjYzhmOWI5NjQ1OTRiNjE4YjExNDZhZjY5ZGUyNzhjZTVlMmUzMDEyY2I0NzFhOWEzY2YzODcxIn19fQ== # The GUI item, from the Item Lookup System.
  name: "&d1.5x Sell Multiplier" # The name shown in the GUI.
  lore: # The lore lines shown in the GUI, where %amount% is how many the player owns.
    - "&fGives everyone online a"
    - "&a1.5x Sell Multiplier"
    - "&fDuration: &a1 Hour"
    - "&fYou have: &a%amount%"
    - "&e&oClick to activate!"
  position:
    page: 1 # The menu page to show it on. Pages are created up to the highest page any booster uses.
    row: 2 # The row, from 1 to 6.
    column: 2 # The column, from 1 to 9.
```

## Internal placeholders

These placeholders are provided by Boosters and can be used in this booster's messages, lore, and bossbar:

| Placeholder | Value |
| --- | --- |
| `%amount%` | How many of this booster the player owns, for use in GUI lore. |
| `%activator%` | The player who activated the booster, for use in messages. |
| `%time%` | The time the booster is activated or incremented for. |
| `%time_remaining%` | The time left on the booster, for use in the bossbar. |

:::tip Troubleshooting
- **Booster not showing in the GUI?** Check the `gui.position` `page`, `row`, and `column` are within range and not colliding with the config mask, then run `/boosters reload`. Pages are created automatically up to the highest `page` any booster uses.
- **Changes not taking effect?** You did not reload; run `/boosters reload` after editing any booster file.
- **Two boosters of the same type run at once?** Give them the same `category` so one queues behind the other.
- **Activating just extends an existing booster?** That is `merge-tag` working; give them different tags to run separately.
- **No bossbar?** Set `bossbar.enabled: true`. It defaults to false when omitted.
- **Activation refused?** The player does not meet the booster's `activation-conditions`.
:::

<hr/>

## Where to go next

- **Community configs:** browse user-created boosters on [lrcdb](https://lrcdb.auxilor.io/).
- **Effects reference:** the [Configuring an Effect](https://hub.auxilor.io/wiki/libreforge/configuring-an-effect) guide for everything the effects blocks can do.
- **Commands:** [Commands and Permissions](commands-and-permissions) for giving, activating, and cancelling boosters.
- **Defaults:** the shipped boosters live [here](https://github.com/Auxilor/Boosters/tree/master/eco-core/core-plugin/src/main/resources/boosters).