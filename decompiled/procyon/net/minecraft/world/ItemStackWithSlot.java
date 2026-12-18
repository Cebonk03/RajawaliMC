// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;

record ItemStackWithSlot(int slot, ItemStack stack) {
    public static final Codec<ItemStackWithSlot> CODEC;
    
    public boolean isValidInContainer(final int numSlots) {
        return this.slot >= 0 && this.slot < numSlots;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.UNSIGNED_BYTE.fieldOf("Slot").orElse(0).forGetter(ItemStackWithSlot::slot), ItemStack.MAP_CODEC.forGetter(ItemStackWithSlot::stack)).apply(instance, ItemStackWithSlot::new));
    }
}
