// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import com.google.common.collect.ImmutableMap;

public class VillagerHostilesSensor extends NearestVisibleLivingEntitySensor
{
    public static final ImmutableMap<EntityType<?>, Float> ACCEPTABLE_DISTANCE_FROM_HOSTILES;
    
    @Override
    protected boolean isMatchingEntity(final ServerLevel level, final LivingEntity entity, final LivingEntity target) {
        return this.isHostile(target) && this.isClose(entity, target);
    }
    
    private boolean isClose(final LivingEntity attacker, final LivingEntity target) {
        final float f = target.getType().acceptableDistanceFromVillager;
        return target.distanceToSqr(attacker) <= f * f;
    }
    
    @Override
    protected MemoryModuleType<LivingEntity> getMemory() {
        return MemoryModuleType.NEAREST_HOSTILE;
    }
    
    private boolean isHostile(final LivingEntity entity) {
        return entity.getType().hostileToVillagers;
    }
    
    static {
        ACCEPTABLE_DISTANCE_FROM_HOSTILES = ImmutableMap.builder().put(EntityType.DROWNED, 8.0f).put((EntityType<Drowned>)EntityType.EVOKER, 12.0f).put((EntityType<Drowned>)EntityType.HUSK, 8.0f).put((EntityType<Drowned>)EntityType.ILLUSIONER, 12.0f).put((EntityType<Drowned>)EntityType.PILLAGER, 15.0f).put((EntityType<Drowned>)EntityType.RAVAGER, 12.0f).put((EntityType<Drowned>)EntityType.VEX, 8.0f).put((EntityType<Drowned>)EntityType.VINDICATOR, 10.0f).put((EntityType<Drowned>)EntityType.ZOGLIN, 10.0f).put((EntityType<Drowned>)EntityType.ZOMBIE, 8.0f).put((EntityType<Drowned>)EntityType.ZOMBIE_VILLAGER, 8.0f).build();
    }
}
