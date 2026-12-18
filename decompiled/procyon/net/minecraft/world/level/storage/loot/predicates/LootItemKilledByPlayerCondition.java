// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;

public class LootItemKilledByPlayerCondition implements LootItemCondition
{
    private static final LootItemKilledByPlayerCondition INSTANCE;
    public static final MapCodec<LootItemKilledByPlayerCondition> CODEC;
    
    private LootItemKilledByPlayerCondition() {
    }
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.KILLED_BY_PLAYER;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(LootContextParams.LAST_DAMAGE_PLAYER);
    }
    
    @Override
    public boolean test(final LootContext context) {
        return context.hasParameter(LootContextParams.LAST_DAMAGE_PLAYER);
    }
    
    public static Builder killedByPlayer() {
        return () -> LootItemKilledByPlayerCondition.INSTANCE;
    }
    
    static {
        INSTANCE = new LootItemKilledByPlayerCondition();
        CODEC = MapCodec.unit(LootItemKilledByPlayerCondition.INSTANCE);
    }
}
