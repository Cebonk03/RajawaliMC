/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.slot;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.slot.SlotCollection;
import net.minecraft.world.item.slot.SlotSource;
import net.minecraft.world.level.storage.loot.LootContext;

public record EmptySlotSource() implements SlotSource
{
    public static final MapCodec<EmptySlotSource> MAP_CODEC = MapCodec.unit(new EmptySlotSource());
    private static transient /* synthetic */ String wpzGnRkWYp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MapCodec<EmptySlotSource> codec() {
        return MAP_CODEC;
    }

    @Override
    public SlotCollection provide(LootContext context) {
        return SlotCollection.EMPTY;
    }
}

