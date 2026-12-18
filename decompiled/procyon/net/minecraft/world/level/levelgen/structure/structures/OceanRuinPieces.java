// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.material.FluidState;
import java.util.Iterator;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.zombie.Drowned;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.CraftLootTable;
import net.minecraft.world.level.LevelReader;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.block.CraftChest;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import com.google.common.collect.Lists;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.util.Util;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.structure.templatesystem.CappedProcessor;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.RuleBlockEntityModifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.PosRuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.AppendLoot;
import net.minecraft.world.level.levelgen.structure.templatesystem.PosAlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;

public class OceanRuinPieces
{
    static final StructureProcessor WARM_SUSPICIOUS_BLOCK_PROCESSOR;
    static final StructureProcessor COLD_SUSPICIOUS_BLOCK_PROCESSOR;
    private static final Identifier[] WARM_RUINS;
    private static final Identifier[] RUINS_BRICK;
    private static final Identifier[] RUINS_CRACKED;
    private static final Identifier[] RUINS_MOSSY;
    private static final Identifier[] BIG_RUINS_BRICK;
    private static final Identifier[] BIG_RUINS_MOSSY;
    private static final Identifier[] BIG_RUINS_CRACKED;
    private static final Identifier[] BIG_WARM_RUINS;
    
    private static StructureProcessor archyRuleProcessor(final Block block, final Block suspiciousBlock, final ResourceKey<LootTable> lootTable) {
        return new CappedProcessor(new RuleProcessor(List.of(new ProcessorRule(new BlockMatchTest(block), AlwaysTrueTest.INSTANCE, PosAlwaysTrueTest.INSTANCE, suspiciousBlock.defaultBlockState(), new AppendLoot(lootTable)))), ConstantInt.of(5));
    }
    
    private static Identifier getSmallWarmRuin(final RandomSource random) {
        return Util.getRandom(OceanRuinPieces.WARM_RUINS, random);
    }
    
    private static Identifier getBigWarmRuin(final RandomSource random) {
        return Util.getRandom(OceanRuinPieces.BIG_WARM_RUINS, random);
    }
    
    public static void addPieces(final StructureTemplateManager structureTemplateManager, final BlockPos pos, final Rotation rotation, final StructurePieceAccessor structurePieceAccessor, final RandomSource random, final OceanRuinStructure structure) {
        final boolean flag = random.nextFloat() <= structure.largeProbability;
        final float f = flag ? 0.9f : 0.8f;
        addPiece(structureTemplateManager, pos, rotation, structurePieceAccessor, random, structure, flag, f);
        if (flag && random.nextFloat() <= structure.clusterProbability) {
            addClusterRuins(structureTemplateManager, random, rotation, pos, structure, structurePieceAccessor);
        }
    }
    
    private static void addClusterRuins(final StructureTemplateManager structureTemplateManager, final RandomSource random, final Rotation rotation, final BlockPos pos, final OceanRuinStructure structure, final StructurePieceAccessor structurePieceAccessor) {
        final BlockPos blockPos = new BlockPos(pos.getX(), 90, pos.getZ());
        final BlockPos blockPos2 = StructureTemplate.transform(new BlockPos(15, 0, 15), Mirror.NONE, rotation, BlockPos.ZERO).offset(blockPos);
        final BoundingBox boundingBox = BoundingBox.fromCorners(blockPos, blockPos2);
        final BlockPos blockPos3 = new BlockPos(Math.min(blockPos.getX(), blockPos2.getX()), blockPos.getY(), Math.min(blockPos.getZ(), blockPos2.getZ()));
        final List<BlockPos> list = allPositions(random, blockPos3);
        for (int randomInt = Mth.nextInt(random, 4, 8), i = 0; i < randomInt; ++i) {
            if (!list.isEmpty()) {
                final int randomInt2 = random.nextInt(list.size());
                final BlockPos blockPos4 = list.remove(randomInt2);
                final Rotation random2 = Rotation.getRandom(random);
                final BlockPos blockPos5 = StructureTemplate.transform(new BlockPos(5, 0, 6), Mirror.NONE, random2, BlockPos.ZERO).offset(blockPos4);
                final BoundingBox boundingBox2 = BoundingBox.fromCorners(blockPos4, blockPos5);
                if (!boundingBox2.intersects(boundingBox)) {
                    addPiece(structureTemplateManager, blockPos4, random2, structurePieceAccessor, random, structure, false, 0.8f);
                }
            }
        }
    }
    
