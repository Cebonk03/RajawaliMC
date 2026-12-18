// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.registry.modifiers.stable.impl;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.sensing.VillagerHostilesSensor;
import com.universeprojects.registry.modifiers.IRegistryModifier;

public final class VillagerHostileSensorModifier implements IRegistryModifier
{
    @Override
    public void bootStrap() {
        VillagerHostilesSensor.ACCEPTABLE_DISTANCE_FROM_HOSTILES.forEach((entityType, value) -> {
            entityType.hostileToVillagers = true;
            entityType.acceptableDistanceFromVillager = value;
        });
    }
}
