// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import java.util.Objects;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.function.Predicate;
import net.minecraft.world.entity.Mob;

public class MeleeAttack
{
    public static <T extends Mob> OneShot<T> create(final int attackCooldown) {
        return create(mob -> true, attackCooldown);
    }
    
    public static <T extends Mob> OneShot<T> create(final Predicate<T> canAttack, final int attackCooldown) {
        return BehaviorBuilder.create(instance -> instance.group(instance.registered(MemoryModuleType.LOOK_TARGET), instance.present(MemoryModuleType.ATTACK_TARGET), instance.absent(MemoryModuleType.ATTACK_COOLING_DOWN), instance.present(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)).apply(instance, (memoryAccessor, memoryAccessor1, memoryAccessor2, memoryAccessor3) -> (level, entity, gameTime) -> {
            final LivingEntity livingEntity = instance.get(memoryAccessor1);
            if (canAttack.test(entity) && !isHoldingUsableNonMeleeWeapon(entity) && entity.isWithinMeleeAttackRange(livingEntity) && instance.get(memoryAccessor3).contains(livingEntity)) {
                memoryAccessor.set(new EntityTracker(livingEntity, true));
                entity.swing(InteractionHand.MAIN_HAND);
                entity.doHurtTarget(level, livingEntity);
                memoryAccessor2.setWithExpiry(true, attackCooldown);
                return 1;
            }
            else {
                return 0;
            }
        }));
    }
    
    private static boolean isHoldingUsableNonMeleeWeapon(final Mob mob) {
        Objects.requireNonNull(mob);
        return mob.isHolding(mob::canUseNonMeleeWeapon);
    }
}
