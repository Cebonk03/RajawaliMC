// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.network.HashedPatchMap;
import net.minecraft.network.HashedStack;
import net.minecraft.world.item.ItemStack;

public interface RemoteSlot
{
    public static final RemoteSlot PLACEHOLDER = new RemoteSlot() {
        @Override
        public void receive(final HashedStack stack) {
        }
        
        @Override
        public void force(final ItemStack stack) {
        }
        
        @Override
        public boolean matches(final ItemStack stack) {
            return true;
        }
    };
    
    void force(final ItemStack p0);
    
    void receive(final HashedStack p0);
    
    boolean matches(final ItemStack p0);
    
    public static class Synchronized implements RemoteSlot
    {
        private final HashedPatchMap.HashGenerator hasher;
        private ItemStack remoteStack;
        private HashedStack remoteHash;
        
        public Synchronized(final HashedPatchMap.HashGenerator hasher) {
            this.remoteStack = null;
            this.remoteHash = null;
            this.hasher = hasher;
        }
        
        @Override
        public void force(final ItemStack stack) {
            this.remoteStack = stack.copy();
            this.remoteHash = null;
        }
        
        @Override
        public void receive(final HashedStack stack) {
            this.remoteStack = null;
            this.remoteHash = stack;
        }
        
        @Override
        public boolean matches(final ItemStack stack) {
            if (this.remoteStack != null) {
                return ItemStack.matches(this.remoteStack, stack);
            }
            if (this.remoteHash != null && this.remoteHash.matches(stack, this.hasher)) {
                this.remoteStack = stack.copy();
                return true;
            }
            return false;
        }
        
        public void copyFrom(final Synchronized other) {
            this.remoteStack = other.remoteStack;
            this.remoteHash = other.remoteHash;
        }
    }
}
