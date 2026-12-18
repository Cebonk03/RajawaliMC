package org.bukkit.craftbukkit;

import com.mojang.serialization.DataResult;
import io.papermc.paper.util.Holderable;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.gamerules.GameRule;
import org.bukkit.NamespacedKey;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CraftGameRule<T> extends org.bukkit.GameRule<T> implements Holderable<GameRule<T>> {
   public static final BiFunction<String, DataResult.Error<?>, IllegalArgumentException> INVALID_VALUE = (value, error) -> new IllegalArgumentException(
      "Invalid value: %s (%s)".formatted(value, error.message())
   );
   private final Holder<GameRule<T>> holder;

   public static <T> org.bukkit.GameRule<T> minecraftToBukkit(GameRule<T> minecraft) {
      return CraftRegistry.minecraftToBukkit(minecraft, Registries.GAME_RULE);
   }

   public static <T> GameRule<T> bukkitToMinecraft(org.bukkit.GameRule<T> bukkit) {
      return CraftRegistry.bukkitToMinecraft(bukkit);
   }

   public CraftGameRule(Holder<GameRule<?>> holder) {
      this.holder = (Holder<GameRule<T>>)holder;
   }

   public static <LEGACY, MODERN> org.bukkit.GameRule<LEGACY> wrap(
      org.bukkit.GameRule<MODERN> rule, Function<LEGACY, MODERN> fromLegacyToModern, Function<MODERN, LEGACY> toLegacyFromModern, Class<LEGACY> legacyClass
   ) {
      return new CraftGameRule.LegacyGameRuleWrapper<>(((CraftGameRule)rule).getHolder(), fromLegacyToModern, toLegacyFromModern, legacyClass);
   }

   @Override
   public Holder<GameRule<T>> getHolder() {
      return this.holder;
   }

   @Override
   public NamespacedKey getKey() {
      return Holderable.super.getKey();
   }

   @Override
   public int hashCode() {
      return Holderable.super.implHashCode();
   }

   @Override
   public boolean equals(Object obj) {
      return Holderable.super.implEquals(obj);
   }

   @Override
   public String toString() {
      return Holderable.super.implToString();
   }

   @Override
   public String getName() {
      return this.holder.getRegisteredName();
   }

   @Override
   public Class<T> getType() {
      return (Class<T>)(switch (this.getHandle().gameRuleType()) {
         case INT -> Integer.class;
         case BOOL -> Boolean.class;
      });
   }

   @Override
   public String translationKey() {
      return this.getHandle().getDescriptionId();
   }

   public static class LegacyGameRuleWrapper<LEGACY, MODERN> extends CraftGameRule<LEGACY> {
      private final Class<LEGACY> typeOverride;
      private final Function<LEGACY, MODERN> fromLegacyToModern;
      private final Function<MODERN, LEGACY> toLegacyFromModern;

      public LegacyGameRuleWrapper(
         Holder<GameRule<?>> holder, Function<LEGACY, MODERN> fromLegacyToModern, Function<MODERN, LEGACY> toLegacyFromModern, Class<LEGACY> typeOverride
      ) {
         super(holder);
         this.fromLegacyToModern = fromLegacyToModern;
         this.toLegacyFromModern = toLegacyFromModern;
         this.typeOverride = typeOverride;
      }

      public Function<LEGACY, MODERN> getFromLegacyToModern() {
         return this.fromLegacyToModern;
      }

      public Function<MODERN, LEGACY> getToLegacyFromModern() {
         return this.toLegacyFromModern;
      }

      @Override
      public Class<LEGACY> getType() {
         return this.typeOverride;
      }
   }
}
