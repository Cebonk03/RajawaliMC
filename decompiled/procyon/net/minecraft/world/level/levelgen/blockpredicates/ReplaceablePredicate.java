// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Vec3i;
import com.mojang.serialization.MapCodec;

class ReplaceablePredicate extends StateTestingPredicate
{
    public static final MapCodec<ReplaceablePredicate> CODEC;
    
    public ReplaceablePredicate(final Vec3i offset) {
        super(offset);
    }
    
    @Override
    protected boolean test(final BlockState state) {
        return state.canBeReplaced();
    }
    
    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.REPLACEABLE;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> StateTestingPredicate.stateTestingCodec((RecordCodecBuilder.Instance<StateTestingPredicate>)instance).apply(instance, ReplaceablePredicate::new));
    }
}
