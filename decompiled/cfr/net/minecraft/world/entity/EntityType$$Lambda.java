/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.level.Level;

final class EntityType$$Lambda
implements EntityType.EntityFactory {
    private static transient /* synthetic */ String nQevRZQXei = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntityType$$Lambda() {
    }

    public Entity create(EntityType entityType, Level level) {
        return new FishingHook(entityType, level);
    }
}

