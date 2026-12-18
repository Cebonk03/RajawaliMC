/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.EndGatewayConfiguration;

public class EndGatewayFeature
extends Feature<EndGatewayConfiguration> {
    private static transient /* synthetic */ String oQbWEDlogQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EndGatewayFeature(Codec<EndGatewayConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<EndGatewayConfiguration> context) {
        BlockPos blockPos = context.origin();
        WorldGenLevel worldGenLevel = context.level();
        EndGatewayConfiguration endGatewayConfiguration = context.config();
        for (BlockPos blockPos1 : BlockPos.betweenClosed(blockPos.offset(-1, -2, -1), blockPos.offset(1, 2, 1))) {
            boolean flag3;
            boolean flag = blockPos1.getX() == blockPos.getX();
            boolean flag1 = blockPos1.getY() == blockPos.getY();
            boolean flag2 = blockPos1.getZ() == blockPos.getZ();
            boolean bl = flag3 = Math.abs(blockPos1.getY() - blockPos.getY()) == 2;
            if (flag && flag1 && flag2) {
                BlockPos blockPos2 = blockPos1.immutable();
                this.setBlock(worldGenLevel, blockPos2, Blocks.END_GATEWAY.defaultBlockState());
                endGatewayConfiguration.getExit().ifPresent(pos -> {
                    BlockEntity patt0$temp = worldGenLevel.getBlockEntity(blockPos2);
                    if (patt0$temp instanceof TheEndGatewayBlockEntity) {
                        TheEndGatewayBlockEntity theEndGatewayBlockEntity = (TheEndGatewayBlockEntity)patt0$temp;
                        theEndGatewayBlockEntity.setExitPosition((BlockPos)pos, endGatewayConfiguration.isExitExact());
                    }
                });
                continue;
            }
            if (flag1) {
                this.setBlock(worldGenLevel, blockPos1, Blocks.AIR.defaultBlockState());
                continue;
            }
            if (flag3 && flag && flag2) {
                this.setBlock(worldGenLevel, blockPos1, Blocks.BEDROCK.defaultBlockState());
                continue;
            }
            if ((flag || flag2) && !flag3) {
                this.setBlock(worldGenLevel, blockPos1, Blocks.BEDROCK.defaultBlockState());
                continue;
            }
            this.setBlock(worldGenLevel, blockPos1, Blocks.AIR.defaultBlockState());
        }
        return true;
    }
}

