package net.minecraft.world.level.levelgen.structure.pieces;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

// $VF: synthetic class
final class StructurePieceType$$Lambda implements StructurePieceType {
   private StructurePieceType$$Lambda() {
   }

   @Override
   public StructurePiece load(StructurePieceSerializationContext var1, CompoundTag var2) {
      return new PoolElementStructurePiece(var1, var2);
   }
}
