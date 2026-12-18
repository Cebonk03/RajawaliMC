/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.level;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

public interface ServerEntityGetter
extends EntityGetter {
    public ServerLevel getLevel();

    default public @Nullable Player getNearestPlayer(TargetingConditions targetingConditions, LivingEntity source) {
        return this.getNearestEntity(this.players(), targetingConditions, source, source.getX(), source.getY(), source.getZ());
    }

    default public @Nullable Player getNearestPlayer(TargetingConditions targetingConditions, LivingEntity source, double x, double y, double z) {
        return this.getNearestEntity(this.players(), targetingConditions, source, x, y, z);
    }

    default public @Nullable Player getNearestPlayer(TargetingConditions targetingConditions, double x, double y, double z) {
        return this.getNearestEntity(this.players(), targetingConditions, null, x, y, z);
    }

    default public <T extends LivingEntity> @Nullable T getNearestEntity(Class<? extends T> entityClass, TargetingConditions targetingConditions, @Nullable LivingEntity source, double x, double y, double z, AABB area) {
        return (T)this.getNearestEntity(this.getEntitiesOfClass(entityClass, area, entity -> true), targetingConditions, source, x, y, z);
    }

    default public @Nullable LivingEntity getNearestEntity(TagKey<EntityType<?>> types, TargetingConditions targetingConditions, @Nullable LivingEntity source, double x, double y, double z, AABB area) {
        double d = Double.MAX_VALUE;
        LivingEntity livingEntity = null;
        for (LivingEntity livingEntity1 : this.getEntitiesOfClass(LivingEntity.class, area, livingEntity2 -> livingEntity2.getType().is(types))) {
            double d1;
            if (!targetingConditions.test(this.getLevel(), source, livingEntity1) || !((d1 = livingEntity1.distanceToSqr(x, y, z)) < d)) continue;
            d = d1;
            livingEntity = livingEntity1;
        }
        return livingEntity;
    }

    default public <T extends LivingEntity> @Nullable T getNearestEntity(List<? extends T> entities, TargetingConditions targetingConditions, @Nullable LivingEntity source, double x, double y, double z) {
        double d = -1.0;
        LivingEntity livingEntity = null;
        for (LivingEntity livingEntity1 : entities) {
            if (!targetingConditions.test(this.getLevel(), source, livingEntity1)) continue;
            double d1 = livingEntity1.distanceToSqr(x, y, z);
            if (d != -1.0 && !(d1 < d)) continue;
            d = d1;
            livingEntity = livingEntity1;
        }
        return (T)livingEntity;
    }

    default public List<Player> getNearbyPlayers(TargetingConditions targetingConditions, LivingEntity source, AABB area) {
        ArrayList<Player> list = new ArrayList<Player>();
        for (Player player : this.players()) {
            if (!area.contains(player.getX(), player.getY(), player.getZ()) || !targetingConditions.test(this.getLevel(), source, player)) continue;
            list.add(player);
        }
        return list;
    }

    default public <T extends LivingEntity> List<T> getNearbyEntities(Class<T> entityClass, TargetingConditions targetingConditions, LivingEntity source, AABB area) {
        List<LivingEntity> entitiesOfClass = this.getEntitiesOfClass(entityClass, area, entity -> true);
        ArrayList<LivingEntity> list = new ArrayList<LivingEntity>();
        for (LivingEntity livingEntity : entitiesOfClass) {
            if (!targetingConditions.test(this.getLevel(), source, livingEntity)) continue;
            list.add(livingEntity);
        }
        return list;
    }
}

