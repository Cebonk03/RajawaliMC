package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.FireworkMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaFirework extends CraftMetaItem implements FireworkMeta {
   static final CraftMetaItem.ItemMetaKeyType<Fireworks> FIREWORKS = new CraftMetaItem.ItemMetaKeyType<>(DataComponents.FIREWORKS, "Fireworks");
   static final CraftMetaItem.ItemMetaKey FLIGHT = new CraftMetaItem.ItemMetaKey("power");
   static final CraftMetaItem.ItemMetaKey EXPLOSIONS = new CraftMetaItem.ItemMetaKey("firework-effects");
   private List<FireworkEffect> effects;
   public Integer power;

   CraftMetaFirework(CraftMetaItem meta) {
      super(meta);
      if (meta instanceof CraftMetaFirework that) {
         this.power = that.power;
         if (that.effects != null) {
            this.effects = new ArrayList<>(that.effects);
         }
      }
   }

   CraftMetaFirework(DataComponentPatch tag, Set<DataComponentType<?>> extraHandledDcts) {
      super(tag, extraHandledDcts);
      getOrEmpty(tag, FIREWORKS).ifPresent(fireworks -> {
         this.power = fireworks.flightDuration();
         List<FireworkExplosion> fireworkEffects = fireworks.explosions();
         List<FireworkEffect> effects = this.effects = new ArrayList<>(fireworkEffects.size());

         for (int i = 0; i < fireworkEffects.size(); i++) {
            try {
               effects.add(getEffect(fireworkEffects.get(i)));
            } catch (IllegalArgumentException var6) {
            }
         }
      });
   }

   CraftMetaFirework(Map<String, Object> map) {
      super(map);
      Integer power = SerializableMeta.getObject(Integer.class, map, FLIGHT.BUKKIT, true);
      if (power != null) {
         this.power = power;
      }

      Iterable<?> effects = SerializableMeta.getObject(Iterable.class, map, EXPLOSIONS.BUKKIT, true);
      this.safelyAddEffects(effects, false);
   }

   public static FireworkEffect getEffect(FireworkExplosion explosion) {
      FireworkEffect.Builder effect = FireworkEffect.builder()
         .flicker(explosion.hasTwinkle())
         .trail(explosion.hasTrail())
         .with(getEffectType(explosion.shape()));

      for (int color : explosion.colors()) {
         effect.withColor(Color.fromRGB(color & 16777215));
      }

      for (int color : explosion.fadeColors()) {
         effect.withFade(Color.fromRGB(color & 16777215));
      }

      return effect.build();
   }

   public static FireworkExplosion getExplosion(FireworkEffect effect) {
      IntList colors = addColors(effect.getColors());
      IntList fadeColors = addColors(effect.getFadeColors());
      return new FireworkExplosion(getNBT(effect.getType()), colors, fadeColors, effect.hasTrail(), effect.hasFlicker());
   }

   public static FireworkExplosion.Shape getNBT(FireworkEffect.Type type) {
      switch (type) {
         case BALL:
            return FireworkExplosion.Shape.SMALL_BALL;
         case BALL_LARGE:
            return FireworkExplosion.Shape.LARGE_BALL;
         case STAR:
            return FireworkExplosion.Shape.STAR;
         case CREEPER:
            return FireworkExplosion.Shape.CREEPER;
         case BURST:
            return FireworkExplosion.Shape.BURST;
         default:
            throw new IllegalArgumentException("Unknown effect type " + type);
      }
   }

   static FireworkEffect.Type getEffectType(FireworkExplosion.Shape nbt) {
      switch (nbt) {
         case SMALL_BALL:
            return FireworkEffect.Type.BALL;
         case LARGE_BALL:
            return FireworkEffect.Type.BALL_LARGE;
         case STAR:
            return FireworkEffect.Type.STAR;
         case CREEPER:
            return FireworkEffect.Type.CREEPER;
         case BURST:
            return FireworkEffect.Type.BURST;
         default:
            throw new IllegalArgumentException("Unknown effect type " + nbt);
      }
   }

   @Override
   public boolean hasEffects() {
      return this.effects != null && !this.effects.isEmpty();
   }

   void safelyAddEffects(Iterable<?> collection, boolean throwOnOversize) {
      if (collection != null && (!(collection instanceof Collection) || !((Collection)collection).isEmpty())) {
         List<FireworkEffect> effects = this.effects;
         if (effects == null) {
            effects = this.effects = new ArrayList<>();
         }

         for (Object obj : collection) {
            Preconditions.checkArgument(obj instanceof FireworkEffect, "%s in %s is not a FireworkEffect", obj, collection);
            if (effects.size() + 1 > 256) {
               if (throwOnOversize) {
                  throw new IllegalArgumentException("Cannot have more than 256 firework effects");
               }
            } else {
               effects.add((FireworkEffect)obj);
            }
         }
      }
   }

   @Override
   void applyToItem(CraftMetaItem.Applicator tag) {
      super.applyToItem(tag);
      if (!this.isFireworkEmpty()) {
         List<FireworkExplosion> effects = new ArrayList<>();
         if (this.hasEffects()) {
            for (FireworkEffect effect : this.effects) {
               effects.add(getExplosion(effect));
            }
         }

         tag.put(FIREWORKS, new Fireworks(this.getPower(), effects));
      }
   }

   static IntList addColors(List<Color> colors) {
      if (colors.isEmpty()) {
         return IntList.of();
      }

      int[] colorArray = new int[colors.size()];
      int i = 0;

      for (Color color : colors) {
         colorArray[i++] = color.asRGB();
      }

      return IntList.of(colorArray);
   }

   @Override
   boolean isEmpty() {
      return super.isEmpty() && this.isFireworkEmpty();
   }

   boolean isFireworkEmpty() {
      return this.effects == null && !this.hasPower();
   }

   @Override
   public boolean hasPower() {
      return this.power != null;
   }

   @Override
   boolean equalsCommon(CraftMetaItem meta) {
      if (!super.equalsCommon(meta)) {
         return false;
      } else {
         return !(meta instanceof CraftMetaFirework other) ? true : Objects.equals(this.power, other.power) && Objects.equals(this.effects, other.effects);
      }
   }

   @Override
   boolean notUncommon(CraftMetaItem meta) {
      return super.notUncommon(meta) && (meta instanceof CraftMetaFirework || this.isFireworkEmpty());
   }

   @Override
   int applyHash() {
      int original;
      int hash = original = super.applyHash();
      if (this.hasPower()) {
         hash = 61 * hash + this.power;
      }

      if (this.effects != null) {
         hash = 61 * hash + 13 * this.effects.hashCode();
      }

      return hash != original ? CraftMetaFirework.class.hashCode() ^ hash : hash;
   }

   @Override
   ImmutableMap.Builder<String, Object> serialize(ImmutableMap.Builder<String, Object> builder) {
      super.serialize(builder);
      if (this.effects != null) {
         builder.put(EXPLOSIONS.BUKKIT, ImmutableList.copyOf(this.effects));
      }

      if (this.hasPower()) {
         builder.put(FLIGHT.BUKKIT, this.power);
      }

      return builder;
   }

   public CraftMetaFirework clone() {
      CraftMetaFirework meta = (CraftMetaFirework)super.clone();
      if (this.effects != null) {
         meta.effects = new ArrayList<>(this.effects);
      }

      return meta;
   }

   @Override
   public void addEffect(FireworkEffect effect) {
      Preconditions.checkArgument(effect != null, "FireworkEffect cannot be null");
      Preconditions.checkArgument(this.effects == null || this.effects.size() + 1 <= 256, "cannot have more than %s firework effects", 256);
      if (this.effects == null) {
         this.effects = new ArrayList<>();
      }

      this.effects.add(effect);
   }

   @Override
   public void addEffects(FireworkEffect... effects) {
      Preconditions.checkArgument(effects != null, "effects cannot be null");
      int initialSize = this.effects == null ? 0 : this.effects.size();
      Preconditions.checkArgument(initialSize + effects.length <= 256, "Cannot have more than %s firework effects", 256);
      if (effects.length != 0) {
         List<FireworkEffect> list = this.effects;
         if (list == null) {
            list = this.effects = new ArrayList<>();
         }

         for (FireworkEffect effect : effects) {
            Preconditions.checkArgument(effect != null, "effects cannot contain null FireworkEffect");
            list.add(effect);
         }
      }
   }

   @Override
   public void addEffects(Iterable<FireworkEffect> effects) {
      Preconditions.checkArgument(effects != null, "effects cannot be null");
      this.safelyAddEffects(effects, true);
   }

   @Override
   public List<FireworkEffect> getEffects() {
      return this.effects == null ? ImmutableList.of() : ImmutableList.copyOf(this.effects);
   }

   @Override
   public int getEffectsSize() {
      return this.effects == null ? 0 : this.effects.size();
   }

   @Override
   public void removeEffect(int index) {
      if (this.effects == null) {
         throw new IndexOutOfBoundsException("Index: " + index + ", Size: 0");
      }

      this.effects.remove(index);
   }

   @Override
   public void clearEffects() {
      this.effects = null;
   }

   @Override
   public int getPower() {
      return this.hasPower() ? this.power : 0;
   }

   @Override
   public void setPower(int power) {
      Preconditions.checkArgument(power >= 0, "power cannot be less than zero: %s", power);
      Preconditions.checkArgument(power <= 255, "power cannot be more than 255: %s", power);
      this.power = power;
   }
}
