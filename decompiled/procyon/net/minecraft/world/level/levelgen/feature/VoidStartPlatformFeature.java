// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class VoidStartPlatformFeature extends Feature<NoneFeatureConfiguration>
{
    private static final BlockPos PLATFORM_OFFSET;
    private static final ChunkPos PLATFORM_ORIGIN_CHUNK;
    private static final int PLATFORM_RADIUS = 16;
    private static final int PLATFORM_RADIUS_CHUNKS = 1;
    
    public VoidStartPlatformFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    private static int checkerboardDistance(final int firstX, final int firstZ, final int secondX, final int secondZ) {
        return Math.max(Math.abs(firstX - secondX), Math.abs(firstZ - secondZ));
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        final WorldGenLevel worldGenLevel = context.level();
        final ChunkPos chunkPos = new ChunkPos(context.origin());
        if (checkerboardDistance(chunkPos.x, chunkPos.z, VoidStartPlatformFeature.PLATFORM_ORIGIN_CHUNK.x, VoidStartPlatformFeature.PLATFORM_ORIGIN_CHUNK.z) > 1) {
            return true;
        }
        final BlockPos blockPos = VoidStartPlatformFeature.PLATFORM_OFFSET.atY(context.origin().getY() + VoidStartPlatformFeature.PLATFORM_OFFSET.getY());
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int blockZ = chunkPos.getMinBlockZ(); blockZ <= chunkPos.getMaxBlockZ(); ++blockZ) {
            for (int blockX = chunkPos.getMinBlockX(); blockX <= chunkPos.getMaxBlockX(); ++blockX) {
                if (checkerboardDistance(blockPos.getX(), blockPos.getZ(), blockX, blockZ) <= 16) {
                    mutableBlockPos.set(blockX, blockPos.getY(), blockZ);
                    if (mutableBlockPos.equals(blockPos)) {
                        worldGenLevel.setBlock(mutableBlockPos, Blocks.COBBLESTONE.defaultBlockState(), 2);
                    }
                    else {
                        worldGenLevel.setBlock(mutableBlockPos, Blocks.STONE.defaultBlockState(), 2);
                    }
                }
            }
        }
        return true;
    }
    
    static {
        PLATFORM_OFFSET = new BlockPos(8, 3, 8);
        PLATFORM_ORIGIN_CHUNK = new ChunkPos(VoidStartPlatformFeature.PLATFORM_OFFSET);
    }
}
