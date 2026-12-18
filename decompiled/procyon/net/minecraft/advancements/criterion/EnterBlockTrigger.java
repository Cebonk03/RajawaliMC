// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.world.level.block.state.StateDefinition;
import com.mojang.serialization.DataResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Holder;
import java.util.Optional;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class EnterBlockTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final BlockState state) {
        this.trigger(player, trigger -> trigger.matches(state));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<Holder<Block>> block, Optional<StatePropertiesPredicate> state) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        private static DataResult<TriggerInstance> validate(final TriggerInstance triggerInstance) {
            return triggerInstance.block.flatMap(holder -> triggerInstance.state.flatMap(statePropertiesPredicate -> statePropertiesPredicate.checkState(holder.value().getStateDefinition())).map(string -> DataResult.error(() -> "Block" + String.valueOf(holder) + " has no property " + string))).orElseGet(() -> DataResult.success(triggerInstance));
        }
        
        public static Criterion<TriggerInstance> entersBlock(final Block block) {
            return CriteriaTriggers.ENTER_BLOCK.createCriterion(new TriggerInstance(Optional.empty(), (Optional<Holder<Block>>)Optional.of(block.builtInRegistryHolder()), Optional.empty()));
        }
        
        public boolean matches(final BlockState state) {
            return (!this.block.isPresent() || state.is(this.block.get())) && (!this.state.isPresent() || this.state.get().matches(state));
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), BuiltInRegistries.BLOCK.holderByNameCodec().optionalFieldOf("block").forGetter(TriggerInstance::block), StatePropertiesPredicate.CODEC.optionalFieldOf("state").forGetter(TriggerInstance::state)).apply(instance, TriggerInstance::new)).validate(TriggerInstance::validate);
        }
    }
}
