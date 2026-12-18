// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.entity.Entity;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.Collection;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class FishingRodHookedTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final ItemStack rod, final FishingHook entity, final Collection<ItemStack> stacks) {
        final LootContext lootContext = EntityPredicate.createContext(player, (entity.getHookedIn() != null) ? entity.getHookedIn() : entity);
        this.trigger(player, instance -> instance.matches(rod, lootContext, stacks));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<ItemPredicate> rod, Optional<ContextAwarePredicate> entity, Optional<ItemPredicate> item) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> fishedItem(final Optional<ItemPredicate> rod, final Optional<EntityPredicate> entity, final Optional<ItemPredicate> item) {
            return CriteriaTriggers.FISHING_ROD_HOOKED.createCriterion(new TriggerInstance(Optional.empty(), rod, EntityPredicate.wrap(entity), item));
        }
        
        public boolean matches(final ItemStack rod, final LootContext context, final Collection<ItemStack> stacks) {
            if (this.rod.isPresent() && !this.rod.get().test(rod)) {
                return false;
            }
            if (this.entity.isPresent() && !this.entity.get().matches(context)) {
                return false;
            }
            if (this.item.isPresent()) {
                boolean flag = false;
                final Entity entity = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
                if (entity instanceof final ItemEntity itemEntity) {
                    if (this.item.get().test(itemEntity.getItem())) {
                        flag = true;
                    }
                }
                for (final ItemStack itemStack : stacks) {
                    if (this.item.get().test(itemStack)) {
                        flag = true;
                        break;
                    }
                }
                if (!flag) {
                    return false;
                }
            }
            return true;
        }
        
        @Override
        public void validate(final CriterionValidator validator) {
            super.validate(validator);
            validator.validateEntity(this.entity, "entity");
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), ItemPredicate.CODEC.optionalFieldOf("rod").forGetter(TriggerInstance::rod), EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("entity").forGetter(TriggerInstance::entity), ItemPredicate.CODEC.optionalFieldOf("item").forGetter(TriggerInstance::item)).apply(instance, TriggerInstance::new));
        }
    }
}
