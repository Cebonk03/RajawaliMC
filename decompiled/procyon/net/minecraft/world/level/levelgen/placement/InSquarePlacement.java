// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;

public class InSquarePlacement extends PlacementModifier
{
    private static final InSquarePlacement INSTANCE;
    public static final MapCodec<InSquarePlacement> CODEC;
    
    public static InSquarePlacement spread() {
        return InSquarePlacement.INSTANCE;
    }
    
    @Override
    public Stream<BlockPos> getPositions(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        final int i = random.nextInt(16) + pos.getX();
        final int i2 = random.nextInt(16) + pos.getZ();
        return Stream.of(new BlockPos(i, pos.getY(), i2));
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.IN_SQUARE;
    }
    
    static {
        INSTANCE = new InSquarePlacement();
        CODEC = MapCodec.unit(() -> InSquarePlacement.INSTANCE);
    }
}
