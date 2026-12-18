// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import com.mojang.serialization.MapCodec;

public class HeightmapPlacement extends PlacementModifier
{
    public static final MapCodec<HeightmapPlacement> CODEC;
    private final Heightmap.Types heightmap;
    
    private HeightmapPlacement(final Heightmap.Types heightmap) {
        this.heightmap = heightmap;
    }
    
    public static HeightmapPlacement onHeightmap(final Heightmap.Types heightmap) {
        return new HeightmapPlacement(heightmap);
    }
    
    @Override
    public Stream<BlockPos> getPositions(final PlacementContext context, final RandomSource random, final BlockPos pos) {
        final int x = pos.getX();
        final int z = pos.getZ();
        final int height = context.getHeight(this.heightmap, x, z);
        return (height > context.getMinY()) ? Stream.of(new BlockPos(x, height, z)) : Stream.of(new BlockPos[0]);
    }
    
    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.HEIGHTMAP;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Heightmap.Types.CODEC.fieldOf("heightmap").forGetter(placement -> placement.heightmap)).apply(instance, HeightmapPlacement::new));
    }
}
