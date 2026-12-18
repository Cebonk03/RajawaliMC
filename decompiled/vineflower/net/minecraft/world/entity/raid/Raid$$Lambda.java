package net.minecraft.world.entity.raid;

import com.mojang.datafixers.util.Function13;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;

// $VF: synthetic class
final class Raid$$Lambda implements Function13 {
   private Raid$$Lambda() {
   }

   @Override
   public Object apply(
      Object var1,
      Object var2,
      Object var3,
      Object var4,
      Object var5,
      Object var6,
      Object var7,
      Object var8,
      Object var9,
      Object var10,
      Object var11,
      Object var12,
      Object var13
   ) {
      return new Raid(
         (Boolean)var1,
         (Boolean)var2,
         (Long)var3,
         (Integer)var4,
         (Integer)var5,
         (Integer)var6,
         (Integer)var7,
         (Float)var8,
         (Integer)var9,
         (Raid.RaidStatus)var10,
         (BlockPos)var11,
         (Set<UUID>)var12,
         (Optional<CraftPersistentDataContainer>)var13
      );
   }
}
