// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blockpredicates;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;

public class HasSturdyFacePredicate implements BlockPredicate
{
    private final Vec3i offset;
    private final Direction direction;
    public static final MapCodec<HasSturdyFacePredicate> CODEC;
    
    public HasSturdyFacePredicate(final Vec3i offset, final Direction direction) {
        this.offset = offset;
        this.direction = direction;
    }
    
    @Override
    public boolean test(final WorldGenLevel level, final BlockPos pos) {
        final BlockPos blockPos = pos.offset(this.offset);
        return level.getBlockState(blockPos).isFaceSturdy(level, blockPos, this.direction);
    }
    
    @Override
    public BlockPredicateType<?> type() {
        return BlockPredicateType.HAS_STURDY_FACE;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Vec3i.offsetCodec(16).optionalFieldOf("offset", Vec3i.ZERO).forGetter(hasSturdyFacePredicate -> hasSturdyFacePredicate.offset), Direction.CODEC.fieldOf("direction").forGetter(hasSturdyFacePredicate -> hasSturdyFacePredicate.direction)).apply(instance, HasSturdyFacePredicate::new));
    }
}
