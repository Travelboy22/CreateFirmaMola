// Create: Firma Mola, example server script.
// FoodAgeTransferEvent fires each time a Create machine is about to give an output the age of its food inputs.
// event.machine: MILLSTONE, CRUSHING_WHEELS, SAW, FAN, PRESS, DEPLOYER, BASIN, SPOUT, MECHANICAL_CRAFTER,
//                HAND_APPLICATION, SEQUENCED_ASSEMBLY or OTHER
// event.recipeId: the recipe id, or null (steps inside a sequenced assembly have none)
// event.sources:  the food inputs whose age is used (a list you can change; the oldest wins)
// event.output:   the output (a copy; replace it with event.setOutput(stack))
// event.setCanceled(true): this output starts fresh

NativeEvents.onEvent('dev.travelboy.createfirmamola.api.FoodAgeTransferEvent', event => {
  // This recipe always gives fresh flour
  if (String(event.recipeId) == 'createfirmamola_test:splashing_oat_kjs') {
    event.setCanceled(true)
    return
  }
  // Every fan output starts fresh (commented out: an example only)
  // if (event.machine.name() == 'FAN') event.setCanceled(true)
})

// ProcessingTimeEvent fires when a millstone, crushing wheels, saw, mixer (BASIN) or encased fan works out
// how long an item takes. The config's [processing_time] rules have already been applied.
// event.machine:      MILLSTONE, CRUSHING_WHEELS, SAW, BASIN or FAN
// event.variant:      for the fan, its kind ("create:splashing", "create:haunting", ...), otherwise null
// event.recipeId:     the recipe id, or null (the fan has none yet)
// event.inputs:       the items being processed (copies; the mixer lists everything in the basin)
// event.defaultTicks: Create's own time
// event.ticks:        the time that will be used; change it with event.setTicks(n). 20 ticks = 1 second.

NativeEvents.onEvent('dev.travelboy.createfirmamola.api.ProcessingTimeEvent', event => {
  // Maize takes three times as long in the millstone
  if (event.machine.name() == 'MILLSTONE') {
    event.inputs.forEach(stack => {
      if (stack.id == 'tfc:food/maize_grain') event.setTicks(event.ticks * 3)
    })
  }
})
