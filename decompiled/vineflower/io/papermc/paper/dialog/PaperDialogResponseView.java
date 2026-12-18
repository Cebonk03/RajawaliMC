package io.papermc.paper.dialog;

import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.minecraft.nbt.CompoundTag;
import org.jspecify.annotations.Nullable;

public class PaperDialogResponseView implements DialogResponseView {
   private final CompoundTag payload;

   private PaperDialogResponseView(CompoundTag payload) {
      this.payload = payload;
   }

   public static DialogResponseView createUnvalidatedResponse(CompoundTag tag) {
      return new PaperDialogResponseView(tag);
   }

   @Override
   public BinaryTagHolder payload() {
      return BinaryTagHolder.encode(this.payload, PaperAdventure.NBT_CODEC);
   }

   @Override
   public @Nullable String getText(String key) {
      return !this.payload.contains(key) ? null : this.payload.getString(key).orElse(null);
   }

   @Override
   public @Nullable Boolean getBoolean(String key) {
      return !this.payload.contains(key) ? null : this.payload.getBoolean(key).orElse(null);
   }

   @Override
   public @Nullable Float getFloat(String key) {
      return !this.payload.contains(key) ? null : this.payload.getFloat(key).orElse(null);
   }
}
