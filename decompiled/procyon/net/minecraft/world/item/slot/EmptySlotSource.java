// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.slot;

import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;

record EmptySlotSource() implements SlotSource {
    public static final MapCodec<EmptySlotSource> MAP_CODEC;
    
    @Override
    public MapCodec<EmptySlotSource> codec() {
        return EmptySlotSource.MAP_CODEC;
    }
    
    @Override
    public SlotCollection provide(final LootContext context) {
        return SlotCollection.EMPTY;
    }
    
    static {
        MAP_CODEC = MapCodec.unit(new EmptySlotSource());
    }
}
