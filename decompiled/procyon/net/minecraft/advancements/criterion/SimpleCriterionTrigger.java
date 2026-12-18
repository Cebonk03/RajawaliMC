// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import net.minecraft.advancements.CriterionTriggerInstance;
import java.util.Optional;
import java.util.Iterator;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.entity.Entity;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import com.google.common.collect.Sets;
import java.util.Set;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.advancements.CriterionTrigger;

public abstract class SimpleCriterionTrigger<T extends SimpleInstance> implements CriterionTrigger<T>
{
    @Override
    public final void addPlayerListener(final PlayerAdvancements playerAdvancements, final Listener<T> listener) {
        if (UniverseConfig.disableCriterionTrigger) {
            return;
        }
        playerAdvancements.criterionData.computeIfAbsent((SimpleCriterionTrigger<?>)this, managerx -> UniverseConfig.enableAsynchronousInventoryUpdates ? Sets.newConcurrentHashSet() : Sets.newHashSet()).add((Object)listener);
    }
    
    @Override
    public final void removePlayerListener(final PlayerAdvancements playerAdvancements, final Listener<T> listener) {
        if (UniverseConfig.disableCriterionTrigger) {
            return;
        }
        final Set<Listener<T>> set = (Set<Listener<T>>)playerAdvancements.criterionData.get(this);
        if (set != null) {
            set.remove(listener);
            if (set.isEmpty()) {
                playerAdvancements.criterionData.remove(this);
            }
        }
    }
    
    @Override
    public final void removePlayerListeners(final PlayerAdvancements playerAdvancements) {
        if (UniverseConfig.disableCriterionTrigger) {
            return;
        }
        playerAdvancements.criterionData.remove(this);
    }
    
    protected void trigger(final ServerPlayer player, final Predicate<T> testTrigger) {
        if (UniverseConfig.disableCriterionTrigger) {
            return;
        }
        final PlayerAdvancements advancements = player.getAdvancements();
        final Set<Listener<T>> set = (Set<Listener<T>>)advancements.criterionData.get(this);
        if (set != null && !set.isEmpty()) {
            LootContext lootContext = null;
            Listener<T>[] list = null;
            int index = 0;
            for (final Listener<T> listener : set) {
                final T simpleInstance = listener.trigger();
                if (testTrigger.test(simpleInstance)) {
                    final Optional<ContextAwarePredicate> optional = simpleInstance.player();
                    if (!optional.isEmpty() && !optional.get().matches(lootContext = ((lootContext == null) ? EntityPredicate.createContext(player, player) : lootContext))) {
                        continue;
                    }
                    if (list == null) {
                        list = new Listener[set.size()];
                    }
                    list[index++] = listener;
                }
            }
            if (list != null) {
                for (int itr = 0; itr < index; ++itr) {
                    list[itr].run(advancements);
                }
            }
        }
    }
    
    public interface SimpleInstance extends CriterionTriggerInstance
    {
        default void validate(final CriterionValidator validator) {
            validator.validateEntity(this.player(), "player");
        }
        
        Optional<ContextAwarePredicate> player();
    }
}
