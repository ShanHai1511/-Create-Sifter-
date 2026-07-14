package com.oierbravo.createsifter.compat.rei.category;

import com.oierbravo.createsifter.CreateSifter;
import com.oierbravo.createsifter.compat.rei.SiftingDisplay;
import com.oierbravo.createsifter.register.ModBlocks;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class SiftingCategory implements DisplayCategory<SiftingDisplay> {
    private static final ResourceLocation TEXTURE = CreateSifter.asResource("textures/gui/sifting_category.png");
    public static final CategoryIdentifier<SiftingDisplay> ID = CategoryIdentifier.of(CreateSifter.MODID, "sifting");

    @Override
    public CategoryIdentifier<? extends SiftingDisplay> getCategoryIdentifier() {
        return ID;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("recipe.sifting");
    }

    @Override
    public Renderer getIcon() {
        return EntryStack.of(ModBlocks.SIFTER.get());
    }

    @Override
    public List<Widget> setupDisplay(SiftingDisplay display, int boundsWidth, int boundsHeight) {
        List<Widget> widgets = new ArrayList<>();
        
        // Background
        widgets.add(Widgets.createTexturedWidget(TEXTURE, 0, 0, 0, 0, 177, 85));
        
        // Input slots
        List<EntryIngredient> inputs = display.getInputEntries();
        if (!inputs.isEmpty()) {
            widgets.add(Widgets.createSlot(new net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.Slot(
                new net.minecraft.world.SimpleContainer(inputs.size()), 0, 34, 35))
                .entries(inputs.get(0)));
        }
        
        // Output slot
        List<EntryIngredient> outputs = display.getOutputEntries();
        if (!outputs.isEmpty()) {
            widgets.add(Widgets.createSlot(new net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.Slot(
                new net.minecraft.world.SimpleContainer(outputs.size()), 0, 125, 35))
                .entries(outputs.get(0))
                .markOutput());
        }
        
        return widgets;
    }
}