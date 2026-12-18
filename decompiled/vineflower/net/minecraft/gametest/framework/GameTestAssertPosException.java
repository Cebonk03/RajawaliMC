package net.minecraft.gametest.framework;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class GameTestAssertPosException extends GameTestAssertException {
   private final BlockPos absolutePos;
   private final BlockPos relativePos;

   public GameTestAssertPosException(Component message, BlockPos absolutePos, BlockPos relativePos, int tick) {
      super(message, tick);
      this.absolutePos = absolutePos;
      this.relativePos = relativePos;
   }

   @Override
   public Component getDescription() {
      return Component.translatable(
         "test.error.position",
         super.message,
         this.absolutePos.getX(),
         this.absolutePos.getY(),
         this.absolutePos.getZ(),
         this.relativePos.getX(),
         this.relativePos.getY(),
         this.relativePos.getZ(),
         super.tick
      );
   }

   public Component getMessageToShowAtBlock() {
      return super.message;
   }

   public @Nullable BlockPos getRelativePos() {
      return this.relativePos;
   }

   public @Nullable BlockPos getAbsolutePos() {
      return this.absolutePos;
   }
}
