# Home Plugin - Remake of the DonutSMP one

A Remake of the DonutSMP Home System with GUI and SQLite database.

## Features

![Home System GUI](https://i.imgur.com/X7X1Dil.png)

- Set, delete, and teleport to homes
- Intuitive GUI interface
- Permission-based home limits
- Multi-world support
- Teams are not supported YET

## Commands

| Command | Description |
|---------|-------------|
| `/sethome [name]` | Set a home at your location |
| `/home [name]` | Teleport to a home |
| `/delhome <name>` | Delete a home |
| `/homegui` | Open the home GUI |

## Permissions

| Permission | Description | Default |
|-------------|-------------|---------|
| `homesystem.create` | Create homes | true |
| `homesystem.delete` | Delete homes | true |
| `homesystem.tp` | Teleport to homes | true |
| `homesystem.limit.5` | Up to 5 homes | false |

## Home Limits

- **Free Users**: 2 homes
- **Premium Users** (with `homesystem.limit.5`): 5 homes

## GUI

The GUI always shows 5 home slots:
- **Blue Bed**: Your home (click to teleport)
- **Lapis Lazuli**: Delete home
- **Red Dye**: Create new home (available slots only)
- **Gray Dye**: Locked slots (limit reached)

### Teleport Mechanics

- 5-second countdown before teleport
- Cannot move during countdown (cancels teleport)
- Can look around and place/break blocks
- Teleports after countdown completes

## Installation

1. Take the `.jar` file, which is found in the target folder
2. Place the file in the `plugins/` folder
3. Restart server
4. Configure permissions as needed

## Planned Features

- Team System (ready for implementation)

## License

Developed by N1yshi
