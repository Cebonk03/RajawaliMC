package org.bukkit.craftbukkit;

import org.bukkit.Input;

public class CraftInput implements Input {
   private final net.minecraft.world.entity.player.Input input;

   public CraftInput(net.minecraft.world.entity.player.Input input) {
      this.input = input;
   }

   @Override
   public boolean isForward() {
      return this.input.forward();
   }

   @Override
   public boolean isBackward() {
      return this.input.backward();
   }

   @Override
   public boolean isLeft() {
      return this.input.left();
   }

   @Override
   public boolean isRight() {
      return this.input.right();
   }

   @Override
   public boolean isJump() {
      return this.input.jump();
   }

   @Override
   public boolean isSneak() {
      return this.input.shift();
   }

   @Override
   public boolean isSprint() {
      return this.input.sprint();
   }

   @Override
   public int hashCode() {
      int hash = 7;
      return 89 * hash + this.input.hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         CraftInput other = (CraftInput)obj;
         return this.input.equals(other.input);
      } else {
         return false;
      }
   }

   @Override
   public String toString() {
      return "CraftInput{" + this.input + "}";
   }
}
