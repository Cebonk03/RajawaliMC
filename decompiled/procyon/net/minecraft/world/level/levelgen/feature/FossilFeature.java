// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import org.apache.commons.lang3.mutable.MutableInt;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import java.util.List;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Rotation;
import com.mojang.serialization.Codec;

public class FossilFeature extends Feature<FossilFeatureConfiguration>
{
    public FossilFeature(final Codec<FossilFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<FossilFeatureConfiguration> context) {
        final RandomSource randomSource = context.random();
        final WorldGenLevel worldGenLevel = context.level();
        final BlockPos blockPos = context.origin();
        final Rotation random = Rotation.getRandom(randomSource);
        final FossilFeatureConfiguration fossilFeatureConfiguration = context.config();
        final int randomInt = randomSource.nextInt(fossilFeatureConfiguration.fossilStructures.size());
        final StructureTemplateManager structureManager = worldGenLevel.getLevel().getServer().getStructureManager();
        final StructureTemplate structureTemplate = structureManager.getOrCreate(fossilFeatureConfiguration.fossilStructures.get(randomInt));
        final StructureTemplate structureTemplate2 = structureManager.getOrCreate(fossilFeatureConfiguration.overlayStructures.get(randomInt));
        final ChunkPos chunkPos = new ChunkPos(blockPos);
        final BoundingBox boundingBox = new BoundingBox(chunkPos.getMinBlockX() - 16, worldGenLevel.getMinY(), chunkPos.getMinBlockZ() - 16, chunkPos.getMaxBlockX() + 16, worldGenLevel.getMaxY(), chunkPos.getMaxBlockZ() + 16);
        final StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings().setRotation(random).setBoundingBox(boundingBox).setRandom(randomSource);
        final Vec3i size = structureTemplate.getSize(random);
        final BlockPos blockPos2 = blockPos.offset(-size.getX() / 2, 0, -size.getZ() / 2);
        int y = blockPos.getY();
        for (int i = 0; i < size.getX(); ++i) {
            for (int i2 = 0; i2 < size.getZ(); ++i2) {
                y = Math.min(y, worldGenLevel.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, blockPos2.getX() + i, blockPos2.getZ() + i2));
            }
        }
        int i = Math.max(y - 15 - randomSource.nextInt(10), worldGenLevel.getMinY() + 10);
        final BlockPos zeroPositionWithTransform = structureTemplate.getZeroPositionWithTransform(blockPos2.atY(i), Mirror.NONE, random);
        if (countEmptyCorners(worldGenLevel, structureTemplate.getBoundingBox(structurePlaceSettings, zeroPositionWithTransform)) > fossilFeatureConfiguration.maxEmptyCornersAllowed) {
            return false;
        }
        structurePlaceSettings.clearProcessors();
        final List<StructureProcessor> list = fossilFeatureConfiguration.fossilProcessors.value().list();
        final StructurePlaceSettings obj = structurePlaceSettings;
        Objects.requireNonNull(obj);
        list.forEach(obj::addProcessor);
        structureTemplate.placeInWorld(worldGenLevel, zeroPositionWithTransform, zeroPositionWithTransform, structurePlaceSettings, randomSource, 260);
        structurePlaceSettings.clearProcessors();
        final List<StructureProcessor> list2 = fossilFeatureConfiguration.overlayProcessors.value().list();
        final StructurePlaceSettings obj2 = structurePlaceSettings;
        Objects.requireNonNull(obj2);
        list2.forEach(obj2::addProcessor);
        structureTemplate2.placeInWorld(worldGenLevel, zeroPositionWithTransform, zeroPositionWithTransform, structurePlaceSettings, randomSource, 260);
        return true;
    }
    
    private static int countEmptyCorners(final WorldGenLevel level, final BoundingBox boundingBox) {
        final MutableInt mutableInt = new MutableInt(0);
        boundingBox.forAllCorners(blockPos -> {
            final BlockState blockState = level.getBlockState(blockPos);
            if (blockState.isAir() || blockState.is(Blocks.LAVA) || blockState.is(Blocks.WATER)) {
                mutableInt.add(1);
            }
            return;
        });
        return mutableInt.intValue();
    }
}
