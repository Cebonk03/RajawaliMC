package net.kyori.adventure.text.event;

import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.examination.Examinable;
import org.jetbrains.annotations.NotNull;

public interface DataComponentValue extends Examinable {
   static DataComponentValue.@NotNull Removed removed() {
      return RemovedDataComponentValueImpl.REMOVED;
   }

   interface Removed extends DataComponentValue {
   }

   interface TagSerializable extends DataComponentValue {
      @NotNull
      BinaryTagHolder asBinaryTag();
   }
}
