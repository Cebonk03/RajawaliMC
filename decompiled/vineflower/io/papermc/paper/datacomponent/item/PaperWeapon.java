package io.papermc.paper.datacomponent.item;

import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperWeapon(net.minecraft.world.item.component.Weapon impl) implements Weapon, Handleable<net.minecraft.world.item.component.Weapon> {
   public net.minecraft.world.item.component.Weapon getHandle() {
      return this.impl;
   }

   @Override
   public int itemDamagePerAttack() {
      return this.impl.itemDamagePerAttack();
   }

   @Override
   public float disableBlockingForSeconds() {
      return this.impl.disableBlockingForSeconds();
   }

   static final class BuilderImpl implements Weapon.Builder {
      private int itemDamagePerAttack = 1;
      private float disableBlockingForSeconds;

      @Override
      public Weapon.Builder itemDamagePerAttack(int damage) {
         Preconditions.checkArgument(damage >= 0, "damage must be non-negative, was %s", damage);
         this.itemDamagePerAttack = damage;
         return this;
      }

      @Override
      public Weapon.Builder disableBlockingForSeconds(float seconds) {
         Preconditions.checkArgument(seconds >= 0.0F, "seconds must be non-negative, was %s", seconds);
         this.disableBlockingForSeconds = seconds;
         return this;
      }

      public Weapon build() {
         return new PaperWeapon(new net.minecraft.world.item.component.Weapon(this.itemDamagePerAttack, this.disableBlockingForSeconds));
      }
   }
}