    private static List<BlockPos> allPositions(final RandomSource random, final BlockPos pos) {
        final List<BlockPos> list = (List<BlockPos>)Lists.newArrayList();
        list.add(pos.offset(-16 + Mth.nextInt(random, 1, 8), 0, 16 + Mth.nextInt(random, 1, 7)));
        list.add(pos.offset(-16 + Mth.nextInt(random, 1, 8), 0, Mth.nextInt(random, 1, 7)));
        list.add(pos.offset(-16 + Mth.nextInt(random, 1, 8), 0, -16 + Mth.nextInt(random, 4, 8)));
        list.add(pos.offset(Mth.nextInt(random, 1, 7), 0, 16 + Mth.nextInt(random, 1, 7)));
        list.add(pos.offset(Mth.nextInt(random, 1, 7), 0, -16 + Mth.nextInt(random, 4, 6)));
        list.add(pos.offset(16 + Mth.nextInt(random, 1, 7), 0, 16 + Mth.nextInt(random, 3, 8)));
        list.add(pos.offset(16 + Mth.nextInt(random, 1, 7), 0, Mth.nextInt(random, 1, 7)));
        list.add(pos.offset(16 + Mth.nextInt(random, 1, 7), 0, -16 + Mth.nextInt(random, 4, 8)));
        return list;
    }
    
    private static void addPiece(final StructureTemplateManager structureTemplateManager, final BlockPos pos, final Rotation rotation, final StructurePieceAccessor structurePieceAccessor, final RandomSource random, final OceanRuinStructure structure, final boolean isLarge, final float integrity) {
        switch (structure.biomeTemp) {
            default: {
                final Identifier identifier = isLarge ? getBigWarmRuin(random) : getSmallWarmRuin(random);
                structurePieceAccessor.addPiece(new OceanRuinPiece(structureTemplateManager, identifier, pos, rotation, integrity, structure.biomeTemp, isLarge));
                break;
            }
            case COLD: {
                final Identifier[] identifiers = isLarge ? OceanRuinPieces.BIG_RUINS_BRICK : OceanRuinPieces.RUINS_BRICK;
                final Identifier[] identifiers2 = isLarge ? OceanRuinPieces.BIG_RUINS_CRACKED : OceanRuinPieces.RUINS_CRACKED;
                final Identifier[] identifiers3 = isLarge ? OceanRuinPieces.BIG_RUINS_MOSSY : OceanRuinPieces.RUINS_MOSSY;
                final int randomInt = random.nextInt(identifiers.length);
                structurePieceAccessor.addPiece(new OceanRuinPiece(structureTemplateManager, identifiers[randomInt], pos, rotation, integrity, structure.biomeTemp, isLarge));
                structurePieceAccessor.addPiece(new OceanRuinPiece(structureTemplateManager, identifiers2[randomInt], pos, rotation, 0.7f, structure.biomeTemp, isLarge));
                structurePieceAccessor.addPiece(new OceanRuinPiece(structureTemplateManager, identifiers3[randomInt], pos, rotation, 0.5f, structure.biomeTemp, isLarge));
                break;
            }
        }
    }
    
