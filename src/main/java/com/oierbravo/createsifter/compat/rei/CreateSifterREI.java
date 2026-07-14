package com.oierbravo.createsifter.compat.rei;

import com.oierbravo.createsifter.CreateSifter;
import com.oierbravo.createsifter.ModRecipeTypes;
import com.oierbravo.createsifter.compat.rei.category.SiftingCategory;
import com.oierbravo.createsifter.content.contraptions.components.sifter.SiftingRecipe;
import me.shedaniel.rei.api.client.plugins.ClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.plugins.PluginManager;
import net.minecraft.resources.ResourceLocation;

public class CreateSifterREI implements ClientPlugin {
    private static final ResourceLocation ID = CreateSifter.asResource("rei_plugin");

    @Override
    public ResourceLocation getPluginIdentifier() {
        return ID;
    }

    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new SiftingCategory());
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        registry.registerRecipeDisplay(ModRecipeTypes.SIFTING.getType(), SiftingDisplay::new);
    }
}