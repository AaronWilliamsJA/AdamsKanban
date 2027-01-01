# AdamsKanban

Bring your server's plans into the Minecraft world. AdamsKanban is an in-game Kanban board that shows your team what's planned, what's underway and what's finished.

## Features

- **In-world board:** a large three-column display made from Minecraft text displays. No mods or resource packs needed.
- **Chest-style menu:** move tasks between columns with a click.
- **Saved tasks:** tasks are kept in `tasks.yml` and survive restarts.
- **Configurable:** change the title, column names, colors, size and card details.

## Setup

1. Put the JAR in your server's `plugins` folder and restart the server.
2. Open `plugins/AdamsKanban/config.yml` and set `server-name`.
3. In game, run `/kanban reload`.
4. Stand where you want the board, face it, and run `/kanban setboard`.
5. Add your first task: `/kanban add Build the spawn market`
6. Run `/kanban` to open the menu.

No board appears until you run `/kanban setboard`. The bottom of the board is at your feet and its front faces you, so leave about 10 blocks of open space above and across.

## Commands

| Command | What it does |
| --- | --- |
| `/kanban` | Open the task menu |
| `/kanban add <title>` | Create a task in the first column |
| `/kanban setboard` | Place or move the board to where you stand |
| `/kanban setboard <x> <y> <z> <NORTH\|SOUTH\|EAST\|WEST>` | Place the board at exact coordinates |
| `/kanban removeboard` | Remove the board (your tasks are kept) |
| `/kanban reload` | Apply changes made to the files |

Aliases: `/kb`, `/board`. All commands need OP or the `kanban.admin` permission.

## Using the menu

| Click | Action |
| --- | --- |
| Left-click | Move the task forward |
| Right-click | Move the task back |
| Shift+click | Delete the task (can be turned off) |

The menu shows the first 10 tasks in each column, so clear out finished tasks now and then.

## Configuration

Edit `plugins/AdamsKanban/config.yml`, save, then run `/kanban reload`. Every setting is explained in the file itself.

| Setting | Default | What it changes |
| --- | --- | --- |
| `server-name` | `My Server` | Your server's name, used wherever `{server}` appears |
| `board.title` | `{server} — KANBAN BOARD` | Text at the top of the board |
| `board.title-color` | `gold` | Title color |
| `board.show-totals` | `true` | Show the task counts under the title |
| `board.scale` | `1.0` | Board size, from 0.5 to 2.0 |
| `board.column-spacing` | `3.2` | Distance between columns, from 2.0 to 6.0 |
| `board.column-width` | `130` | Column width before text wraps, from 60 to 240 |
| `board.max-cards-per-column` | `7` | Cards shown per column, from 1 to 20 |
| `board.show-assignee` | `true` | Show who created each task |
| `board.show-task-id` | `true` | Show task IDs |
| `board.empty-text` | `No tasks yet` | Text for an empty column |
| `board.header-background` | `#16171C` | Header background color |
| `board.column-background` | `#1E2028` | Column background color |
| `board.background-opacity` | `230` | 0 is transparent, 255 is solid |
| `columns.<column>.name` | | Column name: `todo`, `in-progress` or `done` |
| `columns.<column>.color` | | Column color |
| `menu.title` | `{server} - Kanban` | Menu title |
| `menu.sounds` | `true` | Play sounds in the menu |
| `menu.allow-delete` | `true` | Allow Shift+click to delete tasks |

Colors can be a name such as `gold` or a hex code in quotes such as `"#FFAA00"`.

The position settings (`placed`, `world`, `x`, `y`, `z`, `facing`) are filled in by `/kanban setboard`.

## Compatibility

Built against the Paper API for Minecraft 1.20.4. Needs Paper and Java 17 or newer.
Tested on Paper 26.3. Other versions have not been tested.

## License and credits

Made by **AaronOfficial**.

You may use, change and share this plugin for free, as long as you keep the credit to AaronOfficial and include the license with any copy or modified version. You may not sell it.

Licensed under MIT with the Commons Clause. See `LICENSE.txt` (also inside the JAR) for the full terms.
