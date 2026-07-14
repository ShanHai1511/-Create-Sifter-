package com.oierbravo.createsifter.content.contraptions.components.sifter;

import com.oierbravo.createsifter.ModRecipeTypes;
import com.oierbravo.createsifter.content.contraptions.components.meshes.AdvancedBaseMesh;
import com.oierbravo.createsifter.foundation.util.FabricItemStorage;
import com.oierbravo.createsifter.foundation.util.ModLang;
import com.oierbravo.createsifter.register.ModConfigs;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.sound.SoundScapes;
import net.createmod.catnip.math.VecHelper;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.List;
import java.util.Optional;

public class SifterBlockEntity extends KineticBlockEntity implements IHaveGoggleInformation {
    public SimpleContainer inputInv;
    public SimpleContainer outputInv;
    public SimpleContainer meshInv;
    public Storage<ItemVariant> itemStorage;
    public int timer;
    private SiftingRecipe lastRecipe;

    protected int totalTime;

    public static float DEFAULT_MINIMUM_SPEED = ModConfigs.getSifterConfig().getMinimumSpeed();
    protected float minimumSpeed = getDefaultMinimumSpeed();

    protected int itemsProcessedPerCycle = 1;
    
    public SifterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);

        inputInv = createInputInv();
        outputInv = createOutputInv();
        meshInv = new SimpleContainer(1);
        itemStorage = FabricItemStorage.of(new SimpleContainer(inputInv.getContainerSize() + meshInv.getContainerSize()));
    }
    
    protected SimpleContainer createInputInv(){
        return new SimpleContainer(1);
    }
    
    protected SimpleContainer createOutputInv(){
        return new SimpleContainer(ModConfigs.getSifterConfig().getOutputCapacity());
    }
    
    @Override
    @Environment(EnvType.CLIENT)
    public void tickAudio() {
        super.tickAudio();

        if (getSpeed() == 0)
            return;
        if (inputInv.getItem(0).isEmpty())
            return;

        float pitch = Mth.clamp((Math.abs(getSpeed()) / 256f) + .45f, .85f, 1f);
        SoundScapes.play(SoundScapes.AmbienceGroup.MILLING, worldPosition, pitch);
    }
    
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if(!this.meshInv.getItem(0).isEmpty()) {
            ModLang.translate("tooltip.mesh", this.meshInv.getItem(0).getDisplayName().getString()).style(ChatFormatting.YELLOW).forGoggles(tooltip);
            added = true;
        }
        if(hasRecipeSpeedRequeriment()) {
            ModLang.translate("tooltip.minimumspeed", minimumSpeed).style(ChatFormatting.WHITE).forGoggles(tooltip);
            added = true;
        }
        return added;
    }
    
    @Override
    public void tick() {
        super.tick();

        if (getSpeed() == 0)
            return;
        if(!isSpeedRequirementFulfilled()){
            return;
        }

        for (int i = 0; i < outputInv.getContainerSize(); i++)
            if (outputInv.getItem(i).getCount() == outputInv.getItem(i).getMaxStackSize())
                return;

        if (timer > 0) {
            timer -= getProcessingSpeed();

            if (level.isClientSide) {
                spawnParticles();
                return;
            }
            if (timer <= 0)
                process();
            return;
        }

        if (inputInv.getItem(0).isEmpty())
            return;

        SimpleContainer inventoryIn = createCombinedInv();
        if (lastRecipe == null || !lastRecipe.matches(inventoryIn, level, this.isWaterlogged(), getAbsSpeed(), hasAdvancedMesh())) {
            Optional<SiftingRecipe> recipe = ModRecipeTypes.SIFTING.find(inventoryIn, level, this.isWaterlogged(), getAbsSpeed());
            if (!recipe.isPresent()) {
                timer = 100;
                totalTime = 100;
                minimumSpeed = getDefaultMinimumSpeed();
                sendData();
            } else {
                lastRecipe = recipe.get();
                timer = lastRecipe.getProcessingDuration();
                totalTime = lastRecipe.getProcessingDuration();
                minimumSpeed = lastRecipe.getSpeedRequeriment();
                sendData();
            }
            return;
        }

        timer = lastRecipe.getProcessingDuration();
        totalTime = lastRecipe.getProcessingDuration();
        minimumSpeed = lastRecipe.getSpeedRequeriment();
        sendData();
    }

    private SimpleContainer createCombinedInv() {
        SimpleContainer combined = new SimpleContainer(inputInv.getContainerSize() + meshInv.getContainerSize());
        for (int i = 0; i < inputInv.getContainerSize(); i++) {
            combined.setItem(i, inputInv.getItem(i));
        }
        for (int i = 0; i < meshInv.getContainerSize(); i++) {
            combined.setItem(inputInv.getContainerSize() + i, meshInv.getItem(i));
        }
        return combined;
    }

    private void process() {
        SimpleContainer inventoryIn = createCombinedInv();

        if (lastRecipe == null || !lastRecipe.matches(inventoryIn, level, this.isWaterlogged(), getAbsSpeed(), hasAdvancedMesh())) {
            Optional<SiftingRecipe> recipe = ModRecipeTypes.SIFTING.find(inventoryIn, level, this.isWaterlogged(), getAbsSpeed());
            if (!recipe.isPresent())
                return;
            lastRecipe = recipe.get();
        }
        for(int i = 0; i < getItemsProcessedPerCycle(); i++){
            processCycle();
        }

        sendData();
        setChanged();
    }
    
    private void processCycle() {
        ItemStack stackInSlot = inputInv.getItem(0);
        if(!stackInSlot.isEmpty()){
            stackInSlot.shrink(1);
            inputInv.setItem(0, stackInSlot);
            lastRecipe.rollResults()
                    .forEach(stack -> tryToInsertOutputItem(outputInv, stack, false));
        }
    }
    
    protected void tryToInsertOutputItem(SimpleContainer outputInv, ItemStack stack, boolean simulate){
        FabricItemStorage.insertItemStacked(outputInv, stack, simulate);
    }
    
    protected int getItemsProcessedPerCycle(){
        return itemsProcessedPerCycle;
    }

    public void spawnParticles() {
        if (inputInv.getItem(0).isEmpty() || meshInv.getItem(0).isEmpty())
            return;

        ItemParticleOption data = new ItemParticleOption(ParticleTypes.ITEM, inputInv.getItem(0));
        float angle = level.random.nextFloat() * 360;
        Vec3 offset = new Vec3(0, 0, 0.5f);
        offset = VecHelper.rotate(offset, angle, Direction.Axis.Y);
        Vec3 target = VecHelper.rotate(offset, getSpeed() > 0 ? 25 : -25, Direction.Axis.Y);

        Vec3 center = offset.add(VecHelper.getCenterOf(worldPosition));
        target = VecHelper.offsetRandomly(target.subtract(offset), level.random, 1 / 128f);
        level.addParticle(data, center.x, center.y, center.z, target.x, target.y, target.z);
    }

    @Override
    public void write(CompoundTag compound, boolean clientPacket) {
        compound.putInt("Timer", timer);
        compound.put("InputInventory", inputInv.createTag());
        compound.put("OutputInventory", outputInv.createTag());
        compound.put("MeshInventory", meshInv.createTag());
        compound.putInt("TotalTime", totalTime);
        compound.putFloat("MinimumSpeed", minimumSpeed);
        super.write(compound, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, boolean clientPacket) {
        timer = compound.getInt("Timer");
        inputInv.fromTag(compound.getList("InputInventory", 10));
        outputInv.fromTag(compound.getList("OutputInventory", 10));
        meshInv.fromTag(compound.getList("MeshInventory", 10));
        totalTime = compound.getInt("TotalTime");
        minimumSpeed = compound.getFloat("MinimumSpeed");
        super.read(compound, clientPacket);
    }

    @Override
    public boolean isSpeedRequirementFulfilled() {
        return getAbsSpeed() >= minimumSpeed;
    }

    private boolean hasRecipeSpeedRequeriment() {
        if(minimumSpeed != getDefaultMinimumSpeed()){
            return true;
        }
        return false;
    }

    public int getProcessingSpeed() {
        return Mth.clamp((int) Math.abs(getSpeed() / 16f), 1, 512);
    }
    
    protected float getDefaultMinimumSpeed() {
        return DEFAULT_MINIMUM_SPEED;
    }
    
    public float getProcessingRemainingPercent() {
        float timer = this.timer;
        float total = this.totalTime;
        float remaining = total - timer;
        float result = remaining/total;
        return 1 - result;
    }

    private boolean canProcess(ItemStack stack) {
        SimpleContainer tester = new SimpleContainer(2);
        tester.setItem(0, stack);
        tester.setItem(1, this.meshInv.getItem(0));

        if (lastRecipe != null && lastRecipe.matches(tester, level, this.isWaterlogged(), getAbsSpeed(), hasAdvancedMesh()))
            return true;
        return ModRecipeTypes.SIFTING.find(tester, level, this.isWaterlogged(), getAbsSpeed())
                .isPresent();
    }

    public void insertMesh(ItemStack meshStack, Player player) {
        if(meshInv.getItem(0).isEmpty()){
            ItemStack meshToInsert = meshStack.copy();
            meshToInsert.setCount(1);
            meshStack.shrink(1);
            meshInv.setItem(0, meshToInsert);
            setChanged();
        }
    }
    
    public boolean hasMesh(){
        return !meshInv.getItem(0).isEmpty();
    }

    public boolean hasAdvancedMesh(){
        return !meshInv.getItem(0).isEmpty() && meshInv.getItem(0).getItem() instanceof AdvancedBaseMesh;
    }

    public void removeMesh(Player player) {
        player.getInventory().placeItemBackInInventory(meshInv.getItem(0));
        meshInv.setItem(0, ItemStack.EMPTY);
        timer = 100;
        totalTime = 100;
        minimumSpeed = getDefaultMinimumSpeed();
        sendData();
    }
    
    public boolean isWaterlogged() {
        return this.getBlockState().getValue(BlockStateProperties.WATERLOGGED);
    }

    public float getAbsSpeed(){
        return Math.abs(getSpeed());
    }

    public ItemStack getInputItemStack(){
        return this.inputInv.getItem(0);
    }

    public float getProgress() {
        return timer;
    }
    
    public Storage<ItemVariant> getItemStorage(Direction side) {
        return itemStorage;
    }
}