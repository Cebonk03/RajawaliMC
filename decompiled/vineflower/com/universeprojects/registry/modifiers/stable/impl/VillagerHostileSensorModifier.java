package com.universeprojects.registry.modifiers.stable.impl;

import com.universeprojects.registry.modifiers.IRegistryModifier;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;

public final class VillagerHostileSensorModifier implements IRegistryModifier {
   @Override
   public void bootStrap() {
      VillagerHostilesSensor.ACCEPTABLE_DISTANCE_FROM_HOSTILES.forEach((entityType, value) -> {
         entityType.hostileToVillagers = true;
         entityType.acceptableDistanceFromVillager = value;
      });
   }
}
