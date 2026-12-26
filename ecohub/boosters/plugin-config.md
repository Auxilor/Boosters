---
title: "Plugin Config"
sidebar_position: 4
---

The plugin-wide settings live in `config.yml` in the Boosters data folder (`/plugins/Boosters/config.yml`). It controls storage, the `/boosters` GUI layout, and the sounds played on booster events. Edit it, then run `/boosters reload` to apply changes.

:::warning
Changing `use-local-storage` switches where booster data is read from, so re-log after reloading to make sure the player data you see is current.
:::

:::info Networks
On a network where servers share eco storage, set `booster-authority: true` on exactly one server and `false` on the others. The authority server expires boosters, runs expiry effects and activates queued boosters. The other servers show active boosters and pick up changes from other servers within about 5 seconds. Expiry effects that target online players only reach players on the authority server.
:::

## Default config.yml

```yaml
# Force Boosters to save to local storage even when eco uses a database.
# This disables cross-server sync, so leave it false on networks.
use-local-storage: false

# On a network that shares eco storage, set this to true on exactly one server.
# That server expires boosters, runs expiry effects and activates queued boosters.
# The other servers show boosters and refresh them from storage every few seconds.
booster-authority: true

# Warn players before active boosters expire. Each value is the ticks remaining at which to warn, where 20 ticks is 1 second.
# A warning fires once as the remaining time crosses each threshold.
# The message lives in your language file (expiry-warning) and supports %booster% and %time% (HH:MM:SS).
# Boosters opt out with "expiry-warning: false".
expiry-warning-intervals:
  - 1200 # 60 seconds remaining.
  - 600 # 30 seconds remaining.
  - 200 # 10 seconds remaining.

# Set to true to send expiry warnings in the action bar, or false to send them in chat.
expiry-warning-action-bar: false

gui:
  title: Boosters (%page%/%max_page%) # Supports %page% and %max_page% placeholders.

  # Sound played when the page turns.
  sound:
    enabled: true
    sound: ui.button.click
    pitch: 1.0
    volume: 1.0

  # Navigation options. The inactive item shows on the first or last page, or the button is hidden when no inactive item is set.
  forwards-arrow:
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fNext Page"
      inactive: "&7Next Page"
    row: 3 # The row, from 1 to 6.
    column: 6 # The column, from 1 to 9.
    locations: [ ] # Optional. A list of row and column slots. If set, the button shows in each of them instead of row and column.
  backwards-arrow:
    item:
      active: arrow
      inactive: gray_dye
    name:
      active: "&fPrevious Page"
      inactive: "&7Previous Page"
    row: 3
    column: 4
    locations: [ ] # Optional. A list of row and column slots. If set, the button shows in each of them instead of row and column.

  mask: # The background filler items, drawn behind boosters on every page.
    items:
      - black_stained_glass_pane # The item used for masked slots.
    pattern: # A 1 is a masked slot, and a 0 is an open slot a booster can occupy.
      - "111111111"
      - "101101101"
      - "111111111"

  custom-slots: [] # Optional extra slots, shown on every page. See https://hub.auxilor.io/wiki/eco/pages.

sounds:
  activate: # Played when a booster is activated.
    enabled: true
    sound: ENTITY_PLAYER_LEVELUP # Any Bukkit sound name.
    volume: 2
    pitch: 0.9
    category: AMBIENT # The sound category whose volume slider applies.
  increment: # Played when an active booster's duration is extended.
    enabled: true
    sound: ENTITY_EXPERIENCE_ORB_PICKUP
    volume: 2
    pitch: 0.9
    category: AMBIENT
  expire: # Played when a booster ends.
    enabled: true
    sound: ENTITY_ITEM_BREAK
    volume: 2
    pitch: 0.9
    category: AMBIENT
  expiry-warning: # Played alongside each expiry warning.
    enabled: true
    sound: BLOCK_NOTE_BLOCK_PLING
    volume: 2
    pitch: 1.0
    category: AMBIENT
```

<hr/>

## Where to go next

- **Build a booster:** [How to Make a Booster](how-to-make-a-custom-booster) covers the per-booster config files.
- **Commands:** [Commands and Permissions](commands-and-permissions) for the reload and admin commands.