// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.slot;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.advancements.criterion.ItemPredicate;
import com.mojang.serialization.MapCodec;

public class FilteredSlotSource extends TransformedSlotSource
{
    public static final MapCodec<FilteredSlotSource> MAP_CODEC;
    private final ItemPredicate filter;
    
    private FilteredSlotSource(final SlotSource slotSource, final ItemPredicate filter) {
        super(slotSource);
        this.filter = filter;
    }
    
    @Override
    public MapCodec<FilteredSlotSource> codec() {
        return FilteredSlotSource.MAP_CODEC;
    }
    
    @Override
    protected SlotCollection transform(final SlotCollection slots) {
        return slots.filter(this.filter);
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> TransformedSlotSource.commonFields((RecordCodecBuilder.Instance<TransformedSlotSource>)instance).and((App<RecordCodecBuilder.Mu<TransformedSlotSource>, ItemPredicate>)ItemPredicate.CODEC.fieldOf("item_filter").forGetter(filteredSlotSource -> filteredSlotSource.filter)).apply(instance, FilteredSlotSource::new));
    }
}
