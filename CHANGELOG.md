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
