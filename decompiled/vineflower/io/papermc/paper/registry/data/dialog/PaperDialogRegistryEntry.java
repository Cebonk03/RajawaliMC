package io.papermc.paper.registry.data.dialog;

import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.set.RegistryValueSetBuilder;
import io.papermc.paper.registry.set.RegistryValueSetBuilderImpl;
import net.minecraft.server.dialog.CommonDialogData;
import net.minecraft.server.dialog.Dialog;
import org.jspecify.annotations.Nullable;

public class PaperDialogRegistryEntry implements DialogRegistryEntry {
   protected @Nullable DialogBase dialogBase;
   protected @Nullable DialogType dialogType;
   protected final Conversions conversions;

   public PaperDialogRegistryEntry(Conversions conversions, @Nullable Dialog internal) {
      this.conversions = conversions;
      if (internal != null) {
         CommonDialogData common = internal.common();
         this.dialogBase = conversions.convert(common, PaperDialogCodecs.DIALOG_BASE_CODEC, CommonDialogData.MAP_CODEC.codec());
         this.dialogType = PaperDialogs.extractType(internal, conversions);
      }
   }

   @Override
   public DialogBase base() {
      return Checks.asConfigured(this.dialogBase, "dialogBase");
   }

   @Override
   public DialogType type() {
      return Checks.asConfigured(this.dialogType, "dialogType");
   }

   public static final class PaperBuilder
      extends PaperDialogRegistryEntry
      implements DialogRegistryEntry.Builder,
      PaperRegistryBuilder<Dialog, io.papermc.paper.dialog.Dialog> {
      public PaperBuilder(Conversions conversions, @Nullable Dialog internal) {
         super(conversions, internal);
      }

      @Override
      public RegistryValueSetBuilder<io.papermc.paper.dialog.Dialog, DialogRegistryEntry.Builder> registryValueSet() {
         return new RegistryValueSetBuilderImpl<>(RegistryKey.DIALOG, super.conversions);
      }

      @Override
      public DialogRegistryEntry.Builder base(DialogBase dialogBase) {
         super.dialogBase = Checks.asArgument(dialogBase, "dialogBase");
         return this;
      }

      @Override
      public DialogRegistryEntry.Builder type(DialogType dialogType) {
         super.dialogType = Checks.asArgument(dialogType, "dialogType");
         return this;
      }

      public Dialog build() {
         return PaperDialogs.constructDialog(this.base(), this.type(), super.conversions);
      }
   }
}
