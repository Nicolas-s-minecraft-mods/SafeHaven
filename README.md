# SafeHaven

<img src="docs/safehaven_logo.png" alt="Logo of SafeHaven" width="128">

NeoForge mod: more functions for the beacon (no hostile spawns, loaded chunks) and an API for other mods.

[![Build](https://img.shields.io/github/actions/workflow/status/Nicolas-s-minecraft-mods/SafeHaven/build.yml?branch=develop&label=build)](https://github.com/Nicolas-s-minecraft-mods/SafeHaven/actions/workflows/build.yml)
[![CurseForge](https://img.shields.io/curseforge/dt/1825641?logo=curseforge&label=curseforge)](https://www.curseforge.com/projects/1825641)
![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62B47A)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1-E68C37)
[![License: MIT](https://img.shields.io/github/license/Nicolas-s-minecraft-mods/SafeHaven)](LICENSE)

## Features

A beacon can have one function of the mod at a time. The functions are beacon powers: the beacon screen shows them in "Primary Power" and "Secondary Power", after the vanilla powers. The player selects the powers and clicks "Done", with no payment. The row of the payment items shows the consumables and the stock slot, with the stock, the cost and the state. All the parts are inside the beacon screen, so item list mods such as JEI and sort buttons do not cover them.

- **Selection rule**: the functions of the mod are beacon powers. A beacon has one primary power and, at pyramid level 4, one secondary power, as in vanilla. The functions of SafeHaven are primary powers. Thus a beacon with "no hostile spawns" has no Speed, Haste, Resistance, Jump Boost or Strength. Regeneration stays available as the secondary power. A beacon has one function of a mod at a time.
- **Consumable**: a beacon is on only with a stock of the consumable. The consumable is amethyst shard, prismarine crystals or nether quartz. One stack lasts 10 game days. With no stock, the beacon is off: no beam, no vanilla powers, no function and no dome.
- **Hoppers**: a hopper fills the stock from all the sides of the beacon. A comparator gives a signal from the level of the stock.
- **One area**: the functions, the vanilla powers and the dome use one area. The area is a vertical column from the bottom to the top of the world. Its radius is 20, 38, 57 or 75 blocks for the pyramid levels 1 to 4.
- **Stronger vanilla powers**: each vanilla power of a beacon that is on gets one more level. For example, Speed I becomes Speed II.
- **No hostile spawns**: no hostile mob spawns in the area. An option also stops the monster spawners and the trial spawners. Patrols, raids and the spawns that a player starts are not stopped.
- **Loaded chunks**: the beacon keeps the chunks of its area loaded. The server has a limit for all the beacons (512 chunks) and a limit for each player (256 chunks). Under a limit, the beacon that started first has priority. An operator can change the limit of the server with the command `/safehaven chunks limit <chunks>`.
- **Energy dome**: a beacon that is on shows its area as a light energy dome. Near the beacon, a faint vertical veil, a ring of light on the ground and particles show the edge. From far, a flat cupola floats high above the area. Its bright arc shows the area in the sky, also out of the render distance. Out of the render distance, a thin beam with the color of the beacon beam also shows.
- **Low stock**: with less than one game day of stock, the beacon warns the players in its area.

The radii, the limits, the level bonus, the cost and the distance of the far domes are server options. The client options set the dome and the warning. The game is in English and in French.

The full rules are in [docs/design.md](docs/design.md).

## API

Other mods can register their own beacon functions, as primary or secondary powers with a minimum pyramid level. They can ask if a position is in the area of an active beacon. They also get an event when a function starts or stops. The dependency and examples are in [docs/api.md](docs/api.md).

## Contribute

Read [CONTRIBUTING.md](CONTRIBUTING.md) for the workflow, the build, the tests and the versions.

## License

[MIT](LICENSE)
