// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderGetter;
import java.util.Optional;
import java.util.Iterator;
import net.minecraft.world.entity.EntityType;
import java.util.Set;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootContext;
import com.google.common.collect.Sets;
import com.google.common.collect.Lists;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import java.util.Collection;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;

public class KilledByArrowTrigger extends SimpleCriterionTrigger<TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    public void trigger(final ServerPlayer player, final Collection<Entity> victims, final ItemStack firedFromWeapon) {
        final List<LootContext> list = (List<LootContext>)Lists.newArrayList();
        final Set<EntityType<?>> set = (Set<EntityType<?>>)Sets.newHashSet();
        for (final Entity entity : victims) {
            set.add(entity.getType());
            list.add(EntityPredicate.createContext(player, entity));
        }
        this.trigger(player, triggerInstance -> triggerInstance.matches(list, set.size(), firedFromWeapon));
    }
    
    record TriggerInstance(Optional<ContextAwarePredicate> player, List<ContextAwarePredicate> victims, MinMaxBounds.Ints uniqueEntityTypes, Optional<ItemPredicate> firedFromWeapon) implements SimpleInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        public static Criterion<TriggerInstance> crossbowKilled(final HolderGetter<Item> itemRegistry, final EntityPredicate.Builder... victims) {
            return CriteriaTriggers.KILLED_BY_ARROW.createCriterion(new TriggerInstance(Optional.empty(), EntityPredicate.wrap(victims), MinMaxBounds.Ints.ANY, Optional.of(ItemPredicate.Builder.item().of(itemRegistry, Items.CROSSBOW).build())));
        }
        
        public static Criterion<TriggerInstance> crossbowKilled(final HolderGetter<Item> itemRegistry, final MinMaxBounds.Ints uniqueEntityTypes) {
            return CriteriaTriggers.KILLED_BY_ARROW.createCriterion(new TriggerInstance(Optional.empty(), List.of(), uniqueEntityTypes, Optional.of(ItemPredicate.Builder.item().of(itemRegistry, Items.CROSSBOW).build())));
        }
        
        public boolean matches(final Collection<LootContext> context, final int uniqueEntityTypes, final ItemStack firedFromWeapon) {
            if (!this.firedFromWeapon.isPresent() || (firedFromWeapon != null && this.firedFromWeapon.get().test(firedFromWeapon))) {
                if (!this.victims.isEmpty()) {
                    final List<LootContext> list = (List<LootContext>)Lists.newArrayList((Iterable<?>)context);
                    for (final ContextAwarePredicate contextAwarePredicate : this.victims) {
                        boolean flag = false;
                        final Iterator<LootContext> iterator = list.iterator();
                        while (iterator.hasNext()) {
                            final LootContext lootContext = iterator.next();
                            if (contextAwarePredicate.matches(lootContext)) {
                                iterator.remove();
                                flag = true;
                                break;
                            }
                        }
                        if (!flag) {
                            return false;
                        }
                    }
                }
                return this.uniqueEntityTypes.matches(uniqueEntityTypes);
            }
            return false;
        }
        
        @Override
        public void validate(final CriterionValidator validator) {
            super.validate(validator);
            validator.validateEntities(this.victims, "victims");
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player), EntityPredicate.ADVANCEMENT_CODEC.listOf().optionalFieldOf("victims", List.of()).forGetter(TriggerInstance::victims), MinMaxBounds.Ints.CODEC.optionalFieldOf("unique_entity_types", MinMaxBounds.Ints.ANY).forGetter(TriggerInstance::uniqueEntityTypes), ItemPredicate.CODEC.optionalFieldOf("fired_from_weapon").forGetter(TriggerInstance::firedFromWeapon)).apply(instance, TriggerInstance::new));
        }
    }
}
