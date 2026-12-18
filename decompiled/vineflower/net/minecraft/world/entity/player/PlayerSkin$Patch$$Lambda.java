package net.minecraft.world.entity.player;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.core.ClientAsset;

// $VF: synthetic class
final class PlayerSkin$Patch$$Lambda implements Function4 {
   private PlayerSkin$Patch$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3, Object var4) {
      return PlayerSkin.Patch.create(
         (Optional<ClientAsset.ResourceTexture>)var1,
         (Optional<ClientAsset.ResourceTexture>)var2,
         (Optional<ClientAsset.ResourceTexture>)var3,
         (Optional<PlayerModelType>)var4
      );
   }
}
