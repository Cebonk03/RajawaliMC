package com.universeprojects.registry.modifiers.stable.impl;

import com.universeprojects.registry.modifiers.IRegistryModifier;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;

public final class EntityTypeModifier implements IRegistryModifier {
   private int initialEntityTypeCount;

   @Override
   public void bootStrap() {
      Registry<EntityType<?>> entityTypeRegistry = BuiltInRegistries.ENTITY_TYPE;
      IdMap<Holder<EntityType<?>>> holderIdMap = entityTypeRegistry.asHolderIdMap();
      int len = entityTypeRegistry.size();

      for (this.initialEntityTypeCount = 0; this.initialEntityTypeCount < len; this.initialEntityTypeCount++) {
         Holder<EntityType<?>> entityTypeHolder = holderIdMap.byIdOrThrow(this.initialEntityTypeCount);
         EntityType<?> entityType = entityTypeHolder.value();
         entityType.isRedirectableProjectile = entityType.is(EntityTypeTags.REDIRECTABLE_PROJECTILE);
         entityType.canBurnInDayLight = entityType.is(EntityTypeTags.BURN_IN_DAYLIGHT);
         entityType.canBreatheUnderWater = entityType.is(EntityTypeTags.CAN_BREATHE_UNDER_WATER);
         org.bukkit.entity.EntityType var6 = org.bukkit.Registry.ENTITY_TYPE
            .get(CraftNamespacedKey.fromMinecraft(entityTypeRegistry.getResourceKey(entityType).orElseThrow().identifier()));
      }
   }

   @Override
   public boolean reloadConditions() {
      return this.initialEntityTypeCount != BuiltInRegistries.ENTITY_TYPE.size();
   }
}
