package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

public record BlockEventData(BlockPos pos, Block block, int paramA, int paramB) {
   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return !(o instanceof BlockEventData other)
            ? false
            : this.paramA == other.paramA && this.paramB == other.paramB && this.pos.equals(other.pos) && this.block.equals(other.block);
      }
   }

   @Override
   public int hashCode() {
      int result = this.pos.hashCode();
      result = 31 * result + this.block.hashCode();
      result = 31 * result + this.paramA;
      return 31 * result + this.paramB;
   }
}
