// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.util.StringRepresentable;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockMatchTest;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlackstoneReplaceProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.LavaSubmergedBlockProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProtectedBlockProcessor;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockAgeProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.block.Blocks;
import com.google.common.collect.Lists;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Dynamic;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;

public class RuinedPortalPiece extends TemplateStructurePiece
{
    private static final float PROBABILITY_OF_GOLD_GONE = 0.3f;
    private static final float PROBABILITY_OF_MAGMA_INSTEAD_OF_NETHERRACK = 0.07f;
    private static final float PROBABILITY_OF_MAGMA_INSTEAD_OF_LAVA = 0.2f;
    private final VerticalPlacement verticalPlacement;
    private final Properties properties;
    
    public RuinedPortalPiece(final StructureTemplateManager structureTemplateManager, final BlockPos templatePosition, final VerticalPlacement verticalPlacement, final Properties properties, final Identifier location, final StructureTemplate template, final Rotation rotation, final Mirror mirror, final BlockPos pivotPos) {
        super(StructurePieceType.RUINED_PORTAL, 0, structureTemplateManager, location, location.toString(), makeSettings(mirror, rotation, verticalPlacement, pivotPos, properties), templatePosition);
        this.verticalPlacement = verticalPlacement;
        this.properties = properties;
    }
    
    public RuinedPortalPiece(final StructureTemplateManager structureTemplateManager, final CompoundTag tag) {
        super(StructurePieceType.RUINED_PORTAL, tag, structureTemplateManager, identifier -> makeSettings(structureTemplateManager, tag, identifier));
        this.verticalPlacement = tag.read("VerticalPlacement", VerticalPlacement.CODEC).orElseThrow();
        this.properties = tag.read("Properties", Properties.CODEC).orElseThrow();
    }
    
