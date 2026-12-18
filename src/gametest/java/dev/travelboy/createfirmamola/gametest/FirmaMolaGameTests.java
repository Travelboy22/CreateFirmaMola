package dev.travelboy.createfirmamola.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.fluids.spout.FillingBySpout;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.foundation.recipe.RecipeApplier;
import dev.travelboy.createfirmamola.CreateFirmaMola;
import dev.travelboy.createfirmamola.api.FoodAgeTransferEvent;
import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.common.component.food.FoodComponent;
import net.dries007.tfc.util.calendar.Calendars;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Dev-only tests: food that went through a Create machine must be exactly as old as TFC's own copy_food would
 * make it, and clearly older than fresh food. The millstone test runs a real powered millstone; the others
 * call the machines' own processing code directly with old food in their inventories.
 */
@GameTestHolder(CreateFirmaMola.MOD_ID)
@PrefixGameTestTemplate(false)
public class FirmaMolaGameTests {

    private static boolean cancelAll;

    static {
        NeoForge.EVENT_BUS.addListener((FoodAgeTransferEvent e) -> {
            if (cancelAll)
                e.setCanceled(true);
        });
    }

    // ------------------------------------------------------------------ helpers

    static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    /** Moves the TFC calendar well forward once, so "old" food can be days old. */
    static long now() {
        if (Calendars.SERVER.getTicks() < 2_000_000)
            Calendars.SERVER.skipForwardBy(3_000_000);
        return Calendars.SERVER.getTicks();
    }

    /** Food of this item created {@code ageTicks} ago. */
    static ItemStack old(String id, int count, long ageTicks) {
        ItemStack s = new ItemStack(item(id), count);
        FoodCapability.setCreationDate(s, FoodCapability.getRoundedCreationDate(now() - ageTicks));
        return s;
    }

    static long date(ItemStack s) {
        FoodComponent fc = s.get(TFCComponents.FOOD);
        if (fc == null)
            throw new AssertionError(s + " has no TFC food data");
        return fc.getCreationDate();
    }

    /** What TFC's copy_food gives this output item from this input. */
    static long expected(ItemStack input, String outputId) {
        return date(FoodCapability.updateFoodFromPrevious(input.copy(), new ItemStack(item(outputId))));
    }

    static void checkAged(GameTestHelper h, ItemStack out, String outputId, long expectedDate, String what) {
        if (out.isEmpty() || out.getItem() != item(outputId))
            h.fail(what + ": expected " + outputId + ", got " + out);
        long d = date(out);
        if (d != expectedDate)
            h.fail(what + ": creation date " + d + ", expected " + expectedDate + " (now " + now() + ")");
        if (d > now() - 10_000)
            h.fail(what + ": output is fresh (date " + d + ", now " + now() + ")");
    }

    static Recipe<?> recipe(GameTestHelper h, String id) {
        return h.getLevel().getRecipeManager().byKey(ResourceLocation.parse(id))
            .orElseThrow(() -> new AssertionError("missing test recipe " + id)).value();
    }

