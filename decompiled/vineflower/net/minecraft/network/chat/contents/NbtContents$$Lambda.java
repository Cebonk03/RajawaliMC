package net.minecraft.network.chat.contents;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.data.DataSource;

// $VF: synthetic class
final class NbtContents$$Lambda implements Function4 {
   private NbtContents$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return new NbtContents((String)var1, (Boolean)var2, (Optional<Component>)var3, (DataSource)var4);
   }
}
