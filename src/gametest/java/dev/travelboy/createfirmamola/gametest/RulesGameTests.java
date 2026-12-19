package dev.travelboy.createfirmamola.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import dev.travelboy.createfirmamola.CreateFirmaMola;
import dev.travelboy.createfirmamola.Freshness;
import dev.travelboy.createfirmamola.Machine;
import dev.travelboy.createfirmamola.ProcessingRules;
import dev.travelboy.createfirmamola.api.ProcessingTimeEvent;
import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.common.component.food.FoodTraits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

import static dev.travelboy.createfirmamola.gametest.FirmaMolaGameTests.*;

/**
 * The config rules for processing time and traits, and the ProcessingTimeEvent. One test in its own batch,
 * because the rules are global and must not leak into the age tests that run in parallel.
 */
@GameTestHolder(CreateFirmaMola.MOD_ID)
@PrefixGameTestTemplate(false)
public class RulesGameTests {
    private static boolean sawTo999;

    static {
        NeoForge.EVENT_BUS.addListener((ProcessingTimeEvent e) -> {
            if (sawTo999 && e.getMachine() == Machine.SAW)
                e.setTicks(999);
        });
    }

    static void eq(GameTestHelper h, int got, int want, String what) {
        if (got != want)
            h.fail(what + ": got " + got + ", expected " + want);
    }

    @GameTest(template = "empty24", batch = "rules", timeoutTicks = 200)
    public static void rulesChangeTimesAndTraits(GameTestHelper h) {
        clear(h);
        ProcessingRules.setRules(List.of(
            "millstone tfc:food/wheat_grain 400",
            "millstone #c:foods/grain x2",
            "millstone * 50",
            "fan:splashing tfc:food/rye_grain 300",
            "fan * x0.5",
            "* recipe:createfirmamola_test:crushing_barley 77",
            "* type:create:mixing x3",
            "this is not a rule",
            "nomachine * 5"
        ), List.of(
            "millstone * tfc:salted",
            "millstone * -tfc:brined"
        ));

        ItemStack wheat = new ItemStack(item("tfc:food/wheat_grain"));
        ItemStack barley = new ItemStack(item("tfc:food/barley_grain"));
        ItemStack rye = new ItemStack(item("tfc:food/rye_grain"));
        ItemStack beef = new ItemStack(item("tfc:food/beef"));
        Recipe<?> crushing = recipe(h, "createfirmamola_test:crushing_barley");
        Recipe<?> mixing = recipe(h, "createfirmamola_test:mixing_oat_maize");

        eq(h, ProcessingRules.time(Machine.MILLSTONE, null, null, List.of(wheat), 20), 400, "item rule first");
        eq(h, ProcessingRules.time(Machine.MILLSTONE, null, null, List.of(barley), 20), 40, "tag multiplier");
        eq(h, ProcessingRules.time(Machine.MILLSTONE, null, null, List.of(beef), 20), 50, "machine catch-all");
        eq(h, ProcessingRules.time(Machine.FAN, "create:splashing", null, List.of(rye), 151), 300, "fan kind");
        eq(h, ProcessingRules.time(Machine.FAN, "create:haunting", null, List.of(rye), 151), 76, "other fan kind");
        eq(h, ProcessingRules.time(Machine.CRUSHING_WHEELS, null, crushing, List.of(barley), 20), 77, "recipe id");
        eq(h, ProcessingRules.time(Machine.BASIN, null, mixing, List.of(barley), 100), 300, "recipe type");
        eq(h, ProcessingRules.time(Machine.SAW, null, null, List.of(beef), 50), 50, "no rule");
        sawTo999 = true;
        try {
            eq(h, ProcessingRules.time(Machine.SAW, null, null, List.of(beef), 50), 999, "event");
        } finally {
            sawTo999 = false;
        }

        // Trait rules: adds salted, removes the brined trait the grain had.
        ItemStack brinedGrain = FoodCapability.applyTrait(old("tfc:food/wheat_grain", 1, 300_000), FoodTraits.BRINED);
        ItemStack flour = Freshness.apply(Machine.MILLSTONE, null, null, List.of(brinedGrain), new ItemStack(item("tfc:food/wheat_flour")));
        h.assertTrue(FoodCapability.hasTrait(flour, FoodTraits.SALTED), "trait rule did not add salted: " + flour.getComponents());
        h.assertFalse(FoodCapability.hasTrait(flour, FoodTraits.BRINED), "trait rule did not remove brined");
        h.assertTrue(date(flour) < now() - 10_000, "flour lost its age");

        // A real millstone uses the rule: 400 ticks instead of the test recipe's 20.
        BlockPos motor = new BlockPos(2, 1, 2), mill = motor.above();
        h.setBlock(motor, AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(BlockStateProperties.FACING, Direction.UP));
        h.setBlock(mill, AllBlocks.MILLSTONE.getDefaultState());
        MillstoneBlockEntity be = (MillstoneBlockEntity) h.getBlockEntity(mill);
        be.inputInv.setStackInSlot(0, old("tfc:food/wheat_grain", 1, 100_000));
        h.startSequence()
            .thenIdle(40)
            .thenExecute(() -> {
                int timer = be.saveWithoutMetadata(h.getLevel().registryAccess()).getInt("Timer");
                h.assertTrue(be.outputInv.getStackInSlot(0).isEmpty(), "millstone finished early: rule ignored");
                h.assertTrue(timer > 20, "millstone timer " + timer + ": rule ignored");
            })
            .thenExecute(() -> ProcessingRules.setRules(List.of(), List.of()))
            .thenSucceed();
    }
}
