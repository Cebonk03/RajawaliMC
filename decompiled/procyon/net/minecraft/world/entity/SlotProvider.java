// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import java.util.List;
import java.util.Collection;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.function.IntFunction;
import net.minecraft.world.item.slot.SlotCollection;
import it.unimi.dsi.fastutil.ints.IntList;

public interface SlotProvider
{
    SlotAccess getSlot(final int p0);
    
    default SlotCollection getSlotsFromRange(final IntList slots) {
        final List<SlotAccess> list = slots.intStream().mapToObj((IntFunction<? extends SlotAccess>)this::getSlot).filter(Objects::nonNull).toList();
        return SlotCollection.of(list);
    }
}
