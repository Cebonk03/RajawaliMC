// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.Tag;
import java.util.Iterator;
import java.util.List;
import org.bukkit.craftbukkit.util.CraftStructureTransformer;
import org.bukkit.craftbukkit.util.TransformerGeneratorAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.levelgen.structure.structures.OceanMonumentStructure;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.bukkit.event.world.AsyncStructureGenerateEvent;
import org.bukkit.craftbukkit.persistence.DirtyCraftPersistentDataContainer;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import org.slf4j.Logger;

public final class StructureStart
{
    public static final String INVALID_START_ID = "INVALID";
    public static final StructureStart INVALID_START;
    private static final Logger LOGGER;
    private final Structure structure;
    private final PiecesContainer pieceContainer;
    private final ChunkPos chunkPos;
    private int references;
    private volatile BoundingBox cachedBoundingBox;
    private static final CraftPersistentDataTypeRegistry DATA_TYPE_REGISTRY;
    public DirtyCraftPersistentDataContainer persistentDataContainer;
    public AsyncStructureGenerateEvent.Cause generationEventCause;
    
    public StructureStart(final Structure structure, final ChunkPos chunkPos, final int references, final PiecesContainer pieceContainer) {
        this.persistentDataContainer = new DirtyCraftPersistentDataContainer(StructureStart.DATA_TYPE_REGISTRY);
        this.generationEventCause = AsyncStructureGenerateEvent.Cause.WORLD_GENERATION;
        this.structure = structure;
        this.chunkPos = chunkPos;
        this.references = references;
        this.pieceContainer = pieceContainer;
    }
    
    public static StructureStart loadStaticStart(final StructurePieceSerializationContext context, final CompoundTag tag, final long seed) {
        final String stringOr = tag.getStringOr("id", "");
        if ("INVALID".equals(stringOr)) {
            return StructureStart.INVALID_START;
        }
        final Registry<Structure> registry = context.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Structure>>)Registries.STRUCTURE);
        final Structure structure = registry.getValue(Identifier.parse(stringOr));
        if (structure == null) {
            StructureStart.LOGGER.error("Unknown stucture id: {}", stringOr);
            return null;
        }
        final ChunkPos chunkPos = new ChunkPos(tag.getIntOr("ChunkX", 0), tag.getIntOr("ChunkZ", 0));
        final int intOr = tag.getIntOr("references", 0);
        final ListTag listOrEmpty = tag.getListOrEmpty("Children");
        try {
            PiecesContainer piecesContainer = PiecesContainer.load(listOrEmpty, context);
            if (structure instanceof OceanMonumentStructure) {
                piecesContainer = OceanMonumentStructure.regeneratePiecesAfterLoad(chunkPos, seed, piecesContainer);
            }
            return new StructureStart(structure, chunkPos, intOr, piecesContainer);
        }
        catch (final Exception var11) {
            StructureStart.LOGGER.error("Failed Start with id {}", stringOr, var11);
            return null;
        }
    }
    
    public BoundingBox getBoundingBox() {
        BoundingBox boundingBox = this.cachedBoundingBox;
        if (boundingBox == null) {
            boundingBox = this.structure.adjustBoundingBox(this.pieceContainer.calculateBoundingBox());
            this.cachedBoundingBox = boundingBox;
        }
        return boundingBox;
    }
    
    public void placeInChunk(final WorldGenLevel level, final StructureManager structureManager, final ChunkGenerator generator, final RandomSource random, final BoundingBox box, final ChunkPos chunkPos) {
        final List<StructurePiece> list = this.pieceContainer.pieces();
        if (!list.isEmpty()) {
            final BoundingBox boundingBox = list.get(0).boundingBox;
            final BlockPos center = boundingBox.getCenter();
            final BlockPos blockPos = new BlockPos(center.getX(), boundingBox.minY(), center.getZ());
            StructurePiece piece = null;
            final List<StructurePiece> pieces = list.stream().filter(piece -> piece.getBoundingBox().intersects(box)).toList();
            if (!pieces.isEmpty()) {
                final TransformerGeneratorAccess transformerAccess = new TransformerGeneratorAccess();
                transformerAccess.setDelegate(level);
                transformerAccess.setStructureTransformer(new CraftStructureTransformer(this.generationEventCause, level, structureManager, this.structure, box, chunkPos, this.chunkPos));
                final Iterator<StructurePiece> iterator = pieces.iterator();
                while (iterator.hasNext()) {
                    piece = iterator.next();
                    piece.postProcess(transformerAccess, structureManager, generator, random, box, chunkPos, blockPos);
                }
                transformerAccess.getStructureTransformer().discard();
            }
            this.structure.afterPlace(level, structureManager, generator, random, box, chunkPos, this.pieceContainer);
        }
    }
    
    public CompoundTag createTag(final StructurePieceSerializationContext context, final ChunkPos chunkPos) {
        final CompoundTag compoundTag = new CompoundTag();
        if (!this.persistentDataContainer.isEmpty()) {
            compoundTag.put("StructureBukkitValues", this.persistentDataContainer.toTagCompound());
        }
        if (this.isValid()) {
            compoundTag.putString("id", context.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Structure>>)Registries.STRUCTURE).getKey(this.structure).toString());
            compoundTag.putInt("ChunkX", chunkPos.x);
            compoundTag.putInt("ChunkZ", chunkPos.z);
            compoundTag.putInt("references", this.references);
            compoundTag.put("Children", this.pieceContainer.save(context));
            return compoundTag;
        }
        compoundTag.putString("id", "INVALID");
        return compoundTag;
    }
    
    public boolean isValid() {
        return !this.pieceContainer.isEmpty();
    }
    
    public ChunkPos getChunkPos() {
        return this.chunkPos;
    }
    
    public boolean canBeReferenced() {
        return this.references < this.getMaxReferences();
    }
    
    public void addReference() {
        ++this.references;
    }
    
    public int getReferences() {
        return this.references;
    }
    
    protected int getMaxReferences() {
        return 1;
    }
    
    public Structure getStructure() {
        return this.structure;
    }
    
    public List<StructurePiece> getPieces() {
        return this.pieceContainer.pieces();
    }
    
    static {
        INVALID_START = new StructureStart(null, new ChunkPos(0, 0), 0, new PiecesContainer(List.of()));
        LOGGER = LogUtils.getLogger();
        DATA_TYPE_REGISTRY = new CraftPersistentDataTypeRegistry();
    }
}
