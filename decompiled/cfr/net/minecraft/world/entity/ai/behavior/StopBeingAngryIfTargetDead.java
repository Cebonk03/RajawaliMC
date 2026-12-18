/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.gamerules.GameRules;

public class StopBeingAngryIfTargetDead {
    private static transient /* synthetic */ String GHIyspZuhi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.ANGRY_AT)).apply(instance, angryAt -> (level, entity, gameTime) -> {
            LivingEntity target;
            Entity patt0$temp = level.getEntity((UUID)instance.get(angryAt));
            if (patt0$temp instanceof LivingEntity && ((target = (LivingEntity)patt0$temp).getType() != EntityType.PLAYER || level.getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS).booleanValue() && target.isDeadOrDying())) {
                angryAt.erase();
            }
            return true;
        }));
    }
}

