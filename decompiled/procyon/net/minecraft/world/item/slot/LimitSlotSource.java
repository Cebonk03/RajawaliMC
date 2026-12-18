// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.slot;

import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;

public class LimitSlotSource extends TransformedSlotSource
{
    public static final MapCodec<LimitSlotSource> MAP_CODEC;
    private final int limit;
    
    private LimitSlotSource(final SlotSource slotSource, final int limit) {
        super(slotSource);
        this.limit = limit;
    }
    
    @Override
    public MapCodec<LimitSlotSource> codec() {
        return LimitSlotSource.MAP_CODEC;
    }
    
    @Override
    protected SlotCollection transform(final SlotCollection slots) {
        return slots.limit(this.limit);
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> TransformedSlotSource.commonFields((RecordCodecBuilder.Instance<TransformedSlotSource>)instance).and((App<RecordCodecBuilder.Mu<TransformedSlotSource>, Integer>)ExtraCodecs.POSITIVE_INT.fieldOf("limit").forGetter(limitSlotSource -> limitSlotSource.limit)).apply(instance, LimitSlotSource::new));
    }
}
