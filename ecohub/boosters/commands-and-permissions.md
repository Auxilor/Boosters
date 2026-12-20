---
title: "Commands and Permissions"
sidebar_position: 3
---

Every Boosters command and the permission node it requires. `/boost` is an alias of `/boosters`. Players have `boosters.command.boosters` (open the menu) and `boosters.command.bossbar` (toggle the bossbar) by default; every other permission defaults to operators, so you can grant those admin actions selectively.

| Command                                                                     | Description                                              | Permission                  |
|-----------------------------------------------------------------------------|----------------------------------------------------------|-----------------------------|
| `/boosters`                                                                 | Opens the boosters menu. Players only, not console.       | `boosters.command.boosters` |
| `/boosters activate <booster>`                                              | Activate a booster. A player uses up one booster they own and must meet its `activation-conditions`. From console, the booster activates without using one up. | `boosters.command.activate` |
| `/boosters bossbar`                                                         | Toggles the bossbar visibility on/off for the player     | `boosters.command.bossbar`  |
| `/boosters cancel <booster/category> <booster_id/category_id> [silent]` or `/boosters cancel all [silent]` | Cancel active boosters. `silent` skips the expiry effects. | `boosters.command.cancel`   |
| `/boosters give <player> <booster> [amount]`                                | Give a player a booster                                  | `boosters.command.give`     |
| `/boosters queue <category_id>`                                             | Shows the current booster queue for the category         | `boosters.command.queue`    |
| `/boosters reload`                                                          | Reload the plugin                                        | `boosters.command.reload`   |

`boosters.command.*` grants every command permission, and `boosters.*` grants every Boosters permission.

<hr/>

## Where to go next

- **Build a booster:** [How to Make a Booster](how-to-make-a-custom-booster) to create boosters to give and activate.
- **Plugin config:** [Plugin Config](plugin-config) for the GUI and sound settings.
