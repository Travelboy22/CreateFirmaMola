package dev.travelboy.createfirmamola;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

/** Finds a recipe's id. Create's machines keep only the recipe object, so this looks it up once per reload. */
public final class RecipeIds {
    private static volatile Map<Recipe<?>, ResourceLocation> ids;

    private RecipeIds() {}

    public static void clear() {
        ids = null;
    }

    @Nullable
    public static ResourceLocation of(@Nullable Recipe<?> recipe) {
        if (recipe == null)
            return null;
        Map<Recipe<?>, ResourceLocation> map = ids;
        if (map == null) {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null)
                return null;
            synchronized (RecipeIds.class) {
                map = ids;
                if (map == null) {
                    map = new IdentityHashMap<>();
                    for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes())
                        map.put(holder.value(), holder.id());
                    ids = map;
                }
            }
        }
        return map.get(recipe);
    }
}
