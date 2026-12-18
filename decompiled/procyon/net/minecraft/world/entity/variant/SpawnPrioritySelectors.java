// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.variant;

import java.util.function.Function;
import com.mojang.serialization.Codec;
import java.util.List;

record SpawnPrioritySelectors(List<PriorityProvider.Selector<SpawnContext, SpawnCondition>> selectors) {
    public static final SpawnPrioritySelectors EMPTY;
    public static final Codec<SpawnPrioritySelectors> CODEC;
    
    public static SpawnPrioritySelectors single(final SpawnCondition condition, final int priority) {
        return new SpawnPrioritySelectors(PriorityProvider.single(condition, priority));
    }
    
    public static SpawnPrioritySelectors fallback(final int priority) {
        return new SpawnPrioritySelectors(PriorityProvider.alwaysTrue(priority));
    }
    
    static {
        EMPTY = new SpawnPrioritySelectors(List.of());
        CODEC = PriorityProvider.Selector.codec(SpawnCondition.CODEC).listOf().xmap((Function<? super List<PriorityProvider.Selector<Object, SpawnCondition>>, ? extends SpawnPrioritySelectors>)SpawnPrioritySelectors::new, (Function<? super SpawnPrioritySelectors, ? extends List<PriorityProvider.Selector<Object, SpawnCondition>>>)SpawnPrioritySelectors::selectors);
    }
}