    static void clear(GameTestHelper h) {
        for (int x = 0; x < 8; x++)
            for (int y = 0; y < 6; y++)
                for (int z = 0; z < 8; z++)
                    h.setBlock(new BlockPos(x, y, z), y == 0 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
    }

    static void invoke(Object target, String method) {
        try {
            Method m = target.getClass().getDeclaredMethod(method);
            m.setAccessible(true);
            m.invoke(target);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    // ------------------------------------------------------------------ tests

    /** The pack's case: old grain in a real, powered millstone gives equally old flour. */
    @GameTest(template = "empty24", timeoutTicks = 400)
    public static void millstoneKeepsGrainAge(GameTestHelper h) {
        clear(h);
        BlockPos motor = new BlockPos(2, 1, 2), mill = motor.above();
        h.setBlock(motor, AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(BlockStateProperties.FACING, Direction.UP));
        h.setBlock(mill, AllBlocks.MILLSTONE.getDefaultState());
        ItemStack grain = old("tfc:food/wheat_grain", 4, 400_000);
        long want = expected(grain, "tfc:food/wheat_flour");
        MillstoneBlockEntity be = (MillstoneBlockEntity) h.getBlockEntity(mill);
        be.inputInv.setStackInSlot(0, grain.copy());
        h.succeedWhen(() -> {
            ItemStack out = be.outputInv.getStackInSlot(0);
            h.assertTrue(out.getCount() == 4, "milled " + out.getCount() + " of 4");
            for (int i = 1; i < be.outputInv.getSlots(); i++)
                h.assertTrue(be.outputInv.getStackInSlot(i).isEmpty(), "flour split into several stacks");
            checkAged(h, out, "tfc:food/wheat_flour", want, "millstone");
        });
    }

    @GameTest(template = "empty24")
    public static void crushingWheelsKeepAge(GameTestHelper h) {
        clear(h);
        BlockPos pos = new BlockPos(2, 1, 2);
        h.setBlock(pos, AllBlocks.CRUSHING_WHEEL_CONTROLLER.getDefaultState());
        CrushingWheelControllerBlockEntity be = (CrushingWheelControllerBlockEntity) h.getBlockEntity(pos);
        ItemStack grain = old("tfc:food/barley_grain", 3, 250_000);
        be.inventory.setStackInSlot(0, grain.copy());
        invoke(be, "applyRecipe");
        ItemStack out = be.inventory.getStackInSlot(1);
        h.assertTrue(out.getCount() == 3, "crushed " + out.getCount() + " of 3");
        checkAged(h, out, "tfc:food/barley_flour", expected(grain, "tfc:food/barley_flour"), "crushing wheels");
        h.succeed();
    }

    @GameTest(template = "empty24")
    public static void sawKeepsAge(GameTestHelper h) {
        clear(h);
        BlockPos pos = new BlockPos(2, 1, 2);
        h.setBlock(pos, AllBlocks.MECHANICAL_SAW.getDefaultState().setValue(BlockStateProperties.FACING, Direction.UP));
        SawBlockEntity be = (SawBlockEntity) h.getBlockEntity(pos);
        ItemStack beef = old("tfc:food/beef", 1, 150_000);
        be.inventory.setStackInSlot(0, beef.copy());
        invoke(be, "applyRecipe");
        ItemStack out = be.inventory.getStackInSlot(1);
        h.assertTrue(out.getCount() == 2, "cut into " + out.getCount() + " of 2");
        checkAged(h, out, "tfc:food/cooked_beef", expected(beef, "tfc:food/cooked_beef"), "saw");
        h.succeed();
    }

    /** RecipeApplier: the path of every fan type, the press on a belt and the deployer on a belt. */
    @GameTest(template = "empty24")
    public static void fanWashingKeepsAge(GameTestHelper h) {
        ItemStack grain = old("tfc:food/rye_grain", 5, 300_000);
        List<ItemStack> outs = RecipeApplier.applyRecipeOn(h.getLevel(), grain.copy(),
            recipe(h, "createfirmamola_test:splashing_rye"), true);
        h.assertTrue(outs.size() == 1 && outs.get(0).getCount() == 5, "washing gave " + outs);
        checkAged(h, outs.get(0), "tfc:food/rye_flour", expected(grain, "tfc:food/rye_flour"), "fan washing");
        h.succeed();
    }

    @GameTest(template = "empty24")
    public static void spoutKeepsAge(GameTestHelper h) {
        ItemStack grain = old("tfc:food/rice_grain", 2, 200_000);
        ItemStack input = grain.copy();
        ItemStack out = FillingBySpout.fillItem(h.getLevel(), 100, input, new FluidStack(Fluids.WATER, 1000));
        h.assertTrue(input.getCount() == 1, "spout used " + (2 - input.getCount()) + " grain");
        checkAged(h, out, "tfc:food/rice_flour", expected(grain, "tfc:food/rice_flour"), "spout");
        h.succeed();
    }

    /** Two food inputs of different age: the oldest wins, as with TFC's copy_oldest_food. */
    @GameTest(template = "empty24")
    public static void basinMixingUsesOldest(GameTestHelper h) {
        clear(h);
        BlockPos pos = new BlockPos(2, 1, 2);
        h.setBlock(pos, AllBlocks.BASIN.getDefaultState());
        BasinBlockEntity basin = (BasinBlockEntity) h.getBlockEntity(pos);
        ItemStack oat = old("tfc:food/oat_grain", 1, 100_000);
        ItemStack maize = old("tfc:food/maize_grain", 1, 500_000);
        basin.getInputInventory().insertItem(0, oat.copy(), false);
        basin.getInputInventory().insertItem(1, maize.copy(), false);
        h.assertTrue(BasinRecipe.apply(basin, recipe(h, "createfirmamola_test:mixing_oat_maize")), "basin did not mix");
        ItemStack out = ItemStack.EMPTY;
        for (int i = 0; i < basin.getOutputInventory().getSlots(); i++)
            if (!basin.getOutputInventory().getStackInSlot(i).isEmpty())
                out = basin.getOutputInventory().getStackInSlot(i);
        long want = date(FoodCapability.updateFoodFromAllPrevious(List.of(oat, maize), new ItemStack(item("tfc:food/oat_flour"))));
        checkAged(h, out, "tfc:food/oat_flour", want, "basin mixing");
        h.succeed();
    }

    /** Flour into a sequenced assembly: the in-between item carries the age, the bread comes out as old. */
    @GameTest(template = "empty24")
    public static void sequencedAssemblyCarriesAge(GameTestHelper h) {
        ItemStack flour = old("tfc:food/wheat_flour", 1, 350_000);
        ItemStack current = flour.copy();
        for (int step = 0; step < 2; step++) {
            var press = SequencedAssemblyRecipe.getRecipe(h.getLevel(), current, AllRecipeTypes.PRESSING.getType(), PressingRecipe.class)
                .orElseThrow(() -> new AssertionError("no sequenced pressing step"));
            List<ItemStack> outs = RecipeApplier.applyRecipeOn(h.getLevel(), current, press.value(), false);
            h.assertTrue(outs.size() == 1, "step gave " + outs);
            current = outs.get(0);
            if (step == 0) {
                h.assertTrue(current.is(AllItems.INCOMPLETE_PRECISION_MECHANISM.get()), "expected the in-between item, got " + current);
                h.assertTrue(current.has(CreateFirmaMola.CARRIED_FOOD.get()), "in-between item carries no food age");
            }
        }
        checkAged(h, current, "tfc:food/wheat_bread", expected(flour, "tfc:food/wheat_bread"), "sequenced assembly");
        h.succeed();
    }

    /** The event opening: a listener that cancels makes the output start fresh again. */
    @GameTest(template = "empty24")
    public static void cancelledEventGivesFreshFood(GameTestHelper h) {
        ItemStack grain = old("tfc:food/rye_grain", 1, 300_000);
        List<ItemStack> outs;
        cancelAll = true;
        try {
            outs = RecipeApplier.applyRecipeOn(h.getLevel(), grain.copy(), recipe(h, "createfirmamola_test:splashing_rye"), true);
        } finally {
            cancelAll = false;
        }
        long d = date(outs.get(0));
        h.assertTrue(d != expected(grain, "tfc:food/rye_flour"), "cancelled transfer still aged the flour (date " + d + ")");
        h.succeed();
    }

    /** KubeJS (when installed in the test run): the example script cancels one recipe, and only that one. */
    @GameTest(template = "empty24")
    public static void kubejsScriptCancels(GameTestHelper h) {
        if (!net.neoforged.fml.ModList.get().isLoaded("kubejs")) {
            h.succeed();
            return;
        }
        ItemStack oat = old("tfc:food/oat_grain", 1, 300_000);
        List<ItemStack> outs = RecipeApplier.applyRecipeOn(h.getLevel(), oat.copy(), recipe(h, "createfirmamola_test:splashing_oat_kjs"), true);
        long d = date(outs.get(0));
        h.assertTrue(d != expected(oat, "tfc:food/oat_flour"), "the KubeJS script did not cancel (date " + d + ")");
        // The rye recipe is not named in the script, so it still keeps the age
        ItemStack rye = old("tfc:food/rye_grain", 1, 300_000);
        outs = RecipeApplier.applyRecipeOn(h.getLevel(), rye.copy(), recipe(h, "createfirmamola_test:splashing_rye"), true);
        checkAged(h, outs.get(0), "tfc:food/rye_flour", expected(rye, "tfc:food/rye_flour"), "fan washing next to the KubeJS script");
        h.succeed();
    }

    /** Mechanical crafters: the oldest food in the grid wins. */
    @GameTest(template = "empty24")
    public static void mechanicalCrafterUsesOldest(GameTestHelper h) {
        ItemStack oat = old("tfc:food/oat_grain", 1, 100_000);
        ItemStack maize = old("tfc:food/maize_grain", 1, 450_000);
        var items = new com.simibubi.create.content.kinetics.crafter.RecipeGridHandler.GroupedItems(oat.copy());
        ((dev.travelboy.createfirmamola.mixin.GroupedItemsAccessor) items).createfirmamola$grid()
            .put(org.apache.commons.lang3.tuple.Pair.of(1, 0), maize.copy());
        ItemStack out = com.simibubi.create.content.kinetics.crafter.RecipeGridHandler.tryToApplyRecipe(h.getLevel(), items);
        h.assertTrue(out != null, "the crafters found no recipe");
        long want = date(FoodCapability.updateFoodFromAllPrevious(List.of(oat, maize), new ItemStack(item("tfc:food/maize_flour"))));
        checkAged(h, out, "tfc:food/maize_flour", want, "mechanical crafter");
        h.succeed();
    }
}
