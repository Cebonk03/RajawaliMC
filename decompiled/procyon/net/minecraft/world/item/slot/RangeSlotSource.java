// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.slot;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.inventory.SlotRanges;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.SlotProvider;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.level.storage.loot.LootContextArg;
import com.mojang.serialization.MapCodec;

public class RangeSlotSource implements SlotSource
{
    public static final MapCodec<RangeSlotSource> MAP_CODEC;
    private final LootContextArg<Object> source;
    private final SlotRange slotRange;
    
    private RangeSlotSource(final LootContextArg<Object> source, final SlotRange slotRange) {
        this.source = source;
        this.slotRange = slotRange;
    }
    
    @Override
    public MapCodec<RangeSlotSource> codec() {
        return RangeSlotSource.MAP_CODEC;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(this.source.contextParam());
    }
    
    @Override
    public final SlotCollection provide(final LootContext context) {
        final SlotProvider value = this.source.get(context);
        SlotCollection collection;
        if (value instanceof SlotProvider) {
            final SlotProvider slotProvider = value;
            collection = slotProvider.getSlotsFromRange(this.slotRange.slots());
        }
        else {
            collection = SlotCollection.EMPTY;
        }
        return collection;
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LootContextArg.ENTITY_OR_BLOCK.fieldOf("source").forGetter(rangeSlotSource -> rangeSlotSource.source), SlotRanges.CODEC.fieldOf("slots").forGetter(rangeSlotSource -> rangeSlotSource.slotRange)).apply(instance, RangeSlotSource::new));
    }
}
