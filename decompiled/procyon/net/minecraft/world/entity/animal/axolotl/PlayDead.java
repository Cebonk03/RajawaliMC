// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.axolotl;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.behavior.Behavior;

public class PlayDead extends Behavior<Axolotl>
{
    public PlayDead() {
        super(ImmutableMap.of(MemoryModuleType.PLAY_DEAD_TICKS, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<Integer>)MemoryModuleType.HURT_BY_ENTITY, MemoryStatus.VALUE_PRESENT), 200);
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Axolotl owner) {
        return owner.isInWater();
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Axolotl entity, final long gameTime) {
        return entity.isInWater() && entity.getBrain().hasMemoryValue(MemoryModuleType.PLAY_DEAD_TICKS);
    }
    
    @Override
    protected void start(final ServerLevel level, final Axolotl entity, final long gameTime) {
        final Brain<Axolotl> brain = entity.getBrain();
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
    }
}