    @Override
    protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.store("Rotation", Rotation.LEGACY_CODEC, super.placeSettings.getRotation());
        tag.store("Mirror", Mirror.LEGACY_CODEC, super.placeSettings.getMirror());
        tag.store("VerticalPlacement", VerticalPlacement.CODEC, this.verticalPlacement);
        tag.store("Properties", Properties.CODEC, this.properties);
    }
    
    private static StructurePlaceSettings makeSettings(final StructureTemplateManager structureTemplateManager, final CompoundTag tag, final Identifier location) {
        final StructureTemplate structureTemplate = structureTemplateManager.getOrCreate(location);
        final BlockPos blockPos = new BlockPos(structureTemplate.getSize().getX() / 2, 0, structureTemplate.getSize().getZ() / 2);
        return makeSettings(tag.read("Mirror", Mirror.LEGACY_CODEC).orElseThrow(), tag.read("Rotation", Rotation.LEGACY_CODEC).orElseThrow(), tag.read("VerticalPlacement", VerticalPlacement.CODEC).orElseThrow(), blockPos, Properties.CODEC.parse(new Dynamic<Object>((DynamicOps<Object>)NbtOps.INSTANCE, tag.get("Properties"))).getPartialOrThrow());
    }
    
    private static StructurePlaceSettings makeSettings(final Mirror mirror, final Rotation rotation, final VerticalPlacement verticalPlacement, final BlockPos pos, final Properties properties) {
        final BlockIgnoreProcessor blockIgnoreProcessor = properties.airPocket ? BlockIgnoreProcessor.STRUCTURE_BLOCK : BlockIgnoreProcessor.STRUCTURE_AND_AIR;
        final List<ProcessorRule> list = (List<ProcessorRule>)Lists.newArrayList();
        list.add(getBlockReplaceRule(Blocks.GOLD_BLOCK, 0.3f, Blocks.AIR));
        list.add(getLavaProcessorRule(verticalPlacement, properties));
        if (!properties.cold) {
            list.add(getBlockReplaceRule(Blocks.NETHERRACK, 0.07f, Blocks.MAGMA_BLOCK));
        }
        final StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings().setRotation(rotation).setMirror(mirror).setRotationPivot(pos).addProcessor(blockIgnoreProcessor).addProcessor(new RuleProcessor(list)).addProcessor(new BlockAgeProcessor(properties.mossiness)).addProcessor(new ProtectedBlockProcessor(BlockTags.FEATURES_CANNOT_REPLACE)).addProcessor(new LavaSubmergedBlockProcessor());
        if (properties.replaceWithBlackstone) {
            structurePlaceSettings.addProcessor(BlackstoneReplaceProcessor.INSTANCE);
        }
        return structurePlaceSettings;
    }
    
    private static ProcessorRule getLavaProcessorRule(final VerticalPlacement verticalPlacement, final Properties properties) {
        if (verticalPlacement == VerticalPlacement.ON_OCEAN_FLOOR) {
            return getBlockReplaceRule(Blocks.LAVA, Blocks.MAGMA_BLOCK);
        }
        return properties.cold ? getBlockReplaceRule(Blocks.LAVA, Blocks.NETHERRACK) : getBlockReplaceRule(Blocks.LAVA, 0.2f, Blocks.MAGMA_BLOCK);
    }
    
    @Override
    public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
        final BoundingBox boundingBox = super.template.getBoundingBox(super.placeSettings, super.templatePosition);
        if (box.isInside(boundingBox.getCenter())) {
            box.encapsulate(boundingBox);
            super.postProcess(level, structureManager, generator, random, box, chunkPos, pos);
            this.spreadNetherrack(random, level);
            this.addNetherrackDripColumnsBelowPortal(random, level);
            if (this.properties.vines || this.properties.overgrown) {
                BlockPos.betweenClosedStream(this.getBoundingBox()).forEach(blockPos -> {
                    if (this.properties.vines) {
                        this.maybeAddVines(random, level, blockPos);
                    }
                    if (this.properties.overgrown) {
                        this.maybeAddLeavesAbove(random, level, blockPos);
                    }
                });
            }
        }
    }
    
    @Override
    protected void handleDataMarker(final String name, final BlockPos pos, final ServerLevelAccessor level, final RandomSource random, final BoundingBox box) {
    }
    
    private void maybeAddVines(final RandomSource random, final LevelAccessor level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        if (!blockState.isAir() && !blockState.is(Blocks.VINE)) {
            final Direction randomHorizontalDirection = StructurePiece.getRandomHorizontalDirection(random);
            final BlockPos blockPos = pos.relative(randomHorizontalDirection);
            final BlockState blockState2 = level.getBlockState(blockPos);
            if (blockState2.isAir() && Block.isFaceFull(blockState.getCollisionShape(level, pos), randomHorizontalDirection)) {
                final BooleanProperty propertyForFace = VineBlock.getPropertyForFace(randomHorizontalDirection.getOpposite());
                level.setBlock(blockPos, ((StateHolder<O, BlockState>)Blocks.VINE.defaultBlockState()).setValue((Property<Comparable>)propertyForFace, true), 3);
            }
        }
    }
    
    private void maybeAddLeavesAbove(final RandomSource random, final LevelAccessor level, final BlockPos pos) {
        if (random.nextFloat() < 0.5f && level.getBlockState(pos).is(Blocks.NETHERRACK) && level.getBlockState(pos.above()).isAir()) {
            level.setBlock(pos.above(), ((StateHolder<O, BlockState>)Blocks.JUNGLE_LEAVES.defaultBlockState()).setValue((Property<Comparable>)LeavesBlock.PERSISTENT, true), 3);
        }
    }
    
    private void addNetherrackDripColumnsBelowPortal(final RandomSource random, final LevelAccessor level) {
        for (int i = super.boundingBox.minX() + 1; i < super.boundingBox.maxX(); ++i) {
            for (int i2 = super.boundingBox.minZ() + 1; i2 < super.boundingBox.maxZ(); ++i2) {
                final BlockPos blockPos = new BlockPos(i, super.boundingBox.minY(), i2);
                if (level.getBlockState(blockPos).is(Blocks.NETHERRACK)) {
                    this.addNetherrackDripColumn(random, level, blockPos.below());
                }
            }
        }
    }
    
    private void addNetherrackDripColumn(final RandomSource random, final LevelAccessor level, final BlockPos pos) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        this.placeNetherrackOrMagma(random, level, mutableBlockPos);
        int i = 8;
        while (i > 0 && random.nextFloat() < 0.5f) {
            mutableBlockPos.move(Direction.DOWN);
            --i;
            this.placeNetherrackOrMagma(random, level, mutableBlockPos);
        }
    }
    
    private void spreadNetherrack(final RandomSource random, final LevelAccessor level) {
        final boolean flag = this.verticalPlacement == VerticalPlacement.ON_LAND_SURFACE || this.verticalPlacement == VerticalPlacement.ON_OCEAN_FLOOR;
        final BlockPos center = super.boundingBox.getCenter();
        final int x = center.getX();
        final int z = center.getZ();
        final float[] floats = { 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 0.9f, 0.9f, 0.8f, 0.7f, 0.6f, 0.4f, 0.2f };
        final int i = floats.length;
        final int i2 = (super.boundingBox.getXSpan() + super.boundingBox.getZSpan()) / 2;
        final int randomInt = random.nextInt(Math.max(1, 8 - i2 / 2));
        final int i3 = 3;
        final BlockPos.MutableBlockPos mutableBlockPos = BlockPos.ZERO.mutable();
        for (int i4 = x - i; i4 <= x + i; ++i4) {
            for (int i5 = z - i; i5 <= z + i; ++i5) {
                final int i6 = Math.abs(i4 - x) + Math.abs(i5 - z);
                final int max = Math.max(0, i6 + randomInt);
                if (max < i) {
                    final float f = floats[max];
                    if (random.nextDouble() < f) {
                        final int surfaceY = getSurfaceY(level, i4, i5, this.verticalPlacement);
                        final int i7 = flag ? surfaceY : Math.min(super.boundingBox.minY(), surfaceY);
                        mutableBlockPos.set(i4, i7, i5);
                        if (Math.abs(i7 - super.boundingBox.minY()) <= 3 && this.canBlockBeReplacedByNetherrackOrMagma(level, mutableBlockPos)) {
                            this.placeNetherrackOrMagma(random, level, mutableBlockPos);
                            if (this.properties.overgrown) {
                                this.maybeAddLeavesAbove(random, level, mutableBlockPos);
                            }
                            this.addNetherrackDripColumn(random, level, mutableBlockPos.below());
                        }
                    }
                }
            }
        }
    }
    
    private boolean canBlockBeReplacedByNetherrackOrMagma(final LevelAccessor level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        return !blockState.is(Blocks.AIR) && !blockState.is(Blocks.OBSIDIAN) && !blockState.is(BlockTags.FEATURES_CANNOT_REPLACE) && (this.verticalPlacement == VerticalPlacement.IN_NETHER || !blockState.is(Blocks.LAVA));
    }
    
    private void placeNetherrackOrMagma(final RandomSource random, final LevelAccessor level, final BlockPos pos) {
        if (!this.properties.cold && random.nextFloat() < 0.07f) {
            level.setBlock(pos, Blocks.MAGMA_BLOCK.defaultBlockState(), 3);
        }
        else {
            level.setBlock(pos, Blocks.NETHERRACK.defaultBlockState(), 3);
        }
    }
    
    private static int getSurfaceY(final LevelAccessor level, final int x, final int z, final VerticalPlacement verticalPlacement) {
        return level.getHeight(getHeightMapType(verticalPlacement), x, z) - 1;
    }
    
    public static Heightmap.Types getHeightMapType(final VerticalPlacement verticalPlacement) {
        return (verticalPlacement == VerticalPlacement.ON_OCEAN_FLOOR) ? Heightmap.Types.OCEAN_FLOOR_WG : Heightmap.Types.WORLD_SURFACE_WG;
    }
    
    private static ProcessorRule getBlockReplaceRule(final Block block, final float probability, final Block replaceBlock) {
        return new ProcessorRule(new RandomBlockMatchTest(block, probability), AlwaysTrueTest.INSTANCE, replaceBlock.defaultBlockState());
    }
    
    private static ProcessorRule getBlockReplaceRule(final Block block, final Block replaceBlock) {
        return new ProcessorRule(new BlockMatchTest(block), AlwaysTrueTest.INSTANCE, replaceBlock.defaultBlockState());
    }
    
    public static class Properties
    {
        public static final Codec<Properties> CODEC;
        public boolean cold;
        public float mossiness;
        public boolean airPocket;
        public boolean overgrown;
        public boolean vines;
        public boolean replaceWithBlackstone;
        
        public Properties() {
        }
        
        public Properties(final boolean cold, final float mossiness, final boolean airPocket, final boolean overgrown, final boolean vines, final boolean replaceWithBlackstone) {
            this.cold = cold;
            this.mossiness = mossiness;
            this.airPocket = airPocket;
            this.overgrown = overgrown;
            this.vines = vines;
            this.replaceWithBlackstone = replaceWithBlackstone;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.fieldOf("cold").forGetter(properties -> properties.cold), Codec.FLOAT.fieldOf("mossiness").forGetter(properties -> properties.mossiness), Codec.BOOL.fieldOf("air_pocket").forGetter(properties -> properties.airPocket), Codec.BOOL.fieldOf("overgrown").forGetter(properties -> properties.overgrown), Codec.BOOL.fieldOf("vines").forGetter(properties -> properties.vines), Codec.BOOL.fieldOf("replace_with_blackstone").forGetter(properties -> properties.replaceWithBlackstone)).apply(instance, Properties::new));
        }
    }
    
    public enum VerticalPlacement implements StringRepresentable
    {
        ON_LAND_SURFACE("on_land_surface"), 
        PARTLY_BURIED("partly_buried"), 
        ON_OCEAN_FLOOR("on_ocean_floor"), 
        IN_MOUNTAIN("in_mountain"), 
        UNDERGROUND("underground"), 
        IN_NETHER("in_nether");
        
        public static final Codec<VerticalPlacement> CODEC;
        private final String name;
        
        private VerticalPlacement(final String name) {
            this.name = name;
        }
        
        public String getName() {
            return this.name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(VerticalPlacement::values);
        }
    }
}
