package net.minecraft.server.dialog;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;
import net.minecraft.core.HolderSet;

// $VF: synthetic class
final class DialogListDialog$$Lambda implements Function5 {
   private DialogListDialog$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new DialogListDialog((CommonDialogData)var1, (HolderSet<Dialog>)var2, (Optional<ActionButton>)var3, (Integer)var4, (Integer)var5);
   }
}
