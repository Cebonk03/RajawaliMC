package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.SinglePieceStructure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

// $VF: synthetic class
final class DesertPyramidStructure$$Lambda implements SinglePieceStructure.PieceConstructor {
   private DesertPyramidStructure$$Lambda() {
   }

   @Override
   public StructurePiece construct(WorldgenRandom var1, int var2, int var3) {
      return new DesertPyramidPiece(var1, var2, var3);
   }
}
