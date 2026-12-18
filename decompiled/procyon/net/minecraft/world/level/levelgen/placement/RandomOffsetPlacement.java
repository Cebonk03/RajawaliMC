// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;

public class RandomOffsetPlacement extends PlacementModifier
{
    public static final MapCodec<RandomOffsetPlacement> CODEC;
    private final IntProvider xzSpread;
    private final IntProvider ySpread;
    
    public static RandomOffsetPlacement of(final IntProvider xzSpread, final IntProvider ySpread) {
        return new RandomOffsetPlacement(xzSpread, ySpread);
    }
    
    public static RandomOffsetPlacement vertical(final IntProvider ySpread) {
        return new RandomOffsetPlacement(ConstantInt.of(0), ySpread);
    }
    
    public static RandomOffsetPlacement horizontal(final IntProvider xzSpread) {
        return new RandomOffsetPlacement(xzSpread, ConstantInt.of(0));
    }
    
    private RandomOffsetPlacement(final IntProvider xzSpread, final IntProvider ySpread) {
        this.xzSpread = xzSpread;
        this.ySpread = ySpread;
    }
    
    @Override
    public Stream<BlockPos> getPositions(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        final int i = pos.getX() + this.xzSpread.sample(random);
        final int i2 = pos.getY() + this.ySpread.sample(random);
        final int i3 = pos.getZ() + this.xzSpread.sample(random);
        return Stream.of(new BlockPos(i, i2, i3));
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.RANDOM_OFFSET;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(IntProvider.codec(-16, 16).fieldOf("xz_spread").forGetter(placement -> placement.xzSpread), IntProvider.codec(-16, 16).fieldOf("y_spread").forGetter(placement -> placement.ySpread)).apply(instance, RandomOffsetPlacement::new));
    }
}
