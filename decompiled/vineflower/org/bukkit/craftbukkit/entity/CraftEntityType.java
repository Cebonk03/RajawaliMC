package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.RegistryKey;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;

public class CraftEntityType {
   private static final Map<org.bukkit.entity.EntityType, ResourceKey<EntityType<?>>> KEY_CACHE = Collections.synchronizedMap(
      new EnumMap<>(org.bukkit.entity.EntityType.class)
   );

   public static org.bukkit.entity.EntityType minecraftToBukkit(EntityType<?> minecraft) {
      Preconditions.checkArgument(minecraft != null);
      Registry<EntityType<?>> registry = CraftRegistry.getMinecraftRegistry(Registries.ENTITY_TYPE);
      org.bukkit.entity.EntityType bukkit = org.bukkit.Registry.ENTITY_TYPE
         .get(CraftNamespacedKey.fromMinecraft(registry.getResourceKey(minecraft).orElseThrow().identifier()));
      Preconditions.checkArgument(bukkit != null);
      return bukkit;
   }

   public static EntityType<?> bukkitToMinecraft(org.bukkit.entity.EntityType bukkit) {
      Preconditions.checkArgument(bukkit != null);
      return CraftRegistry.getMinecraftRegistry(Registries.ENTITY_TYPE)
         .getOptional(KEY_CACHE.computeIfAbsent(bukkit, type -> ResourceKey.create(Registries.ENTITY_TYPE, CraftNamespacedKey.toMinecraft(type.getKey()))))
         .orElseThrow();
   }

   public static Holder<EntityType<?>> bukkitToMinecraftHolder(org.bukkit.entity.EntityType bukkit) {
      Preconditions.checkArgument(bukkit != null);
      Registry<EntityType<?>> registry = CraftRegistry.getMinecraftRegistry(Registries.ENTITY_TYPE);
      if (registry.wrapAsHolder(bukkitToMinecraft(bukkit)) instanceof Holder.Reference<EntityType<?>> holder) {
         return holder;
      } else {
         throw new IllegalArgumentException(
            "No Reference holder found for " + bukkit + ", this can happen if a plugin creates its own sound effect with out properly registering it."
         );
      }
   }

   public static String bukkitToString(org.bukkit.entity.EntityType bukkit) {
      Preconditions.checkArgument(bukkit != null);
      return bukkit.getKey().toString();
   }

   public static org.bukkit.entity.EntityType stringToBukkit(String string) {
      Preconditions.checkArgument(string != null);
      string = FieldRename.convertEntityTypeName(ApiVersion.CURRENT, string);
      string = string.toLowerCase(Locale.ROOT);
      NamespacedKey key = NamespacedKey.fromString(string);
      return CraftRegistry.get(RegistryKey.ENTITY_TYPE, key, ApiVersion.CURRENT);
   }
}
