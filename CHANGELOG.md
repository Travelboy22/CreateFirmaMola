# Create: Firma Mola 1.1.0 (NeoForge 1.21.1)

More options for modpack makers. Nothing changes for a pack that doesn't set them.

## New

### Processing time rules

`[processing_time] rules` in `config/createfirmamola-common.toml` sets how long the millstone, crushing wheels, mechanical saw, mixer (machine `basin`) and encased fan take. The press, deployer, spout and mechanical crafter run on a fixed cycle set by their rotation speed, so they have no time to change.

Each rule is `"<machine> <what> <time>"`. Rules are checked top to bottom and the first one that fits is used.

- machine: `millstone`, `crushing_wheels`, `saw`, `basin`, `fan`, or `*`. The fan can be narrowed to one kind: `fan:splashing`, `fan:haunting`, `fan:smoking`, `fan:blasting`.
- what: an item id, an item tag (`#c:foods/grain`), `recipe:<recipe id>`, `type:<recipe type>`, or `*`. Items are the inputs; the mixer fits when any item in the basin fits.
- time: ticks (`300` = 15 seconds) or a multiplier of Create's own time (`x2`, `x0.5`).

```toml
[processing_time]
rules = [
  "millstone tfc:food/maize_grain x3",
  "millstone #c:foods/grain x2",
  "fan:splashing * 300",
  "* recipe:terraforma:milling/tfc_food_wheat_flour 400"
]
```

A rule that can't be read is skipped with a warning in the log.

### Trait rules

`[traits] rules` gives food that machines make from food extra TFC food traits, or removes traits, after it gets the input's age. Each rule is `"<machine> <what> <trait>"`; every rule that fits is used. A minus in front of the trait removes it.

```toml
[traits]
rules = [
  "fan type:create:smoking tfc:wood_grilled",
  "basin * -tfc:brined"
]
```

### ProcessingTimeEvent

`dev.travelboy.createfirmamola.api.ProcessingTimeEvent` is posted when one of the five machines works out how long an item takes, after the config rules. It gives the machine, the fan's kind, the recipe and its id (when known), the inputs and Create's own time. `setTicks` changes the time. KubeJS:

```js
NativeEvents.onEvent('dev.travelboy.createfirmamola.api.ProcessingTimeEvent', event => {
  if (event.machine.name() == 'MILLSTONE')
    event.inputs.forEach(stack => { if (stack.id == 'tfc:food/maize_grain') event.setTicks(event.ticks * 3) })
})
```

## Tested

