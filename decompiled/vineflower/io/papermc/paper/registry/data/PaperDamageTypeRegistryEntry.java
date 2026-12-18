package io.papermc.paper.registry.data;

import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.world.damagesource.DamageEffects;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DeathMessageType;
import org.bukkit.craftbukkit.damage.CraftDamageEffect;
import org.bukkit.craftbukkit.damage.CraftDamageType;
import org.bukkit.damage.DamageEffect;
import org.jspecify.annotations.Nullable;

public class PaperDamageTypeRegistryEntry implements DamageTypeRegistryEntry {
   protected @Nullable String messageId;
   protected @Nullable DamageScaling scaling;
   protected @Nullable Float exhaustion;
   protected DamageEffects effects = DamageEffects.HURT;
   protected DeathMessageType deathMessageType = DeathMessageType.DEFAULT;
   protected final Conversions conversions;

   public PaperDamageTypeRegistryEntry(Conversions conversions, @Nullable DamageType internal) {
      this.conversions = conversions;
      if (internal != null) {
         this.messageId = internal.msgId();
         this.scaling = internal.scaling();
         this.exhaustion = internal.exhaustion();
         this.effects = internal.effects();
         this.deathMessageType = internal.deathMessageType();
      }
   }

   @Override
   public String messageId() {
      return Checks.asConfigured(this.messageId, "messageId");
   }

   @Override
   public org.bukkit.damage.DamageScaling damageScaling() {
      return CraftDamageType.damageScalingToBukkit(Checks.asConfigured(this.scaling, "scaling"));
   }

   @Override
   public float exhaustion() {
      return Checks.asConfigured(this.exhaustion, "exhaustion");
   }

   @Override
   public DamageEffect damageEffect() {
      return CraftDamageEffect.toBukkit(this.effects);
   }

   @Override
   public org.bukkit.damage.DeathMessageType deathMessageType() {
      return CraftDamageType.deathMessageTypeToBukkit(this.deathMessageType);
   }

   public static final class PaperBuilder
      extends PaperDamageTypeRegistryEntry
      implements DamageTypeRegistryEntry.Builder,
      PaperRegistryBuilder<DamageType, org.bukkit.damage.DamageType> {
      public PaperBuilder(Conversions conversions, @Nullable DamageType internal) {
         super(conversions, internal);
      }

      @Override
      public DamageTypeRegistryEntry.Builder messageId(String messageId) {
         super.messageId = Checks.asArgument(messageId, "messageId");
         return this;
      }

      @Override
      public DamageTypeRegistryEntry.Builder damageScaling(org.bukkit.damage.DamageScaling scaling) {
         super.scaling = CraftDamageType.damageScalingToNMS(Checks.asArgument(scaling, "scaling"));
         return this;
      }

      @Override
      public DamageTypeRegistryEntry.Builder exhaustion(float exhaustion) {
         super.exhaustion = exhaustion;
         return this;
      }

      @Override
      public DamageTypeRegistryEntry.Builder damageEffect(DamageEffect effect) {
         super.effects = ((CraftDamageEffect)Checks.asArgument(effect, "effects")).getHandle();
         return this;
      }

      @Override
      public DamageTypeRegistryEntry.Builder deathMessageType(org.bukkit.damage.DeathMessageType deathMessageType) {
         super.deathMessageType = CraftDamageType.deathMessageTypeToNMS(Checks.asArgument(deathMessageType, "deathMessageType"));
         return this;
      }

      public DamageType build() {
         return new DamageType(
            Checks.asConfigured(super.messageId, "messageId"),
            Checks.asConfigured(super.scaling, "scaling"),
            Checks.asConfigured(super.exhaustion, "exhaustion"),
            super.effects,
            super.deathMessageType
         );
      }
   }
}
