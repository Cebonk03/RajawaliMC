// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pieces;

import java.util.AbstractList;
import com.google.common.collect.ImmutableMap;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Locale;
import com.google.common.collect.Lists;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import java.util.Iterator;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import java.util.Collection;
import java.util.Map;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import java.util.List;

record PiecesContainer(List<StructurePiece> pieces) {
    private static final Logger LOGGER;
    private static final Identifier JIGSAW_RENAME;
    private static final Map<Identifier, Identifier> RENAMES;
    
    public PiecesContainer(final List<StructurePiece> pieces) {
        this.pieces = List.copyOf((Collection<? extends StructurePiece>)pieces);
    }
    
    public boolean isEmpty() {
        return this.pieces.isEmpty();
    }
    
    public boolean isInsidePiece(final BlockPos pos) {
        for (final StructurePiece structurePiece : this.pieces) {
            if (structurePiece.getBoundingBox().isInside(pos)) {
                return true;
            }
        }
        return false;
    }
    
    public Tag save(final StructurePieceSerializationContext context) {
        final ListTag listTag = new ListTag();
        for (final StructurePiece structurePiece : this.pieces) {
            ((AbstractList<CompoundTag>)listTag).add(structurePiece.createTag(context));
        }
        return listTag;
    }
    
    public static PiecesContainer load(final ListTag tag, final StructurePieceSerializationContext context) {
        final List<StructurePiece> list = (List<StructurePiece>)Lists.newArrayList();
        for (int i = 0; i < tag.size(); ++i) {
            final CompoundTag compoundOrEmpty = tag.getCompoundOrEmpty(i);
            final String string = compoundOrEmpty.getStringOr("id", "").toLowerCase(Locale.ROOT);
            final Identifier identifier = Identifier.parse(string);
            final Identifier identifier2 = PiecesContainer.RENAMES.getOrDefault(identifier, identifier);
            final StructurePieceType structurePieceType = BuiltInRegistries.STRUCTURE_PIECE.getValue(identifier2);
            if (structurePieceType == null) {
                PiecesContainer.LOGGER.error("Unknown structure piece id: {}", identifier2);
            }
            else {
                try {
                    final StructurePiece structurePiece = structurePieceType.load(context, compoundOrEmpty);
                    list.add(structurePiece);
                }
                catch (final Exception var10) {
                    PiecesContainer.LOGGER.error("Exception loading structure piece with id {}", identifier2, var10);
                }
            }
        }
        return new PiecesContainer(list);
    }
    
    public BoundingBox calculateBoundingBox() {
        return StructurePiece.createBoundingBox(this.pieces.stream());
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        JIGSAW_RENAME = Identifier.withDefaultNamespace("jigsaw");
        RENAMES = ImmutableMap.builder().put(Identifier.withDefaultNamespace("nvi"), PiecesContainer.JIGSAW_RENAME).put(Identifier.withDefaultNamespace("pcp"), PiecesContainer.JIGSAW_RENAME).put(Identifier.withDefaultNamespace("bastionremnant"), PiecesContainer.JIGSAW_RENAME).put(Identifier.withDefaultNamespace("runtime"), PiecesContainer.JIGSAW_RENAME).build();
    }
}
