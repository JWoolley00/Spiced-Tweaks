package com.evandev.spicedcider.compat.jei;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.recipe.DryingRecipe;
import com.evandev.spicedcider.registry.ModBlocks;
import com.evandev.spicedcider.registry.ModRecipeSerializers;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

@JeiPlugin
public final class SpicedCiderJEIPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_ID =
            ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "jei_plugin");

    public static final RecipeType<RecipeHolder<DryingRecipe>> DRYING =
            RecipeType.createRecipeHolderType(
                    ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "drying"));

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new DryingRecipeJEICategory(
                registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) {
            SpicedCider.LOGGER.warn("JEI drying recipes could not be registered: no client connection");
            return;
        }

        List<RecipeHolder<DryingRecipe>> recipes = connection.getRecipeManager()
                .getAllRecipesFor(ModRecipeSerializers.DRYING_TYPE.get());

        registration.addRecipes(DRYING, recipes);
        SpicedCider.LOGGER.debug("Registered {} drying recipes with JEI", recipes.size());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(DRYING, ModBlocks.TANNING_RACK.get());
    }
}
