package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function11;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

// $VF: synthetic class
final class PlayerTeam$Packed$$Lambda implements Function11 {
   private PlayerTeam$Packed$$Lambda() {
   }

   @Override
   public Object apply(
      Object var1, Object var2, Object var3, Object var4, Object var5, Object var6, Object var7, Object var8, Object var9, Object var10, Object var11
   ) {
      return new PlayerTeam.Packed(
         (String)var1,
         (Optional<Component>)var2,
         (Optional<ChatFormatting>)var3,
         (Boolean)var4,
         (Boolean)var5,
         (Component)var6,
         (Component)var7,
         (Team.Visibility)var8,
         (Team.Visibility)var9,
         (Team.CollisionRule)var10,
         (List<String>)var11
      );
   }
}
