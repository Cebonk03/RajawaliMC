package org.bukkit.craftbukkit.util;

import org.bukkit.Difficulty;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class CraftDifficulty {
   public static Difficulty toBukkit(net.minecraft.world.Difficulty difficulty) {
      return switch (difficulty) {
         case EASY -> Difficulty.EASY;
         case HARD -> Difficulty.HARD;
         case NORMAL -> Difficulty.NORMAL;
         case PEACEFUL -> Difficulty.PEACEFUL;
      };
   }

   public static net.minecraft.world.Difficulty toMinecraft(Difficulty difficulty) {
      return switch (difficulty) {
         case EASY -> net.minecraft.world.Difficulty.EASY;
         case HARD -> net.minecraft.world.Difficulty.HARD;
         case NORMAL -> net.minecraft.world.Difficulty.NORMAL;
         case PEACEFUL -> net.minecraft.world.Difficulty.PEACEFUL;
      };
   }
}
