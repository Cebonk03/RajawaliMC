// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pieces;

import net.minecraft.util.RandomSource;
import java.util.Iterator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import com.google.common.collect.Lists;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import java.util.List;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;

public class StructurePiecesBuilder implements StructurePieceAccessor
{
    private final List<StructurePiece> pieces;
    
    public StructurePiecesBuilder() {
        this.pieces = (List<StructurePiece>)Lists.newArrayList();
    }
    
    @Override
    public void addPiece(final StructurePiece piece) {
        this.pieces.add(piece);
    }
    
    @Override
    public StructurePiece findCollisionPiece(final BoundingBox box) {
        return StructurePiece.findCollisionPiece(this.pieces, box);
    }
    
    @Deprecated
    public void offsetPiecesVertically(final int offset) {
        for (final StructurePiece structurePiece : this.pieces) {
            structurePiece.move(0, offset, 0);
        }
    }
    
    @Deprecated
    public int moveBelowSeaLevel(final int seaLevel, final int minY, final RandomSource random, final int amount) {
        final int i = seaLevel - amount;
        final BoundingBox boundingBox = this.getBoundingBox();
        int i2 = boundingBox.getYSpan() + minY + 1;
        if (i2 < i) {
            i2 += random.nextInt(i - i2);
        }
        final int i3 = i2 - boundingBox.maxY();
        this.offsetPiecesVertically(i3);
        return i3;
    }
    
    @Deprecated
    public void moveInsideHeights(final RandomSource random, final int minY, final int maxY) {
        final BoundingBox boundingBox = this.getBoundingBox();
        final int i = maxY - minY + 1 - boundingBox.getYSpan();
        int i2;
        if (i > 1) {
            i2 = minY + random.nextInt(i);
        }
        else {
            i2 = minY;
        }
        final int i3 = i2 - boundingBox.minY();
        this.offsetPiecesVertically(i3);
    }
    
    public PiecesContainer build() {
        return new PiecesContainer(this.pieces);
    }
    
    public void clear() {
        this.pieces.clear();
    }
    
    public boolean isEmpty() {
        return this.pieces.isEmpty();
    }
    
    public BoundingBox getBoundingBox() {
        return StructurePiece.createBoundingBox(this.pieces.stream());
    }
}
