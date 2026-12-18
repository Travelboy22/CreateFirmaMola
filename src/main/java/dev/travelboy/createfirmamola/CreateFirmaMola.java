package dev.travelboy.createfirmamola;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.component.DataComponentType;
import java.util.function.Supplier;

/**
 * Create: Firma Mola. Create machines keep TerraFirmaCraft food age (creation date and traits), the way
 * TFC's own quern and crafting recipes do with their copy_food modifier.
 */
@Mod(CreateFirmaMola.MOD_ID)
public final class CreateFirmaMola {
    public static final String MOD_ID = "createfirmamola";

    /** Outputs in this tag always start fresh, whatever made them. */
    public static final TagKey<Item> FRESH_OUTPUT = tag("fresh_output");
    /** Inputs in this tag never pass their age on. */
    public static final TagKey<Item> NO_AGE_SOURCE = tag("no_age_source");
    /**
     * Non-food items in this tag carry the age of the food that went into them, and hand it on to the food
     * that comes out of them later. Create's sequenced assembly items always do this; the tag is for other
     * in-between items a modpack uses.
     */
    public static final TagKey<Item> CARRIES_AGE = tag("carries_age");

    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
        DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MOD_ID);

    /** The food that went into an in-between item (for example a sequenced assembly item). */
    public static final Supplier<DataComponentType<CarriedFood>> CARRIED_FOOD = COMPONENTS.register("carried_food",
        () -> DataComponentType.<CarriedFood>builder()
            .persistent(CarriedFood.CODEC)
            .networkSynchronized(CarriedFood.STREAM_CODEC)
            .build());

    public CreateFirmaMola(IEventBus modBus, ModContainer container) {
        COMPONENTS.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, FirmaMolaConfig.SPEC);
        modBus.addListener(FirmaMolaConfig::onConfigChanged);
        modBus.addListener(FirmaMolaConfig::onConfigReloaded);

        NeoForge.EVENT_BUS.addListener((ServerStartingEvent e) -> RecipeIds.clear());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> RecipeIds.clear());
        NeoForge.EVENT_BUS.addListener((OnDatapackSyncEvent e) -> RecipeIds.clear());
        // A machine that threw halfway through processing must not leave its sources behind for the next one
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Pre e) -> Freshness.clearFrames());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private static TagKey<Item> tag(String path) {
        return ItemTags.create(id(path));
    }
}
