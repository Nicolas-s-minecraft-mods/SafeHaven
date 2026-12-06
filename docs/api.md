# SafeHaven API

The API lets another mod add functions to the beacon, and ask if a position is in the area of a beacon with a function. The API is the package `io.github.nicolasgoyon.safehaven.api`. The other packages of the mod are not the API: they can change in each version.

## Add the dependency

Each release publishes the jar, the sources jar and the Javadoc jar to GitHub Packages. GitHub Packages needs a GitHub token with the `read:packages` scope, also for a public package.

```groovy
repositories {
    maven {
        name = 'SafeHaven'
        url = uri('https://maven.pkg.github.com/nicolas-s-minecraft-mods/safehaven')
        credentials {
            username = providers.environmentVariable('GITHUB_ACTOR').getOrElse('')
            password = providers.environmentVariable('GITHUB_TOKEN').getOrElse('')
        }
    }
}

dependencies {
    // Replace 0.2.0 with the version of a release (tag v0.2.0).
    implementation 'io.github.nicolasgoyon.safehaven:safehaven:0.2.0'
}
```

Add SafeHaven to `neoforge.mods.toml`. Use `type = "optional"` if your mod also operates with no SafeHaven:

```toml
[[dependencies.examplemod]]
modId = "safehaven"
type = "optional"
versionRange = "[0.2,)"
ordering = "NONE"
side = "BOTH"
```

With an optional dependency, call the API only when `ModList.get().isLoaded("safehaven")` is true. Put the calls in a separate class, so that the game does not load the classes of the API when SafeHaven is not there.

## Register a function

A function is a power of a mod for the beacon. A beacon has one function at a time. The beacon screen shows the function as a power button in the section of its slot, after the vanilla powers.

```java
public final class ExampleFunctions {
    public static final DeferredRegister<BeaconFunction> FUNCTIONS =
            DeferredRegister.create(SafeHavenApi.FUNCTION_REGISTRY_KEY, "examplemod");

    public static final DeferredHolder<BeaconFunction, BeaconFunction> STORM_SHIELD = FUNCTIONS.register(
            "storm_shield",
            () -> BeaconFunction.builder()
                    .icon(() -> Items.LIGHTNING_ROD)
                    .slot(PowerSlot.SECONDARY)
                    .minPyramidLevel(4)
                    .build());
}

// In the constructor of your mod:
ExampleFunctions.FUNCTIONS.register(modEventBus);
```

The builder has these values:

| Method | Default | Description |
|---|---|---|
| `icon(Supplier<ItemLike>)` | beacon | The icon of the power button. |
| `slot(PowerSlot)` | `PRIMARY` | `PRIMARY`: the function takes the place of the vanilla primary power. `SECONDARY`: the function takes the place of the vanilla secondary power, at the pyramid level 4. |
| `minPyramidLevel(int)` | 1 | The function is active only at this pyramid level or higher, from 1 to 4. |
| `showsArea(boolean)` | true | False: a beacon with this function shows no energy dome. |

The selection rule:

- A beacon has one primary power and, at the pyramid level 4, one secondary power, as in vanilla.
- A primary function takes the place of the vanilla primary power: no Speed, Haste, Resistance, Jump Boost or Strength, and no "primary power II". Regeneration stays available as the secondary power.
- A secondary function takes the place of Regeneration and of "primary power II".
- A beacon has one function at a time.

Add the name of the function to the language files of your mod. The key is `beacon_function.<namespace>.<path>`:

```json
{
  "beacon_function.examplemod.storm_shield": "Storm shield"
}
```

The server behaviour of the function is in your mod. Use the queries and the events below: for example, start your effect on `BeaconFunctionEvent.Start` and ask `isCovered` before an action in the world.

## Ask if a beacon covers a position

The queries operate on the server thread. They use the saved list of the beacons, so they do not load chunks. A spatial index keeps their cost low with many beacons.

