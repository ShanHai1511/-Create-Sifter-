package com.oierbravo.createsifter.register;

import com.oierbravo.createsifter.CreateSifter;
import com.simibubi.create.AllCreativeModeTabs;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.fabricmc.fabric.api.client.itemgroup.FabricItemGroupBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModCreativeTabs {

    public static CreativeModeTab MAIN_TAB;

    public static void register() {
        MAIN_TAB = FabricItemGroupBuilder.create(CreateSifter.asResource("main"))
                .title(Component.translatable("itemGroup.createsifter:main"))
                .icon(() -> ModBlocks.SIFTER.get().asItem().getDefaultInstance())
                .build();
    }

    public static CreativeModeTab getBaseTab() {
        return MAIN_TAB;
    }
}