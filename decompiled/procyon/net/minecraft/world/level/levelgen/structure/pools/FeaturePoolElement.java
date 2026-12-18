// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pools;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import com.mojang.serialization.Codec;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.MapCodec;

public class FeaturePoolElement extends StructurePoolElement
{
    public static final MapCodec<FeaturePoolElement> CODEC;
    private static final Identifier DEFAULT_JIGSAW_NAME;
    private final Holder<PlacedFeature> feature;
    private final CompoundTag defaultJigsawNBT;
    
    protected FeaturePoolElement(final Holder<PlacedFeature> feature, final StructureTemplatePool.Projection projection) {
        super(projection);
        this.feature = feature;
        this.defaultJigsawNBT = this.fillDefaultJigsawNBT();
    }
    
    private CompoundTag fillDefaultJigsawNBT() {
        final CompoundTag compoundTag = new CompoundTag();
        compoundTag.store("name", Identifier.CODEC, FeaturePoolElement.DEFAULT_JIGSAW_NAME);
        compoundTag.putString("final_state", "minecraft:air");
        compoundTag.store("pool", JigsawBlockEntity.POOL_CODEC, Pools.EMPTY);
        compoundTag.store("target", Identifier.CODEC, JigsawBlockEntity.EMPTY_ID);
        compoundTag.store("joint", JigsawBlockEntity.JointType.CODEC, JigsawBlockEntity.JointType.ROLLABLE);
        return compoundTag;
    }
    
    @Override
    public Vec3i getSize(final StructureTemplateManager structureTemplateManager, final Rotation rotation) {
        return Vec3i.ZERO;
    }
    
    @Override
    public List<StructureTemplate.JigsawBlockInfo> getShuffledJigsawBlocks(final StructureTemplateManager structureTemplateManager, final BlockPos pos, final Rotation rotation, final RandomSource random) {
        return List.of(StructureTemplate.JigsawBlockInfo.of(new StructureTemplate.StructureBlockInfo(pos, ((StateHolder<O, BlockState>)Blocks.JIGSAW.defaultBlockState()).setValue(JigsawBlock.ORIENTATION, FrontAndTop.fromFrontAndTop(Direction.DOWN, Direction.SOUTH)), this.defaultJigsawNBT)));
    }
    
    @Override
    public BoundingBox getBoundingBox(final StructureTemplateManager structureTemplateManager, final BlockPos pos, final Rotation rotation) {
        final Vec3i size = this.getSize(structureTemplateManager, rotation);
        return new BoundingBox(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + size.getX(), pos.getY() + size.getY(), pos.getZ() + size.getZ());
    }
    
    @Override
    public boolean place(final StructureTemplateManager structureTemplateManager, final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final BlockPos offset, final BlockPos pos, final Rotation rotation, final BoundingBox box, final RandomSource random, final LiquidSettings liquidSettings, final boolean keepJigsaws) {
        return this.feature.value().place(level, generator, random, offset);
    }
    
    @Override
    public StructurePoolElementType<?> getType() {
        return StructurePoolElementType.FEATURE;
    }
    
    @Override
    public String toString() {
        return "Feature[" + String.valueOf(this.feature);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(PlacedFeature.CODEC.fieldOf("feature").forGetter(featurePoolElement -> featurePoolElement.feature), StructurePoolElement.projectionCodec()).apply(instance, FeaturePoolElement::new));
        DEFAULT_JIGSAW_NAME = Identifier.withDefaultNamespace("bottom");
    }
}
