package dev.travelboy.createfirmamola.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessing;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import java.lang.reflect.Method;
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

    @GameTest(template = "empty24", batch = "rules", timeoutTicks = 800)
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

        // Real machines, each with its own rule.
        ProcessingRules.setRules(List.of(
            "millstone tfc:food/wheat_grain 400",
            "crushing_wheels tfc:food/barley_grain 345",
            "saw tfc:food/beef 123",
            "fan:splashing tfc:food/rye_grain 321",
            "basin * 600"
        ), List.of());

        // Crushing wheels: the time set when a stack goes in.
        BlockPos crushPos = new BlockPos(6, 1, 2);
        h.setBlock(crushPos, AllBlocks.CRUSHING_WHEEL_CONTROLLER.getDefaultState());
        CrushingWheelControllerBlockEntity crusher = (CrushingWheelControllerBlockEntity) h.getBlockEntity(crushPos);
        ItemStack barleyIn = old("tfc:food/barley_grain", 1, 100_000);
        crusher.inventory.setStackInSlot(0, barleyIn.copy());
        call(crusher, "itemInserted", ItemStack.class, barleyIn);
        eq(h, (int) crusher.inventory.remainingTime, 345, "crushing wheels time");

        // Saw: the time set when a stack goes in (one stack under 5 items: no size factor).
        BlockPos sawPos = new BlockPos(2, 1, 6);
        h.setBlock(sawPos, AllBlocks.MECHANICAL_SAW.getDefaultState().setValue(BlockStateProperties.FACING, Direction.UP));
        SawBlockEntity saw = (SawBlockEntity) h.getBlockEntity(sawPos);
        ItemStack beefIn = old("tfc:food/beef", 1, 100_000);
        saw.inventory.setStackInSlot(0, beefIn.copy());
        saw.start(beefIn);
        eq(h, (int) saw.inventory.remainingTime, 123, "saw time");

        // Fan on a belt or depot: the time set the first time the stream reaches the item.
        TransportedItemStack onBelt = new TransportedItemStack(old("tfc:food/rye_grain", 1, 100_000));
        FanProcessing.applyProcessing(onBelt, h.getLevel(), AllFanProcessingTypes.SPLASHING);
        eq(h, onBelt.processingTime, 321, "fan time on a belt");
        // Fan on a dropped item: stored in the entity, already counted down once.
        ItemEntity dropped = new ItemEntity(h.getLevel(), 0, 0, 0, old("tfc:food/rye_grain", 1, 100_000));
        FanProcessing.applyProcessing(dropped, AllFanProcessingTypes.SPLASHING);
        eq(h, dropped.getPersistentData().getCompound("CreateData").getCompound("Processing").getInt("Time"), 320,
            "fan time on a dropped item");

        // Millstone: 400 ticks instead of the test recipe's 20.
        BlockPos motor = new BlockPos(2, 1, 2), mill = motor.above();
        h.setBlock(motor, AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(BlockStateProperties.FACING, Direction.UP));
        h.setBlock(mill, AllBlocks.MILLSTONE.getDefaultState());
        MillstoneBlockEntity be = (MillstoneBlockEntity) h.getBlockEntity(mill);
        be.inputInv.setStackInSlot(0, old("tfc:food/wheat_grain", 1, 100_000));

        // Mixer at 64 RPM: Create's own time for this recipe is about 46 ticks; the rule makes it about 271.
        BlockPos basinPos = new BlockPos(6, 1, 6), mixerPos = basinPos.above(2);
        h.setBlock(basinPos, AllBlocks.BASIN.getDefaultState());
        h.setBlock(mixerPos, AllBlocks.MECHANICAL_MIXER.getDefaultState());
        h.setBlock(mixerPos.west(), AllBlocks.COGWHEEL.getDefaultState());
        h.setBlock(mixerPos.west().above(), AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(BlockStateProperties.FACING, Direction.DOWN));
        ((CreativeMotorBlockEntity) h.getBlockEntity(mixerPos.west().above())).generatedSpeed.setValue(64);
        BasinBlockEntity basin = (BasinBlockEntity) h.getBlockEntity(basinPos);
        basin.getInputInventory().insertItem(0, old("tfc:food/oat_grain", 1, 100_000), false);
        basin.getInputInventory().insertItem(1, old("tfc:food/maize_grain", 1, 100_000), false);

        h.startSequence()
            .thenIdle(40)
            .thenExecute(() -> {
                int timer = be.saveWithoutMetadata(h.getLevel().registryAccess()).getInt("Timer");
                h.assertTrue(be.outputInv.getStackInSlot(0).isEmpty(), "millstone finished early: rule ignored");
                h.assertTrue(timer > 20, "millstone timer " + timer + ": rule ignored");
            })
            .thenIdle(110)
            .thenExecute(() -> h.assertTrue(basinOutput(basin).isEmpty(), "mixer finished by tick 150: rule ignored"))
            .thenWaitUntil(() -> h.assertFalse(basinOutput(basin).isEmpty(), "mixer has not finished yet"))
            .thenExecute(() -> ProcessingRules.setRules(List.of(), List.of()))
            .thenSucceed();
    }

    static ItemStack basinOutput(BasinBlockEntity basin) {
        for (int i = 0; i < basin.getOutputInventory().getSlots(); i++)
            if (!basin.getOutputInventory().getStackInSlot(i).isEmpty())
                return basin.getOutputInventory().getStackInSlot(i);
        return ItemStack.EMPTY;
    }

    static void call(Object target, String method, Class<?> type, Object arg) {
        try {
            Method m = target.getClass().getDeclaredMethod(method, type);
            m.setAccessible(true);
            m.invoke(target, arg);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }
}
