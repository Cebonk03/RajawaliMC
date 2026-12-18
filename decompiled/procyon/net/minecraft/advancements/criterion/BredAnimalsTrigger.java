// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class BredAnimalsTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final Animal parent, final Animal partner, final AgeableMob child) {
        final LootContext lootContext = EntityPredicate.createContext(player, parent);
        final LootContext lootContext2 = EntityPredicate.createContext(player, partner);
        final LootContext lootContext3 = (child != null) ? EntityPredicate.createContext(player, child) : null;
        this.trigger(player, instance -> instance.matches(lootContext, lootContext1, lootContext2));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> parent, Optional<ContextAwarePredicate> partner, Optional<ContextAwarePredicate> child) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> bredAnimals() {
            return CriteriaTriggers.BRED_ANIMALS.createCriterion(new TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()));
        }
        
        public static Criterion<TriggerInstance> bredAnimals(final EntityPredicate.Builder child) {
            return CriteriaTriggers.BRED_ANIMALS.createCriterion(new TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(EntityPredicate.wrap(child))));
        }
        
        public static Criterion<TriggerInstance> bredAnimals(final Optional<EntityPredicate> parent, final Optional<EntityPredicate> partner, final Optional<EntityPredicate> child) {
            return CriteriaTriggers.BRED_ANIMALS.createCriterion(new TriggerInstance(Optional.empty(), EntityPredicate.wrap(parent), EntityPredicate.wrap(partner), EntityPredicate.wrap(child)));
        }
        
        public boolean matches(final LootContext parentContext, final LootContext partnerContext, final LootContext childContext) {
            return (!this.child.isPresent() || (childContext != null && this.child.get().matches(childContext))) && ((matches(this.parent, parentContext) && matches(this.partner, partnerContext)) || (matches(this.parent, partnerContext) && matches(this.partner, parentContext)));
        }
        
        private static boolean matches(final Optional<ContextAwarePredicate> predicate, final LootContext context) {
            return predicate.isEmpty() || predicate.get().matches(context);
        }
        
        @Override
        public void validate(final CriterionValidator validator) {
            super.validate(validator);
            validator.validateEntity(this.parent, "parent");
            validator.validateEntity(this.partner, "partner");
            validator.validateEntity(this.child, "child");
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("parent").forGetter(TriggerInstance::parent), EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("partner").forGetter(TriggerInstance::partner), EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("child").forGetter(TriggerInstance::child)).apply(instance, TriggerInstance::new));
        }
    }
}
