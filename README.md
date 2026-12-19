# Create: Firma Mola

Create machines keep TerraFirmaCraft food age.

Without this mod, food made by a Create machine starts fresh: grain that has sat in a chest for a month comes out of a millstone as brand new flour. TFC's own hand quern and crafting recipes don't do that. They give the output the age (creation date) and traits of the food that went in.

With this mod, every Create machine does the same. Milled flour is as old as its grain, washed or smoked food keeps its age, and food that goes through a sequenced assembly comes out as old as the food that went in. There is nothing to craft: install it and it works.

The name is Latin: *mola* is a mill.

## What it covers

| Machine | Recipes | Input whose age is used |
|---|---|---|
| Millstone | milling | the item being milled |
| Crushing wheels | crushing, milling | the item being crushed |
| Mechanical saw | cutting, stonecutting, woodcutting | the item being cut |
| Encased fan | washing, haunting, smoking, blasting | the item being processed |
| Mechanical press (belt or depot) | pressing | the item being pressed |
| Deployer (belt or depot) | deploying, item application | the item on the belt and the item in the deployer's hand |
| Basin with mixer or press | mixing, compacting, shapeless crafting | every item the basin uses up |
| Spout | filling | the item being filled |
| Mechanical crafters | crafting | every item in the grid |
| Item application by hand (or a deployer facing a block) | item application | the held item |
| Sequenced assembly | every step | the food that started the assembly |

Rules, the same as TFC's:

