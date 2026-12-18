// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class TradeTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final AbstractVillager villager, final ItemStack stack) {
        final LootContext lootContext = EntityPredicate.createContext(player, villager);
        this.trigger(player, instance -> instance.matches(lootContext, stack));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> villager, Optional<ItemPredicate> item) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> tradedWithVillager() {
            return CriteriaTriggers.TRADE.createCriterion(new TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty()));
        }
        
        public static Criterion<TriggerInstance> tradedWithVillager(final EntityPredicate.Builder villager) {
            return CriteriaTriggers.TRADE.createCriterion(new TriggerInstance(Optional.of(EntityPredicate.wrap(villager)), Optional.empty(), Optional.empty()));
        }
        
        public boolean matches(final LootContext context, final ItemStack stack) {
            return (!this.villager.isPresent() || this.villager.get().matches(context)) && (!this.item.isPresent() || this.item.get().test(stack));
        }
        
        @Override
        public void validate(final CriterionValidator validator) {
            super.validate(validator);
            validator.validateEntity(this.villager, "villager");
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("villager").forGetter(TriggerInstance::villager), ItemPredicate.CODEC.optionalFieldOf("item").forGetter(TriggerInstance::item)).apply(instance, TriggerInstance::new));
        }
    }
}