- Automated tests (11, all passing, with and without KubeJS): every rule kind (item, tag, recipe id, recipe type, machine catch-all, fan kinds, multipliers), skipped bad rules, the event, trait adding and removing, and every machine with a time running at the time its rule gave it: a real powered millstone and a real mixer at 64 RPM (both still working when Create's own time was up), and the crushing wheels, saw, fan on a belt and fan on a dropped item setting exactly the rule's ticks. Run once without the rules, the saw and mixer checks fail, so the tests do catch a missing rule.
- The example KubeJS script loads both events with 0 errors.
- The ten food age tests from 1.0.0 still pass. The in-game checks (millstone, crushing wheels, fan washing and mixer keeping the input's age) were done with 1.0.0.

# Create: Firma Mola 1.0.0 (NeoForge 1.21.1)

First release.

## New

- Create processing keeps TerraFirmaCraft food age. When a Create machine uses up TFC food (an item with the `tfc:food` component) and makes TFC food, the output gets the input's creation date and traits through TFC's own `FoodCapability.updateFoodFromPrevious`, the code behind TFC's `copy_food` recipe modifier. With several food inputs it uses `updateFoodFromAllPrevious` (TFC's `copy_oldest_food`): the oldest input wins. The date is scaled by the two foods' decay modifiers, as TFC does.
- A rotten input (TFC's rotten flag) gives a rotten output. Inputs marked as never decaying (TFC's display and creative flags) are not used as an age source.
- Covered machines and the Create code they run through:
  - Millstone: `MillstoneBlockEntity.process`
  - Crushing wheels: `CrushingWheelControllerBlockEntity.applyRecipe` (crushing and milling recipes)
  - Mechanical saw: `SawBlockEntity.applyRecipe` (cutting, plus stonecutting and woodcutting results)
  - Encased fan, mechanical press on a belt or depot, deployer on a belt or depot: `RecipeApplier.applyRecipeOn`. A belt deployer also counts the item in its hand as an input (`BeltDeployerCallbacks.activate`).
  - Basin with a mixer or press: `BasinRecipe.apply`. Outputs get their age in Create's simulated pass, from every slot the recipe takes from.
  - Spout: `FillingBySpout.fillItem`
  - Mechanical crafters: `RecipeGridHandler.tryToApplyRecipe`, from every item in the grid
  - Item application by hand, and deployers facing a block: `ManualApplicationRecipe.manualApplicationRecipesApplyInWorld`
  - Sequenced assembly: the transitional item stores the food it came from in the `createfirmamola:carried_food` data component, and the finished food gets that age. `SequencedAssemblyRecipe.advance` also covers machines from other mods that run sequenced steps.
  - Any outputs rolled through `ProcessingRecipe.rollResults` while one of the hooks above is active.

## For modpack makers

### Config: `config/createfirmamola-common.toml`

- `enabled` (default `true`): master switch.
- `[machines]`, all default `true`: `millstone`, `crushing_wheels`, `saw`, `fan`, `press`, `deployer`, `basin`, `spout`, `mechanical_crafter`, `hand_application`, `sequenced_assembly`, `other`. `false` makes that machine's food start fresh.
- `[recipes]`:
  - `disabled_recipe_types` (default `[]`): recipe types whose outputs always start fresh, for example `["create:haunting", "minecraft:smoking"]`.
  - `disabled_recipes` (default `[]`): recipe ids whose outputs always start fresh, for example `["terraforma:milling/tfc_food_wheat_flour"]`.

### Item tags (empty by default)

- `#createfirmamola:fresh_output`: outputs that always start fresh.
- `#createfirmamola:no_age_source`: inputs that never pass their age on.
- `#createfirmamola:carries_age`: non-food in-between items that carry the age to the next step, like sequenced assembly items do.

### Event

`dev.travelboy.createfirmamola.api.FoodAgeTransferEvent`, on `NeoForge.EVENT_BUS`, cancellable. Fields: `machine` (enum above), `recipe` and `recipeId` (null when unknown, for example inside a sequenced assembly), `sources` (mutable list of the food inputs, one item each), `output` (a copy, replace with `setOutput`). Cancel it and that output starts fresh.

KubeJS server script:

```js
NativeEvents.onEvent('dev.travelboy.createfirmamola.api.FoodAgeTransferEvent', event => {
  if (String(event.recipeId) == 'terraforma:milling/tfc_food_wheat_flour') event.setCanceled(true)
  // if (event.machine.name() == 'FAN') event.setCanceled(true)
})
```

## Compatibility

- Needs Create 6.0.10 or a newer 6.0.x, and TerraFirmaCraft 4.2 or newer. Needed on server and client.
- Flour milled from grain of different ages gets different dates, so it can fill separate output slots, as with TFC's hand quern. Grain of the same age stacks as normal.
- Tested with automated GameTests: a powered millstone, crushing wheels, saw, fan washing, spout, basin mixing and mechanical crafting with two inputs of different age, a two-step sequenced assembly, a cancelled event and a KubeJS script that cancels one recipe.
- In a dev client with Create and TFC: a powered millstone turned 16 wheat grain with 4 months left into 16 wheat flour, in one stack, with 2 months left, while fresh flour had 4 months. Flour lasts half as long as grain, so the flour had used up the same share of its life as the grain, as with TFC's hand quern. An encased fan washing rye grain on a depot gave the same result.
