package net.minecraft.world.level.levelgen.structure.structures;

import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.SinglePieceStructure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

// $VF: synthetic class
final class JungleTempleStructure$$Lambda implements SinglePieceStructure.PieceConstructor {
   private JungleTempleStructure$$Lambda() {
   }

   @Override
   public StructurePiece construct(WorldgenRandom var1, int var2, int var3) {
      return new JungleTemplePiece(var1, var2, var3);
   }
}
