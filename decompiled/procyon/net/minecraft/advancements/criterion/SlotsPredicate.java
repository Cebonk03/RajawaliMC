// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.Function;
import net.minecraft.world.inventory.SlotRanges;
import net.minecraft.world.entity.SlotAccess;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Iterator;
import net.minecraft.world.entity.SlotProvider;
import com.mojang.serialization.Codec;
import net.minecraft.world.inventory.SlotRange;
import java.util.Map;

record SlotsPredicate(Map<SlotRange, ItemPredicate> slots) {
    public static final Codec<SlotsPredicate> CODEC;
    
    public boolean matches(final SlotProvider slotProvider) {
        for (final Map.Entry<SlotRange, ItemPredicate> entry : this.slots.entrySet()) {
            if (!matchSlots(slotProvider, entry.getValue(), entry.getKey().slots())) {
                return false;
            }
        }
        return true;
    }
    
    private static boolean matchSlots(final SlotProvider slotProvider, final ItemPredicate predicate, final IntList slots) {
        for (int i = 0; i < slots.size(); ++i) {
            final int _int = slots.getInt(i);
            final SlotAccess slot = slotProvider.getSlot(_int);
            if (slot != null && predicate.test(slot.get())) {
                return true;
            }
        }
        return false;
    }
    
    static {
        CODEC = Codec.unboundedMap(SlotRanges.CODEC, ItemPredicate.CODEC).xmap((Function<? super Object, ? extends SlotsPredicate>)SlotsPredicate::new, (Function<? super SlotsPredicate, ?>)SlotsPredicate::slots);
    }
}