```java
ResourceKey<BeaconFunction> shield = ExampleFunctions.STORM_SHIELD.getKey();

if (SafeHavenApi.isCovered(serverLevel, pos, shield)) {
    // The storm does not damage this block.
}

for (ActiveBeacon beacon : SafeHavenApi.beaconsCovering(serverLevel, pos, shield)) {
    int radius = beacon.area().radius();
}
```

- `isCovered(level, pos, function)`: true if an active beacon with the function covers the position.
- `beaconsCovering(level, pos, function)`: the active beacons with the function that cover the position.
- `activeBeacons(level)`: all the active beacons of a dimension.

The area is a vertical cylinder for the full height of the world. `BeaconArea.contains(pos)` uses only the X and Z coordinates. A beacon has one area for all its functions and for its vanilla powers.

The server options set the radii. A change of the options changes the areas at once. Each active beacon whose radius changes gives a `BeaconFunctionEvent.AreaChange` event (see [Events](#events)).

A function is active when all these conditions are true:

- The beacon has the function.
- The pyramid level is the minimum level of the function or more (level 4 for a secondary function).
- No block stops the beam.
- The beacon has fuel or a stock of the consumable.

A beacon with no fuel and no stock is off: it has no beam, no vanilla powers and no active function. The server option `cost.consumableRequired` turns this rule off. Then a beacon needs no consumable.

A beacon updates its state each 80 ticks (4 seconds). A beacon in a chunk that is not loaded keeps its last state. After a load of its chunk, an active beacon keeps its last state until it knows its pyramid level and its beam. Thus a restart of the server gives no `Stop` event and no `Start` event.

## Get and set the function of a beacon

```java
Optional<ResourceKey<BeaconFunction>> function = SafeHavenApi.getFunction(serverLevel, beaconPos);
boolean done = SafeHavenApi.setFunction(serverLevel, beaconPos, shield);
SafeHavenApi.setFunction(serverLevel, beaconPos, null); // removes the function
```

`setFunction` needs a beacon in a loaded chunk. It returns false if there is no beacon at the position. The function takes the place of the vanilla powers of its slot, as in the beacon screen. A primary function removes the vanilla primary power and the "primary power II". A secondary function removes the vanilla secondary power.

## Events

The server posts the events on `NeoForge.EVENT_BUS`:

- `BeaconFunctionEvent.Start`: a beacon starts a function.
- `BeaconFunctionEvent.Stop`: a beacon stops a function. The causes:
  - A block stops the beam.
  - The pyramid is not complete.
  - The beacon has no consumable.
  - The function changes.
  - A player or an explosion removes the beacon.
- `BeaconFunctionEvent.AreaChange`: a change of the server options changes the area of an active function. `getOldArea()` gives the area before the change. `getBeacon().area()` gives the new area. The function stays active.

When each event occurs:

| Change | Events |
|---|---|
| A beacon gets a function, and it can operate | `Start` |
| A block stops the beam, the pyramid is not complete or the beacon has no consumable | `Stop` |
| The function of an active beacon changes | `Stop` with the old function, then `Start` with the new function |
| A player or an explosion removes an active beacon | `Stop` |
| The pyramid level of an active beacon changes | `Stop` with the old area, then `Start` with the new area |
| A change of the server options changes the radius of the pyramid level of an active beacon | `AreaChange` |
| A change of the server options does not change the radius (for example the limit of the chunks) | no event |
| A restart of the server, or a change of the options file of a stopped server | no event |

The server posts the `AreaChange` events after it applies the new options. Then the queries use the new areas.

```java
NeoForge.EVENT_BUS.addListener(BeaconFunctionEvent.Start.class, event -> {
    if (event.getBeacon().function().equals(shield)) {
        // Start the effect in event.getBeacon().area().
    }
});

NeoForge.EVENT_BUS.addListener(BeaconFunctionEvent.AreaChange.class, event -> {
    if (event.getBeacon().function().equals(shield)) {
        // Move the effect from event.getOldArea() to event.getBeacon().area().
    }
});
```
