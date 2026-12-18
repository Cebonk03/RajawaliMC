// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;

public class CountPlacement extends RepeatingPlacement
{
    public static final MapCodec<CountPlacement> CODEC;
    private final IntProvider count;
    
    private CountPlacement(final IntProvider count) {
        this.count = count;
    }
    
    public static CountPlacement of(final IntProvider count) {
        return new CountPlacement(count);
    }
    
    public static CountPlacement of(final int count) {
        return of(ConstantInt.of(count));
    }
    
    @Override
    protected int count(final RandomSource random, final BlockPos pos) {
        return this.count.sample(random);
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.COUNT;
    }
    
    static {
        CODEC = IntProvider.codec(0, 256).fieldOf("count").xmap((Function<? super IntProvider, ? extends CountPlacement>)CountPlacement::new, placement -> placement.count);
    }
}