- One food input: the output gets its creation date and its traits (TFC's `copy_food`). The date is scaled by the two foods' decay rates, so the output is exactly as far along to rotting as the input was.
- Several food inputs: the oldest wins (TFC's `copy_oldest_food`).
- A rotten input gives a rotten output.
- Inputs that aren't TFC food, and outputs that aren't TFC food, are left alone.
- In a sequenced assembly, the in-between item (for example an incomplete item on a belt) remembers the age of the food that went in, and hands it on to the food that comes out at the end.

## For modpack makers

Everything can be turned off, from the whole mod down to a single item.

### Config: `config/createfirmamola-common.toml`

| Option | Default | What it does |
|---|---|---|
| `enabled` | `true` | Master switch. `false`: every Create output starts fresh, as without the mod. |
| `machines.millstone` | `true` | Millstone |
| `machines.crushing_wheels` | `true` | Crushing wheels |
| `machines.saw` | `true` | Mechanical saw |
| `machines.fan` | `true` | Encased fan processing |
| `machines.press` | `true` | Mechanical press on a belt or depot |
| `machines.deployer` | `true` | Deployer on a belt or depot |
| `machines.basin` | `true` | Basin (mixing, compacting, shapeless crafting) |
| `machines.spout` | `true` | Spout |
| `machines.mechanical_crafter` | `true` | Mechanical crafters |
| `machines.hand_application` | `true` | Item application by hand, or by a deployer facing a block |
| `machines.sequenced_assembly` | `true` | Sequenced assemblies (the in-between item remembering the age) |
| `machines.other` | `true` | Other machines that run Create recipes through Create's shared code |
| `recipes.disabled_recipe_types` | `[]` | Recipe types whose outputs always start fresh, for example `["create:haunting"]` |
| `recipes.disabled_recipes` | `[]` | Recipe ids whose outputs always start fresh, for example `["terraforma:milling/tfc_food_wheat_flour"]` |
| `processing_time.rules` | `[]` | How long machines take, per machine, item, tag, recipe or recipe type (see below) |
| `traits.rules` | `[]` | TFC food traits that machines add to or remove from the food they make (see below) |

### Processing time

`processing_time.rules` changes how long the millstone, crushing wheels, saw, mixer (machine `basin`) and encased fan take. The press, deployer, spout and mechanical crafter run on a fixed cycle set by their rotation speed, so they have no time to change.

Each rule is `"<machine> <what> <time>"`. Rules are checked top to bottom and the first one that fits is used, so put the most specific first.

| Part | Allowed values |
|---|---|
| machine | `millstone`, `crushing_wheels`, `saw`, `basin`, `fan`, or `*` for any. The fan can be narrowed to one kind: `fan:splashing`, `fan:haunting`, `fan:smoking`, `fan:blasting` |
| what | an item id (`tfc:food/wheat_grain`), an item tag (`#c:foods/grain`), `recipe:<recipe id>`, `type:<recipe type>` (`type:create:milling`), or `*`. Items are the inputs; the mixer fits when any item in the basin fits. The fan has no recipe yet when its time is set, so only items fit there |
| time | ticks (`200` = 10 seconds), or a multiplier of Create's own time (`x2` = twice as long, `x0.5` = half) |

```toml
[processing_time]
rules = [
  "millstone tfc:food/maize_grain x3",
  "millstone #c:foods/grain x2",
  "fan:splashing * 300",
  "* recipe:terraforma:milling/tfc_food_wheat_flour 400",
  "* * x1.5"
]
```

A rule that can't be read is skipped with a warning in the log.

### Traits

`traits.rules` gives food that machines make from food extra TFC food traits, or takes traits away, after it gets the input's age. Each rule is `"<machine> <what> <trait>"`, and every rule that fits is used. `what` matches the output item (id, `#tag`, `recipe:`, `type:` or `*`). The trait is a food trait id to add, or with a minus in front to remove it.

```toml
[traits]
rules = [
  "fan type:create:smoking tfc:wood_grilled",
  "basin * -tfc:brined"
]
```

### Item tags

| Tag | Meaning |
|---|---|
| `#createfirmamola:fresh_output` | Outputs that always start fresh, whatever made them |
| `#createfirmamola:no_age_source` | Inputs that never pass their age on |
| `#createfirmamola:carries_age` | Non-food items that carry the age of the food that went into them to the next step, like Create's sequenced assembly items do. For in-between items of other mods or your own recipes |

All three are empty by default. Add to them with a datapack or KubeJS (`ServerEvents.tags('item', e => e.add('createfirmamola:fresh_output', 'tfc:food/wheat_bread'))`).

### Events

`dev.travelboy.createfirmamola.api.ProcessingTimeEvent` is posted when a millstone, crushing wheels, saw, mixer or fan works out how long an item takes, after the config rules. It gives the machine, the fan's kind, the recipe and its id (when known), the inputs and Create's own time; `setTicks` changes the time.

```js
NativeEvents.onEvent('dev.travelboy.createfirmamola.api.ProcessingTimeEvent', event => {
  // Maize takes three times as long in the millstone
  if (event.machine.name() == 'MILLSTONE')
    event.inputs.forEach(stack => { if (stack.id == 'tfc:food/maize_grain') event.setTicks(event.ticks * 3) })
})
```

`dev.travelboy.createfirmamola.api.FoodAgeTransferEvent` is posted on the NeoForge event bus each time an output is about to get its inputs' age. It gives the machine, the recipe and its id (when known), the food inputs (a list you can change) and the output (a copy you can replace). Cancel it and that output starts fresh.

KubeJS (`server_scripts`), from [`examples/kubejs/server_scripts/firmamola.js`](examples/kubejs/server_scripts/firmamola.js):

```js
NativeEvents.onEvent('dev.travelboy.createfirmamola.api.FoodAgeTransferEvent', event => {
  // This recipe always gives fresh flour
  if (String(event.recipeId) == 'terraforma:milling/tfc_food_wheat_flour') event.setCanceled(true)
  // Every fan output starts fresh
  // if (event.machine.name() == 'FAN') event.setCanceled(true)
})
```

### Data component

In-between items store the food they came from in the `createfirmamola:carried_food` component (a list of item stacks, one item each). Nothing to set up; it is listed here so you know what it is if you see it.

## Requirements

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1 |
| Create | 6.0.10 or newer 6.0.x |
| TerraFirmaCraft | 4.2 or newer |

Needed on both the server and the client.

## How it works

Small mixins on Create's processing code. Each machine hook notes the inputs it is about to use up; Create's `ProcessingRecipe.rollResults`, or the hook itself, then hands each output to TFC's own `FoodCapability.updateFoodFromPrevious` or `updateFoodFromAllPrevious`, the same code TFC's `copy_food` and `copy_oldest_food` recipe modifiers run. Hooks: `MillstoneBlockEntity.process`, `CrushingWheelControllerBlockEntity.applyRecipe`, `SawBlockEntity.applyRecipe`, `RecipeApplier.applyRecipeOn` (fans, press, belt deployer), `BeltDeployerCallbacks.activate`, `BasinRecipe.apply`, `FillingBySpout.fillItem`, `ManualApplicationRecipe.manualApplicationRecipesApplyInWorld`, `RecipeGridHandler.tryToApplyRecipe` and `SequencedAssemblyRecipe.advance`. Processing times: the recipe time read in `MillstoneBlockEntity.tick`, `CrushingWheelControllerBlockEntity.itemInserted`, `SawBlockEntity.start` and `MechanicalMixerBlockEntity.tick`, and the time set in `FanProcessing`.

## Building

```
./gradlew build
```

The jar is in `build/libs`. `./gradlew runGameTestServer` runs the automated tests: a powered millstone, crushing wheels, saw, fan washing, spout, basin mixing (oldest input wins), mechanical crafters (oldest input wins), a sequenced assembly, a cancelled event, the processing time and trait rules (with a real millstone), the time event and, when KubeJS is in `run-gametest/mods`, the example KubeJS script.

## Branches

- `1.21.1`: NeoForge 1.21.1 (this branch)

## License

MIT. Made by Travelboy22.
