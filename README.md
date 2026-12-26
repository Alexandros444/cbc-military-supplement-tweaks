# CBC Military Supplement Tweaks

An unofficial addon for **CBC Military Supplement** (Create Big Cannons) on Minecraft 1.21.1 / NeoForge.
It adds in-game settings for depth charges, stops shells from bouncing, and lets shells travel and explode under water.

## Settings

Load a world, then open **Mods → CBC Military Supplement Tweaks → Config**.
It is the same settings screen Create uses. The file is `config/cbcms_tweaks-server.toml`.

| Setting | Default | What it does |
|---|---|---|
| `depthChargeLifetime` | `240` ticks (12 s) | How long a depth charge exists. It disappears without exploding when this runs out, so set it longer than your fuze. |
| `depthChargeSinkSpeed` | `1.2` blocks/s | How fast a depth charge sinks in water. |
| `shellsCanBounce` | `false` | If shells can bounce off blocks and water. |
| `fluidDragCoefficient` | `0.3` | How strongly water slows shells: the part of their speed they lose per tick. Lower values let them travel further. |
| `underwaterLifetimeBonus` | `20` ticks (1 s) | How much longer a dual cannon shell can exist because of time spent in water. Low values are better for performance. |
| `underwaterExplosionDamage` | `1.0` | Block damage of shells that explode under water, compared to air. `2` doubles the explosion power, `0` turns this off. Maximum `5`. |

The depth charge defaults match the original behaviour. Changes also apply to charges already in the water.

### About bouncing

Create Big Cannons has its own `projectilesCanBounce` setting, but shells built on the shaolib library,
including Military Supplement's dual cannon shells, ignore it. With `shellsCanBounce` off, neither kind bounces.
With it on, each mod's own rules apply, including `projectilesCanBounce`.
Bouncing bombs always skip on water.

### About shells in water

Shells built on the shaolib library, including Military Supplement's dual cannon shells, used to stop dead at the
water surface. Now they enter the water, slow down, and sink, so they can hit ships below the waterline.
The default of `0.3` matches Create Big Cannons' own shells, and the setting applies to those too.

### About explosions under water

Water normally absorbs explosions, and Sable skips ship blocks that are in water, so ships took no explosion damage
below the waterline. With `underwaterExplosionDamage` above `0`, shell explosions pass through water and damage
ships and blocks there. The water itself stays. Torpedoes and depth charges are not changed.

## Installation

Download the jar from [Releases](https://github.com/Alexandros444/cbc-military-supplement-tweaks/releases)
and put it in your `mods` folder. In multiplayer, the server and every player need it.

| Requires | Version |
|---|---|
| NeoForge | 21.1.228 or newer (1.21.1) |
| Create | 6.0.10 or newer |
| Create Big Cannons | 5.11.7 or newer |
| CBC Military Supplement | 3.0.7 (tested) |
| shaolib and shaolib_munitions | 0.1.3 or newer |

The addon patches internal code of these mods, so an update to one of them may need an update here.

## Building

Windows, with JDK 21 or newer. The script compiles against the mods in an existing instance:

```powershell
.\build.ps1 -Mods "path\to\instance\mods"
```

The jar is written to `build\`.

## License

[MIT](LICENSE). Not affiliated with the authors of Create, Create Big Cannons, CBC Military Supplement or shaolib.