    static {
        WARM_SUSPICIOUS_BLOCK_PROCESSOR = archyRuleProcessor(Blocks.SAND, Blocks.SUSPICIOUS_SAND, BuiltInLootTables.OCEAN_RUIN_WARM_ARCHAEOLOGY);
        COLD_SUSPICIOUS_BLOCK_PROCESSOR = archyRuleProcessor(Blocks.GRAVEL, Blocks.SUSPICIOUS_GRAVEL, BuiltInLootTables.OCEAN_RUIN_COLD_ARCHAEOLOGY);
        WARM_RUINS = new Identifier[] { Identifier.withDefaultNamespace("underwater_ruin/warm_1"), Identifier.withDefaultNamespace("underwater_ruin/warm_2"), Identifier.withDefaultNamespace("underwater_ruin/warm_3"), Identifier.withDefaultNamespace("underwater_ruin/warm_4"), Identifier.withDefaultNamespace("underwater_ruin/warm_5"), Identifier.withDefaultNamespace("underwater_ruin/warm_6"), Identifier.withDefaultNamespace("underwater_ruin/warm_7"), Identifier.withDefaultNamespace("underwater_ruin/warm_8") };
        RUINS_BRICK = new Identifier[] { Identifier.withDefaultNamespace("underwater_ruin/brick_1"), Identifier.withDefaultNamespace("underwater_ruin/brick_2"), Identifier.withDefaultNamespace("underwater_ruin/brick_3"), Identifier.withDefaultNamespace("underwater_ruin/brick_4"), Identifier.withDefaultNamespace("underwater_ruin/brick_5"), Identifier.withDefaultNamespace("underwater_ruin/brick_6"), Identifier.withDefaultNamespace("underwater_ruin/brick_7"), Identifier.withDefaultNamespace("underwater_ruin/brick_8") };
        RUINS_CRACKED = new Identifier[] { Identifier.withDefaultNamespace("underwater_ruin/cracked_1"), Identifier.withDefaultNamespace("underwater_ruin/cracked_2"), Identifier.withDefaultNamespace("underwater_ruin/cracked_3"), Identifier.withDefaultNamespace("underwater_ruin/cracked_4"), Identifier.withDefaultNamespace("underwater_ruin/cracked_5"), Identifier.withDefaultNamespace("underwater_ruin/cracked_6"), Identifier.withDefaultNamespace("underwater_ruin/cracked_7"), Identifier.withDefaultNamespace("underwater_ruin/cracked_8") };
        RUINS_MOSSY = new Identifier[] { Identifier.withDefaultNamespace("underwater_ruin/mossy_1"), Identifier.withDefaultNamespace("underwater_ruin/mossy_2"), Identifier.withDefaultNamespace("underwater_ruin/mossy_3"), Identifier.withDefaultNamespace("underwater_ruin/mossy_4"), Identifier.withDefaultNamespace("underwater_ruin/mossy_5"), Identifier.withDefaultNamespace("underwater_ruin/mossy_6"), Identifier.withDefaultNamespace("underwater_ruin/mossy_7"), Identifier.withDefaultNamespace("underwater_ruin/mossy_8") };
        BIG_RUINS_BRICK = new Identifier[] { Identifier.withDefaultNamespace("underwater_ruin/big_brick_1"), Identifier.withDefaultNamespace("underwater_ruin/big_brick_2"), Identifier.withDefaultNamespace("underwater_ruin/big_brick_3"), Identifier.withDefaultNamespace("underwater_ruin/big_brick_8") };
        BIG_RUINS_MOSSY = new Identifier[] { Identifier.withDefaultNamespace("underwater_ruin/big_mossy_1"), Identifier.withDefaultNamespace("underwater_ruin/big_mossy_2"), Identifier.withDefaultNamespace("underwater_ruin/big_mossy_3"), Identifier.withDefaultNamespace("underwater_ruin/big_mossy_8") };
        BIG_RUINS_CRACKED = new Identifier[] { Identifier.withDefaultNamespace("underwater_ruin/big_cracked_1"), Identifier.withDefaultNamespace("underwater_ruin/big_cracked_2"), Identifier.withDefaultNamespace("underwater_ruin/big_cracked_3"), Identifier.withDefaultNamespace("underwater_ruin/big_cracked_8") };
        BIG_WARM_RUINS = new Identifier[] { Identifier.withDefaultNamespace("underwater_ruin/big_warm_4"), Identifier.withDefaultNamespace("underwater_ruin/big_warm_5"), Identifier.withDefaultNamespace("underwater_ruin/big_warm_6"), Identifier.withDefaultNamespace("underwater_ruin/big_warm_7") };
    }
    
    public static class OceanRuinPiece extends TemplateStructurePiece
    {
        private final OceanRuinStructure.Type biomeType;
        private final float integrity;
        private final boolean isLarge;
        
        public OceanRuinPiece(final StructureTemplateManager structureTemplateManager, final Identifier location, final BlockPos pos, final Rotation rotation, final float integrity, final OceanRuinStructure.Type biomeType, final boolean isLarge) {
            super(StructurePieceType.OCEAN_RUIN, 0, structureTemplateManager, location, location.toString(), makeSettings(rotation, integrity, biomeType), pos);
            this.integrity = integrity;
            this.biomeType = biomeType;
            this.isLarge = isLarge;
        }
        
        private OceanRuinPiece(final StructureTemplateManager structureTemplateManager, final CompoundTag genDepth, final Rotation rotation, final float integrity, final OceanRuinStructure.Type biomeType, final boolean isLarge) {
            super(StructurePieceType.OCEAN_RUIN, genDepth, structureTemplateManager, identifier -> makeSettings(rotation, integrity, biomeType));
            this.integrity = integrity;
            this.biomeType = biomeType;
            this.isLarge = isLarge;
        }
        
        private static StructurePlaceSettings makeSettings(final Rotation rotation, final float integrity, final OceanRuinStructure.Type structureType) {
            final StructureProcessor structureProcessor = (structureType == OceanRuinStructure.Type.COLD) ? OceanRuinPieces.COLD_SUSPICIOUS_BLOCK_PROCESSOR : OceanRuinPieces.WARM_SUSPICIOUS_BLOCK_PROCESSOR;
            return new StructurePlaceSettings().setRotation(rotation).setMirror(Mirror.NONE).addProcessor(new BlockRotProcessor(integrity)).addProcessor(BlockIgnoreProcessor.STRUCTURE_AND_AIR).addProcessor(structureProcessor);
        }
        
