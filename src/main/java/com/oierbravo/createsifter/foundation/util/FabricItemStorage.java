package com.oierbravo.createsifter.foundation.util;

import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class FabricItemStorage {
    public static Storage<ItemVariant> of(SimpleContainer container) {
        return InventoryStorage.of(container, null);
    }
    
    public static void insertItemStacked(SimpleContainer container, ItemStack stack, boolean simulate) {
        // Try to insert into existing stacks first
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack existing = container.getItem(i);
            if (!existing.isEmpty() && existing.is(stack.getItem()) && existing.getCount() < existing.getMaxStackSize()) {
                int space = existing.getMaxStackSize() - existing.getCount();
                int toInsert = Math.min(stack.getCount(), space);
                if (!simulate) {
                    existing.grow(toInsert);
                    container.setChanged();
                }
                stack.shrink(toInsert);
                if (stack.isEmpty()) {
                    return;
                }
            }
        }
        
        // Insert into empty slots
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack existing = container.getItem(i);
            if (existing.isEmpty()) {
                if (!simulate) {
                    container.setItem(i, stack.copy());
                    container.setChanged();
                }
                return;
            }
        }
    }
    
    public static class ContainerAdapter implements Container {
        private final SimpleContainer container;
        
        public ContainerAdapter(SimpleContainer container) {
            this.container = container;
        }
        
        @Override
        public int getContainerSize() {
            return container.getContainerSize();
        }
        
        @Override
        public boolean isEmpty() {
            return container.isEmpty();
        }
        
        @Override
        public ItemStack getItem(int slot) {
            return container.getItem(slot);
        }
        
        @Override
        public ItemStack removeItem(int slot, int amount) {
            return container.removeItem(slot, amount);
        }
        
        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return container.removeItemNoUpdate(slot);
        }
        
        @Override
        public void setItem(int slot, ItemStack stack) {
            container.setItem(slot, stack);
        }
        
        @Override
        public int getMaxStackSize() {
            return container.getMaxStackSize();
        }
        
        @Override
        public void setChanged() {
            container.setChanged();
        }
        
        @Override
        public boolean stillValid(Player player) {
            return container.stillValid(player);
        }
        
        @Override
        public void startOpen(Player player) {
            container.startOpen(player);
        }
        
        @Override
        public void stopOpen(Player player) {
            container.stopOpen(player);
        }
        
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return container.canPlaceItem(slot, stack);
        }
    }
}