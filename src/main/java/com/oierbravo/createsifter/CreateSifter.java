package com.oierbravo.createsifter;

import com.oierbravo.createsifter.register.*;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import net.createmod.catnip.lang.FontHelper;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreateSifter implements ModInitializer {
    public static final String MODID = "createsifter";
    public static final String DISPLAY_NAME = "Create Sifter";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MODID);
    static {
        REGISTRATE.setTooltipModifierFactory(item ->
                new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                        .andThen(TooltipModifier.mapNull(KineticStats.create(item)))
        );
    }

    @Override
    public void onInitialize() {
        REGISTRATE.registerEventListeners();

        ModConfigs.register();
        ModBlocks.register();
        ModItems.register();
        ModBlockEntities.register();
        ModCreativeTabs.register();
        ModRecipeTypes.register();

        generateLangEntries();
    }

    private void generateLangEntries() {
        REGISTRATE.addRawLang("createsifter.recipe.sifting", "Sifting recipe");
        REGISTRATE.addRawLang("create.recipe.sifting", "Sifting recipe");
        REGISTRATE.addRawLang("createsifter.recipe.sifting.minimumspeed", "%1$s RPM");
        REGISTRATE.addRawLang("createsifter.recipe.sifting.waterlogged", "Waterlogged");
        REGISTRATE.addRawLang("itemGroup.createsifter:main", "Create sifting");
        REGISTRATE.addRawLang("config.jade.plugin_createsifter.sifter_data", "Create Sifting data");
        REGISTRATE.addRawLang("createsifter.ponder.sifter.header", "Block sifting");
        REGISTRATE.addRawLang("createsifter.ponder.sifter.text_1", "Sifter process items by sifting them");
        REGISTRATE.addRawLang("createsifter.ponder.sifter.text_2", "They can be powered from the side using cogwheels");
        REGISTRATE.addRawLang("createsifter.ponder.sifter.text_3", "Throw or Insert items at the top");
        REGISTRATE.addRawLang("createsifter.ponder.sifter.text_4", "After some time, the result can be obtained via Right-click");
        REGISTRATE.addRawLang("createsifter.ponder.sifter.text_5", "The outputs can also be extracted by automation");
        REGISTRATE.addRawLang("createsifter.recipe.sifting.brass_required", "Brass sifter required");
    }

    public static ResourceLocation asResource(String path) {
        return new ResourceLocation(MODID, path);
    }
}