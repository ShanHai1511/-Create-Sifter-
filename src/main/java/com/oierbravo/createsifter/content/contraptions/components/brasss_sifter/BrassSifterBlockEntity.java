package com.oierbravo.createsifter.content.contraptions.components.brasss_sifter;

import com.oierbravo.createsifter.content.contraptions.components.sifter.SifterBlockEntity;
import com.oierbravo.createsifter.register.ModConfigs;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;

public class BrassSifterBlockEntity extends SifterBlockEntity {
    private FilteringBehaviour filtering;

    protected int itemsProcessedPerCycle = ModConfigs.getBrassSifterConfig().getItemsPerCycle();

    public static float DEFAULT_MINIMUM_SPEED = ModConfigs.getBrassSifterConfig().getMinimumSpeed();

    public BrassSifterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected SimpleContainer createOutputInv(){
        return new SimpleContainer(ModConfigs.getBrassSifterConfig().getOutputCapacity());
    }

    @Override
    protected int getItemsProcessedPerCycle() {
        return itemsProcessedPerCycle;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);

        filtering = new FilteringBehaviour(this, new BrassSifterFilterSlotPositioning())
                .forRecipes();
        behaviours.add(filtering);
    }

    @Override
    public void tick() {
        if (getBlockState().getOptionalValue(BlockStateProperties.POWERED)
                .orElse(false))
            return;
        super.tick();
    }

    @Override
    protected void tryToInsertOutputItem(SimpleContainer outputInv, ItemStack stack, boolean simulate) {
        if(filtering.test(stack)) {
            super.tryToInsertOutputItem(outputInv, stack, simulate);
        }
    }

    @Override
    protected float getDefaultMinimumSpeed() {
        return DEFAULT_MINIMUM_SPEED;
    }
}