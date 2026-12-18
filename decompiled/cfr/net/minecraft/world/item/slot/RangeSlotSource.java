/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.slot;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.SlotProvider;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.inventory.SlotRanges;
import net.minecraft.world.item.slot.SlotCollection;
import net.minecraft.world.item.slot.SlotSource;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootContextArg;

public class RangeSlotSource
implements SlotSource {
    public static final MapCodec<RangeSlotSource> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)LootContextArg.ENTITY_OR_BLOCK.fieldOf("source")).forGetter(rangeSlotSource -> rangeSlotSource.source), ((MapCodec)SlotRanges.CODEC.fieldOf("slots")).forGetter(rangeSlotSource -> rangeSlotSource.slotRange)).apply((Applicative<RangeSlotSource, ?>)instance, RangeSlotSource::new));
    private final LootContextArg<Object> source;
    private final SlotRange slotRange;
    private static transient /* synthetic */ String kaLLemTYxI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RangeSlotSource(LootContextArg<Object> source, SlotRange slotRange) {
        this.source = source;
        this.slotRange = slotRange;
    }

    public MapCodec<RangeSlotSource> codec() {
        return MAP_CODEC;
    }

    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(this.source.contextParam());
    }

    @Override
    public final SlotCollection provide(LootContext context) {
        SlotCollection slotCollection;
        Object object = this.source.get(context);
        if (object instanceof SlotProvider) {
            SlotProvider slotProvider = (SlotProvider)object;
            slotCollection = slotProvider.getSlotsFromRange(this.slotRange.slots());
        } else {
            slotCollection = SlotCollection.EMPTY;
        }
        return slotCollection;
    }
}

