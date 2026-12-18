package com.universeprojects.settings.impl;

import java.util.function.Consumer;
import net.minecraft.world.entity.EntityType;

// $VF: synthetic class
final class ProjectileHitBox$$Lambda implements Consumer {
   private final String[] arg$1;

   private ProjectileHitBox$$Lambda(String[] var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1) {
      ProjectileHitBox.lambda$updateSettings$0(this.arg$1, (EntityType)var1);
   }
}
