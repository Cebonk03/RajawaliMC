package org.bukkit.potion;

import java.util.Map;
import org.bukkit.Color;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.jetbrains.annotations.NotNull;

@Deprecated(since = "1.20.3", forRemoval = true)
public abstract class PotionEffectTypeWrapper extends PotionEffectType {
   protected PotionEffectTypeWrapper() {
   }

   @NotNull
   public PotionEffectType getType() {
      return this;
   }

   @Override
   public boolean isInstant() {
      return this.getType().isInstant();
   }

   @NotNull
   @Override
   public Color getColor() {
      return this.getType().getColor();
   }

   @NotNull
   @Override
   public NamespacedKey getKey() {
      return this.getType().getKey();
   }

   @NotNull
   @Override
   public Map<Attribute, AttributeModifier> getEffectAttributes() {
      return this.getType().getEffectAttributes();
   }

   @Override
   public double getAttributeModifierAmount(@NotNull Attribute attribute, int effectAmplifier) {
      return this.getType().getAttributeModifierAmount(attribute, effectAmplifier);
   }

   @NotNull
   @Override
   public PotionEffectType.Category getEffectCategory() {
      return this.getType().getEffectCategory();
   }

   @NotNull
   @Override
   public String translationKey() {
      return this.getType().translationKey();
   }
}
