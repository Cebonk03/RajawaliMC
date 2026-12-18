/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

public class FixedPlacement
extends PlacementModifier {
    public static final MapCodec<FixedPlacement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)BlockPos.CODEC.listOf().fieldOf("positions")).forGetter(placement -> placement.positions)).apply((Applicative<FixedPlacement, ?>)instance, FixedPlacement::new));
    private final List<BlockPos> positions;
    private static transient /* synthetic */ String petOfobafa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static FixedPlacement of(BlockPos ... positions) {
        return new FixedPlacement(List.of(positions));
    }

    private FixedPlacement(List<BlockPos> positions) {
        this.positions = positions;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        int sectionPosX = SectionPos.blockToSectionCoord(pos.getX());
        int sectionPosZ = SectionPos.blockToSectionCoord(pos.getZ());
        boolean flag = false;
        for (BlockPos blockPos : this.positions) {
            if (!FixedPlacement.isSameChunk(sectionPosX, sectionPosZ, blockPos)) continue;
            flag = true;
            break;
        }
        return !flag ? Stream.empty() : this.positions.stream().filter(pos1 -> FixedPlacement.isSameChunk(sectionPosX, sectionPosZ, pos1));
    }

    private static boolean isSameChunk(int x, int z, BlockPos pos) {
        return x == SectionPos.blockToSectionCoord(pos.getX()) && z == SectionPos.blockToSectionCoord(pos.getZ());
    }

    @Override
    public PlacementModifierType<?> type() {
        return PlacementModifierType.FIXED_PLACEMENT;
    }
}

