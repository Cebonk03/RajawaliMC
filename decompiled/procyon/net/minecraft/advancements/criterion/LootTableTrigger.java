// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class LootTableTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final ResourceKey<LootTable> lootTable) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(lootTable));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, ResourceKey<LootTable> lootTable) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> lootTableUsed(final ResourceKey<LootTable> lootTable) {
            return CriteriaTriggers.GENERATE_LOOT.createCriterion(new TriggerInstance(Optional.empty(), lootTable));
        }
        
        public boolean matches(final ResourceKey<LootTable> lootTable) {
            return this.lootTable == lootTable;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), LootTable.KEY_CODEC.fieldOf("loot_table").forGetter(TriggerInstance::lootTable)).apply(instance, TriggerInstance::new));
        }
    }
}
