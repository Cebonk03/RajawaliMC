package net.minecraft.server.dialog;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import java.util.Optional;

// $VF: synthetic class
final class MultiActionDialog$$Lambda implements Function4 {
   private MultiActionDialog$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new MultiActionDialog((CommonDialogData)var1, (List<ActionButton>)var2, (Optional<ActionButton>)var3, (Integer)var4);
   }
}
