// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Vec3i;
import com.mojang.serialization.MapCodec;

public class WouldSurvivePredicate implements BlockPredicate
{
    public static final MapCodec<WouldSurvivePredicate> CODEC;
    private final Vec3i offset;
    private final BlockState state;
    
    protected WouldSurvivePredicate(final Vec3i offset, final BlockState state) {
        this.offset = offset;
        this.state = state;
    }
    
    @Override
    public boolean test(final WorldGenLevel level, final BlockPos pos) {
        return this.state.canSurvive(level, pos.offset(this.offset));
    }
    
    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.WOULD_SURVIVE;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Vec3i.offsetCodec(16).optionalFieldOf("offset", Vec3i.ZERO).forGetter(wouldSurvivePredicate -> wouldSurvivePredicate.offset), BlockState.CODEC.fieldOf("state").forGetter(wouldSurvivePredicate -> wouldSurvivePredicate.state)).apply(instance, WouldSurvivePredicate::new));
    }
}
