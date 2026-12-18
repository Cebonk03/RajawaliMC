package net.minecraft.world.level;

import com.mojang.datafixers.util.Function3;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentTable;

// $VF: synthetic class
final class SpawnData$$Lambda implements Function3 {
   private SpawnData$$Lambda() {
   }

   @Override
   public Object apply(Object var1, Object var2, Object var3) {
      return new SpawnData((CompoundTag)var1, (Optional<SpawnData.CustomSpawnRules>)var2, (Optional<EquipmentTable>)var3);
   }
}
