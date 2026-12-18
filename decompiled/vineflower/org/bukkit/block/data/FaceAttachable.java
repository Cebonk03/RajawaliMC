package org.bukkit.block.data;

import org.jetbrains.annotations.NotNull;

public interface FaceAttachable extends BlockData {
   @NotNull
   FaceAttachable.AttachedFace getAttachedFace();

   void setAttachedFace(@NotNull FaceAttachable.AttachedFace var1);

   enum AttachedFace {
      FLOOR,
      WALL,
      CEILING;
   }
}
