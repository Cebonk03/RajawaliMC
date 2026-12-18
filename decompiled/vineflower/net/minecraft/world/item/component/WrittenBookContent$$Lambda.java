package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function5;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;

// $VF: synthetic class
final class WrittenBookContent$$Lambda implements Function5 {
   private WrittenBookContent$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5) {
      return new WrittenBookContent((Filterable<String>)var1, (String)var2, (Integer)var3, (List<Filterable<Component>>)var4, (Boolean)var5);
   }
}