        public static OceanRuinPiece create(final StructureTemplateManager structureTemplateManager, final CompoundTag tag) {
            final Rotation rotation = tag.read("Rot", Rotation.LEGACY_CODEC).orElseThrow();
            final float floatOr = tag.getFloatOr("Integrity", 0.0f);
            final OceanRuinStructure.Type type = tag.read("BiomeType", OceanRuinStructure.Type.LEGACY_CODEC).orElseThrow();
            final boolean booleanOr = tag.getBooleanOr("IsLarge", false);
            return new OceanRuinPiece(structureTemplateManager, tag, rotation, floatOr, type, booleanOr);
        }
        
        @Override
        protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
            super.addAdditionalSaveData(context, tag);
            tag.store("Rot", Rotation.LEGACY_CODEC, super.placeSettings.getRotation());
            tag.putFloat("Integrity", this.integrity);
            tag.store("BiomeType", OceanRuinStructure.Type.LEGACY_CODEC, this.biomeType);
            tag.putBoolean("IsLarge", this.isLarge);
        }
        
        @Override
        protected void handleDataMarker(final String name, final BlockPos pos, final ServerLevelAccessor level, final RandomSource random, final BoundingBox box) {
            if ("chest".equals(name)) {
                final CraftChest craftChest = (CraftChest)CraftBlockStates.getBlockState(level, pos, ((StateHolder<O, BlockState>)Blocks.CHEST.defaultBlockState()).setValue((Property<Comparable>)ChestBlock.WATERLOGGED, level.getFluidState(pos).is(FluidTags.WATER)), null);
                craftChest.setSeed(random.nextLong());
                craftChest.setLootTable(CraftLootTable.minecraftToBukkit(this.isLarge ? BuiltInLootTables.UNDERWATER_RUIN_BIG : BuiltInLootTables.UNDERWATER_RUIN_SMALL));
                this.placeCraftBlockEntity(level, pos, craftChest, 2);
            }
            else if ("drowned".equals(name)) {
                final Drowned drowned = EntityType.DROWNED.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
                if (drowned != null) {
                    drowned.setPersistenceRequired();
                    drowned.snapTo(pos, 0.0f, 0.0f);
                    drowned.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
                    level.addFreshEntityWithPassengers(drowned);
                    if (pos.getY() > level.getSeaLevel()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    }
                    else {
                        level.setBlock(pos, Blocks.WATER.defaultBlockState(), 2);
                    }
                }
            }
        }
        
        @Override
        public void postProcess(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos, final BlockPos pos) {
            final int height = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, super.templatePosition.getX(), super.templatePosition.getZ());
            super.templatePosition = new BlockPos(super.templatePosition.getX(), height, super.templatePosition.getZ());
            final BlockPos blockPos = StructureTemplate.transform(new BlockPos(super.template.getSize().getX() - 1, 0, super.template.getSize().getZ() - 1), Mirror.NONE, super.placeSettings.getRotation(), BlockPos.ZERO).offset(super.templatePosition);
            super.templatePosition = new BlockPos(super.templatePosition.getX(), this.getHeight(super.templatePosition, level, blockPos), super.templatePosition.getZ());
            super.postProcess(level, structureManager, generator, random, box, chunkPos, pos);
        }
        
        private int getHeight(final BlockPos templatePos, final BlockGetter level, final BlockPos pos) {
            int y = templatePos.getY();
            int i = 512;
            final int i2 = y - 1;
            int i3 = 0;
            for (final BlockPos blockPos : BlockPos.betweenClosed(templatePos, pos)) {
                final int x = blockPos.getX();
                final int z = blockPos.getZ();
                int i4 = templatePos.getY() - 1;
                final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(x, i4, z);
                BlockState blockState = level.getBlockState(mutableBlockPos);
                for (FluidState fluidState = level.getFluidState(mutableBlockPos); (blockState.isAir() || fluidState.is(FluidTags.WATER) || blockState.is(BlockTags.ICE)) && i4 > level.getMinY() + 1; blockState = level.getBlockState(mutableBlockPos), fluidState = level.getFluidState(mutableBlockPos)) {
                    mutableBlockPos.set(x, --i4, z);
                }
                i = Math.min(i, i4);
                if (i4 < i2 - 2) {
                    ++i3;
                }
            }
            final int abs = Math.abs(templatePos.getX() - pos.getX());
            if (i2 - i > 2 && i3 > abs - 2) {
                y = i + 1;
            }
            return y;
        }
    }
}
