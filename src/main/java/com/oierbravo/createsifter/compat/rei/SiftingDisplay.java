package com.oierbravo.createsifter.compat.rei;

import com.oierbravo.createsifter.ModRecipeTypes;
import com.oierbravo.createsifter.content.contraptions.components.sifter.SiftingRecipe;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

import java.util.ArrayList;
import java.util.List;

public class SiftingDisplay implements Display {
    private final ResourceLocation recipeId;
    private final List<EntryIngredient> inputs;
    private final List<EntryIngredient> outputs;
    
    public SiftingDisplay(SiftingRecipe recipe) {
        this.recipeId = recipe.getId();
        this.inputs = new ArrayList<>();
        this.outputs = new ArrayList<>();
        
        // Convert inputs
        for (var ingredient : recipe.getIngredients()) {
            inputs.add(EntryIngredient.of(ingredient.getItems()));
        }
        
        // Convert outputs
        for (var output : recipe.getRollableResults()) {
            outputs.add(EntryIngredient.of(EntryStack.of(output.rollOutput())));
        }
    }

    @Override
    public ResourceLocation getLocation() {
        return recipeId;
    }

    @Override
    public List<EntryIngredient> getInputEntries() {
        return inputs;
    }

    @Override
    public List<EntryIngredient> getOutputEntries() {
        return outputs;
    }
}