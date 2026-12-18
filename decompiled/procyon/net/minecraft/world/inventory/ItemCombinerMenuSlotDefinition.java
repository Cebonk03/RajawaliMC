// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import java.util.ArrayList;
import java.util.List;

public class ItemCombinerMenuSlotDefinition
{
    private final List<SlotDefinition> slots;
    private final SlotDefinition resultSlot;
    
    ItemCombinerMenuSlotDefinition(final List<SlotDefinition> slots, final SlotDefinition resultSlot) {
        if (!slots.isEmpty() && !resultSlot.equals(SlotDefinition.EMPTY)) {
            this.slots = slots;
            this.resultSlot = resultSlot;
            return;
        }
        throw new IllegalArgumentException("Need to define both inputSlots and resultSlot");
    }
    
    public static Builder create() {
        return new Builder();
    }
    
    public SlotDefinition getSlot(final int slot) {
        return this.slots.get(slot);
    }
    
    public SlotDefinition getResultSlot() {
        return this.resultSlot;
    }
    
    public List<SlotDefinition> getSlots() {
        return this.slots;
    }
    
    public int getNumOfInputSlots() {
        return this.slots.size();
    }
    
    public int getResultSlotIndex() {
        return this.getNumOfInputSlots();
    }
    
    public static class Builder
    {
        private final List<SlotDefinition> inputSlots;
        private SlotDefinition resultSlot;
        
        public Builder() {
            this.inputSlots = new ArrayList<SlotDefinition>();
            this.resultSlot = SlotDefinition.EMPTY;
        }
        
        public Builder withSlot(final int slotIndex, final int x, final int y, final Predicate<ItemStack> mayPlace) {
            this.inputSlots.add(new SlotDefinition(slotIndex, x, y, mayPlace));
            return this;
        }
        
        public Builder withResultSlot(final int slotIndex, final int x, final int y) {
            this.resultSlot = new SlotDefinition(slotIndex, x, y, stack -> false);
            return this;
        }
        
        public ItemCombinerMenuSlotDefinition build() {
            final int size = this.inputSlots.size();
            for (int i = 0; i < size; ++i) {
                final SlotDefinition slotDefinition = this.inputSlots.get(i);
                if (slotDefinition.slotIndex != i) {
                    throw new IllegalArgumentException("Expected input slots to have continous indexes");
                }
            }
            if (this.resultSlot.slotIndex != size) {
                throw new IllegalArgumentException("Expected result slot index to follow last input slot");
            }
            return new ItemCombinerMenuSlotDefinition(this.inputSlots, this.resultSlot);
        }
    }
    
    record SlotDefinition(int slotIndex, int x, int y, Predicate<ItemStack> mayPlace) {
        static final SlotDefinition EMPTY;
        
        static {
            EMPTY = new SlotDefinition(0, 0, 0, stack -> true);
        }
    }
}
