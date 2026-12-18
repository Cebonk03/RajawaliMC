package net.minecraft.server.bossevents;

import com.mojang.datafixers.util.Function10;
import java.util.Set;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent;

// $VF: synthetic class
final class CustomBossEvent$Packed$$Lambda implements Function10 {
   private CustomBossEvent$Packed$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9, Object var10) {
      return new CustomBossEvent.Packed(
         (Component)var1,
         (Boolean)var2,
         (Integer)var3,
         (Integer)var4,
         (BossEvent.BossBarColor)var5,
         (BossEvent.BossBarOverlay)var6,
         (Boolean)var7,
         (Boolean)var8,
         (Boolean)var9,
         (Set<UUID>)var10
      );
   }
}
