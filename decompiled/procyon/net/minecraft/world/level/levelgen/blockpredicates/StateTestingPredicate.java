// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;

public abstract class StateTestingPredicate implements BlockPredicate
{
    protected final Vec3i offset;
    
    protected static <P extends StateTestingPredicate> Products.P1<RecordCodecBuilder.Mu<P>, Vec3i> stateTestingCodec(final RecordCodecBuilder.Instance<P> instance) {
        return instance.group((App<RecordCodecBuilder.Mu<P>, Vec3i>)Vec3i.offsetCodec(16).optionalFieldOf("offset", Vec3i.ZERO).forGetter(stateTestingPredicate -> stateTestingPredicate.offset));
    }
    
    protected StateTestingPredicate(final Vec3i offset) {
        this.offset = offset;
    }
    
    @Override
    public final boolean test(final WorldGenLevel level, final BlockPos pos) {
        return this.test(level.getBlockState(pos.offset(this.offset)));
    }
    
    protected abstract boolean test(final BlockState p0);
}
