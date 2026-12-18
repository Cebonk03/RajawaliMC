// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.world.entity.EntityType;
import net.minecraft.tags.TagKey;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.EntityGetter;

public interface ServerEntityGetter extends EntityGetter
{
    ServerLevel getLevel();
    
    default Player getNearestPlayer(final TargetingConditions targetingConditions, final LivingEntity source) {
        return this.getNearestEntity(this.players(), targetingConditions, source, source.getX(), source.getY(), source.getZ());
    }
    
    default Player getNearestPlayer(final TargetingConditions targetingConditions, final LivingEntity source, final double x, final double y, final double z) {
        return this.getNearestEntity(this.players(), targetingConditions, source, x, y, z);
    }
    
    default Player getNearestPlayer(final TargetingConditions targetingConditions, final double x, final double y, final double z) {
        return this.getNearestEntity(this.players(), targetingConditions, (LivingEntity)null, x, y, z);
    }
    
    default <T extends LivingEntity> T getNearestEntity(final Class<? extends T> entityClass, final TargetingConditions targetingConditions, final LivingEntity source, final double x, final double y, final double z, final AABB area) {
        return this.getNearestEntity((List<? extends T>)this.getEntitiesOfClass((Class<? extends T>)entityClass, area, entity -> true), targetingConditions, source, x, y, z);
    }
    
    default LivingEntity getNearestEntity(final TagKey<EntityType<?>> types, final TargetingConditions targetingConditions, final LivingEntity source, final double x, final double y, final double z, final AABB area) {
        double d = Double.MAX_VALUE;
        LivingEntity livingEntity = null;
        LivingEntity livingEntity2 = null;
        final Iterator<LivingEntity> iterator = this.getEntitiesOfClass(LivingEntity.class, area, livingEntity2 -> livingEntity2.getType().is(types)).iterator();
        while (iterator.hasNext()) {
            livingEntity2 = iterator.next();
            if (targetingConditions.test(this.getLevel(), source, livingEntity2)) {
                final double d2 = livingEntity2.distanceToSqr(x, y, z);
                if (d2 >= d) {
                    continue;
                }
                d = d2;
                livingEntity = livingEntity2;
            }
        }
        return livingEntity;
    }
    
    default <T extends LivingEntity> T getNearestEntity(final List<? extends T> entities, final TargetingConditions targetingConditions, final LivingEntity source, final double x, final double y, final double z) {
        double d = -1.0;
        T livingEntity = null;
        for (final T livingEntity2 : entities) {
            if (targetingConditions.test(this.getLevel(), source, livingEntity2)) {
                final double d2 = livingEntity2.distanceToSqr(x, y, z);
                if (d != -1.0 && d2 >= d) {
                    continue;
                }
                d = d2;
                livingEntity = livingEntity2;
            }
        }
        return livingEntity;
    }
    
    default List<Player> getNearbyPlayers(final TargetingConditions targetingConditions, final LivingEntity source, final AABB area) {
        final List<Player> list = new ArrayList<Player>();
        for (final Player player : this.players()) {
            if (area.contains(player.getX(), player.getY(), player.getZ()) && targetingConditions.test(this.getLevel(), source, player)) {
                list.add(player);
            }
        }
        return list;
    }
    
    default <T extends LivingEntity> List<T> getNearbyEntities(final Class<T> entityClass, final TargetingConditions targetingConditions, final LivingEntity source, final AABB area) {
        final List<T> entitiesOfClass = this.getEntitiesOfClass(entityClass, area, entity -> true);
        final List<T> list = new ArrayList<T>();
        for (final T livingEntity : entitiesOfClass) {
            if (targetingConditions.test(this.getLevel(), source, livingEntity)) {
                list.add(livingEntity);
            }
        }
        return list;
    }
}
