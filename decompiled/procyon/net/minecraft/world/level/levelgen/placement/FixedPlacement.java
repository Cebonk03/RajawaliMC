// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.core.SectionPos;
import java.util.stream.Stream;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import java.util.List;
import com.mojang.serialization.MapCodec;

public class FixedPlacement extends PlacementModifier
{
    public static final MapCodec<FixedPlacement> CODEC;
    private final List<BlockPos> positions;
    
    public static FixedPlacement of(final BlockPos... positions) {
        return new FixedPlacement(List.of(positions));
    }
    
    private FixedPlacement(final List<BlockPos> positions) {
        this.positions = positions;
    }
    
    @Override
    public Stream<BlockPos> getPositions(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        final int sectionPosX = SectionPos.blockToSectionCoord(pos.getX());
        final int sectionPosZ = SectionPos.blockToSectionCoord(pos.getZ());
        boolean flag = false;
        for (final BlockPos blockPos : this.positions) {
            if (isSameChunk(sectionPosX, sectionPosZ, blockPos)) {
                flag = true;
                break;
            }
        }
        return flag ? this.positions.stream().filter(pos1 -> isSameChunk(sectionPosX, sectionPosZ, pos1)) : Stream.empty();
    }
    
    private static boolean isSameChunk(final int x, final int z, final BlockPos pos) {
        return x == SectionPos.blockToSectionCoord(pos.getX()) && z == SectionPos.blockToSectionCoord(pos.getZ());
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.FIXED_PLACEMENT;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockPos.CODEC.listOf().fieldOf("positions").forGetter(placement -> placement.positions)).apply(instance, FixedPlacement::new));
    }
}
