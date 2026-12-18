// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.core.BlockPos;
import java.util.function.Consumer;

public enum InsideBlockEffectType
{
    FREEZE(entity -> {
        entity.setIsInPowderSnow(true);
        if (entity.canFreeze() && !entity.freezeLocked) {
            entity.setTicksFrozen(Math.min(entity.getTicksRequiredToFreeze(), entity.getTicksFrozen() + 1));
        }
        return;
    }), 
    CLEAR_FREEZE(Entity::clearFreeze), 
    FIRE_IGNITE(BaseFireBlock::fireIgnite), 
    LAVA_IGNITE((entity, pos) -> entity.lavaIgnite(pos)), 
    EXTINGUISH(Entity::clearFire);
    
    public final int ordinal;
    private final Applier effect;
    
    private InsideBlockEffectType(final Consumer<Entity> effect) {
        this((entity, block) -> effect.accept(entity));
    }
    
    private InsideBlockEffectType(final Applier effect) {
        this.ordinal = this.ordinal();
        this.effect = effect;
    }
    
    public Applier effect() {
        return this.effect;
    }
    
    @FunctionalInterface
    public interface Applier
    {
        void affect(final Entity p0, final BlockPos p1);
    }
}
