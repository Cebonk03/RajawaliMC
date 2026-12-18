// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.util.ByIdMap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import com.mojang.datafixers.util.Either;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.core.BlockPos;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.Structure;

public class MineshaftStructure extends Structure
{
    public static final MapCodec<MineshaftStructure> CODEC;
    private final Type type;
    
    public MineshaftStructure(final StructureSettings settings, final Type type) {
        super(settings);
        this.type = type;
    }
    
    public Optional<GenerationStub> findGenerationPoint(final GenerationContext context) {
        context.random().nextDouble();
        final ChunkPos chunkPos = context.chunkPos();
        final BlockPos blockPos = new BlockPos(chunkPos.getMiddleBlockX(), 50, chunkPos.getMinBlockZ());
        final StructurePiecesBuilder structurePiecesBuilder = new StructurePiecesBuilder();
        final int i = this.generatePiecesAndAdjust(structurePiecesBuilder, context);
        return Optional.of(new GenerationStub(blockPos.offset(0, i, 0), Either.right(structurePiecesBuilder)));
    }
    
    private int generatePiecesAndAdjust(final StructurePiecesBuilder builder, final GenerationContext context) {
        final ChunkPos chunkPos = context.chunkPos();
        final WorldgenRandom worldgenRandom = context.random();
        final ChunkGenerator chunkGenerator = context.chunkGenerator();
        final MineshaftPieces.MineShaftRoom mineShaftRoom = new MineshaftPieces.MineShaftRoom(0, worldgenRandom, chunkPos.getBlockX(2), chunkPos.getBlockZ(2), this.type);
        builder.addPiece(mineShaftRoom);
        mineShaftRoom.addChildren(mineShaftRoom, builder, worldgenRandom);
        final int seaLevel = chunkGenerator.getSeaLevel();
        if (this.type == Type.MESA) {
            final BlockPos center = builder.getBoundingBox().getCenter();
            final int baseHeight = chunkGenerator.getBaseHeight(center.getX(), center.getZ(), Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            final int i = (baseHeight <= seaLevel) ? seaLevel : Mth.randomBetweenInclusive(worldgenRandom, seaLevel, baseHeight);
            final int i2 = i - center.getY();
            builder.offsetPiecesVertically(i2);
            return i2;
        }
        if (UniverseConfig.mineshaftMinYLevel != -65) {
            return builder.moveBelowSeaLevel(seaLevel, UniverseConfig.mineshaftMinYLevel, worldgenRandom, 10);
        }
        return builder.moveBelowSeaLevel(seaLevel, chunkGenerator.getMinY(), worldgenRandom, 10);
    }
    
    @Override
    public StructureType<?> type() {
        return StructureType.MINESHAFT;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Structure.settingsCodec((RecordCodecBuilder.Instance<Structure>)instance), Type.CODEC.fieldOf("mineshaft_type").forGetter(structure -> structure.type)).apply(instance, MineshaftStructure::new));
    }
    
    public enum Type implements StringRepresentable
    {
        NORMAL("normal", Blocks.OAK_LOG, Blocks.OAK_PLANKS, Blocks.OAK_FENCE), 
        MESA("mesa", Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_FENCE);
        
        public static final Codec<Type> CODEC;
        private static final IntFunction<Type> BY_ID;
        private final String name;
        private final BlockState woodState;
        private final BlockState planksState;
        private final BlockState fenceState;
        
        private Type(final String name, final Block woodBlock, final Block planksBlock, final Block fenceBlock) {
            this.name = name;
            this.woodState = woodBlock.defaultBlockState();
            this.planksState = planksBlock.defaultBlockState();
            this.fenceState = fenceBlock.defaultBlockState();
        }
        
        public String getName() {
            return this.name;
        }
        
        public static Type byId(final int id) {
            return Type.BY_ID.apply(id);
        }
        
        public BlockState getWoodState() {
            return this.woodState;
        }
        
        public BlockState getPlanksState() {
            return this.planksState;
        }
        
        public BlockState getFenceState() {
            return this.fenceState;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(Type::values);
            BY_ID = ByIdMap.continuous(Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        }
    }
}
