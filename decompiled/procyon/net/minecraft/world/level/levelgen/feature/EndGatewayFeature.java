// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Iterator;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.EndGatewayConfiguration;

public class EndGatewayFeature extends Feature<EndGatewayConfiguration>
{
    public EndGatewayFeature(final Codec<EndGatewayConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<EndGatewayConfiguration> context) {
        final BlockPos blockPos = context.origin();
        final WorldGenLevel worldGenLevel = context.level();
        final EndGatewayConfiguration endGatewayConfiguration = context.config();
        for (final BlockPos blockPos2 : BlockPos.betweenClosed(blockPos.offset(-1, -2, -1), blockPos.offset(1, 2, 1))) {
            final boolean flag = blockPos2.getX() == blockPos.getX();
            final boolean flag2 = blockPos2.getY() == blockPos.getY();
            final boolean flag3 = blockPos2.getZ() == blockPos.getZ();
            final boolean flag4 = Math.abs(blockPos2.getY() - blockPos.getY()) == 2;
            if (flag && flag2 && flag3) {
                final BlockPos blockPos3 = blockPos2.immutable();
                this.setBlock(worldGenLevel, blockPos3, Blocks.END_GATEWAY.defaultBlockState());
                endGatewayConfiguration.getExit().ifPresent(pos -> {
                    final BlockEntity patt0$temp = worldGenLevel.getBlockEntity(blockPos2);
                    if (patt0$temp instanceof final TheEndGatewayBlockEntity theEndGatewayBlockEntity) {
                        theEndGatewayBlockEntity.setExitPosition(pos, endGatewayConfiguration.isExitExact());
                    }
                    return;
                });
            }
            else if (flag2) {
                this.setBlock(worldGenLevel, blockPos2, Blocks.AIR.defaultBlockState());
            }
            else if (flag4 && flag && flag3) {
                this.setBlock(worldGenLevel, blockPos2, Blocks.BEDROCK.defaultBlockState());
            }
            else if ((flag || flag3) && !flag4) {
                this.setBlock(worldGenLevel, blockPos2, Blocks.BEDROCK.defaultBlockState());
            }
            else {
                this.setBlock(worldGenLevel, blockPos2, Blocks.AIR.defaultBlockState());
            }
        }
        return true;
    }
}
