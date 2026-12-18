// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

public interface StructurePieceAccessor
{
    void addPiece(final StructurePiece p0);
    
    StructurePiece findCollisionPiece(final BoundingBox p0);
}
