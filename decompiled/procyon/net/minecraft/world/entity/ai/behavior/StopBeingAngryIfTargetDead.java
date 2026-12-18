// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.EntityType;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import java.util.UUID;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;

public class StopBeingAngryIfTargetDead
{
    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.ANGRY_AT)).apply(instance, angryAt -> (level, entity, gameTime) -> {
            final Entity patt0$temp = level.getEntity(instance.get(angryAt));
            if (patt0$temp instanceof final LivingEntity target) {
                if (target.getType() != EntityType.PLAYER || (level.getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS) && target.isDeadOrDying())) {
                    angryAt.erase();
                }
            }
            return 1;
        }));
    }
}
