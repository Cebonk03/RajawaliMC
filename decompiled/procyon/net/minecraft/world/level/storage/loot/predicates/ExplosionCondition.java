// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;

public class ExplosionCondition implements LootItemCondition
{
    private static final ExplosionCondition INSTANCE;
    public static final MapCodec<ExplosionCondition> CODEC;
    
    private ExplosionCondition() {
    }
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.SURVIVES_EXPLOSION;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(LootContextParams.EXPLOSION_RADIUS);
    }
    
    @Override
    public boolean test(final LootContext context) {
        final Float _float = context.getOptionalParameter(LootContextParams.EXPLOSION_RADIUS);
        if (_float != null) {
            final RandomSource random = context.getRandom();
            final float f = 1.0f / _float;
            return random.nextFloat() < f;
        }
        return true;
    }
    
    public static Builder survivesExplosion() {
        return () -> ExplosionCondition.INSTANCE;
    }
    
    static {
        INSTANCE = new ExplosionCondition();
        CODEC = MapCodec.unit(ExplosionCondition.INSTANCE);
    }
}
