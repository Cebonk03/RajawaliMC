// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;

public class RunOne<E extends LivingEntity> extends GateBehavior<E>
{
    public RunOne(final List<Pair<? extends BehaviorControl<? super E>, Integer>> entryCondition) {
        this((Map)ImmutableMap.of(), entryCondition);
    }
    
    public RunOne(final Map<MemoryModuleType<?>, MemoryStatus> entryCondition, final List<Pair<? extends BehaviorControl<? super E>, Integer>> durations) {
        super(entryCondition, ImmutableSet.of(), OrderPolicy.SHUFFLED, RunningPolicy.RUN_ONE, durations);
    }
}
