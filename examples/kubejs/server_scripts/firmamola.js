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
