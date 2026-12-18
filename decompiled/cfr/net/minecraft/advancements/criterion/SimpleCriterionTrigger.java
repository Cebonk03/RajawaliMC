/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.advancements.criterion;

import com.google.common.collect.Sets;
import com.universeprojects.config.UniverseConfig;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.criterion.ContextAwarePredicate;
import net.minecraft.advancements.criterion.CriterionValidator;
import net.minecraft.advancements.criterion.EntityPredicate;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.LootContext;

public abstract class SimpleCriterionTrigger<T extends SimpleInstance>
implements CriterionTrigger<T> {
    @Override
    public final void addPlayerListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<T> listener) {
        if (UniverseConfig.disableCriterionTrigger) {
            return;
        }
        playerAdvancements.criterionData.computeIfAbsent(this, managerx -> UniverseConfig.enableAsynchronousInventoryUpdates ? Sets.newConcurrentHashSet() : Sets.newHashSet()).add(listener);
    }

    @Override
    public final void removePlayerListener(PlayerAdvancements playerAdvancements, CriterionTrigger.Listener<T> listener) {
        if (UniverseConfig.disableCriterionTrigger) {
            return;
        }
        Set<CriterionTrigger.Listener<?>> set = playerAdvancements.criterionData.get(this);
        if (set != null) {
            set.remove(listener);
            if (set.isEmpty()) {
                playerAdvancements.criterionData.remove(this);
            }
        }
    }

    @Override
    public final void removePlayerListeners(PlayerAdvancements playerAdvancements) {
        if (UniverseConfig.disableCriterionTrigger) {
            return;
        }
        playerAdvancements.criterionData.remove(this);
    }

    protected void trigger(ServerPlayer player, Predicate<T> testTrigger) {
        if (UniverseConfig.disableCriterionTrigger) {
            return;
        }
        PlayerAdvancements advancements = player.getAdvancements();
        Set<CriterionTrigger.Listener<?>> set = advancements.criterionData.get(this);
        if (set != null && !set.isEmpty()) {
            LootContext lootContext = null;
            CriterionTrigger.Listener[] list = null;
            int index = 0;
            for (CriterionTrigger.Listener<?> listener : set) {
                Optional<ContextAwarePredicate> optional;
                SimpleInstance simpleInstance = (SimpleInstance)listener.trigger();
                if (!testTrigger.test(simpleInstance) || !(optional = simpleInstance.player()).isEmpty() && !optional.get().matches(lootContext = lootContext == null ? EntityPredicate.createContext(player, player) : lootContext)) continue;
                if (list == null) {
                    list = new CriterionTrigger.Listener[set.size()];
                }
                list[index++] = listener;
            }
            if (list != null) {
                for (int itr = 0; itr < index; ++itr) {
                    list[itr].run(advancements);
                }
            }
        }
    }

    public static interface SimpleInstance
    extends CriterionTriggerInstance {
        @Override
        default public void validate(CriterionValidator validator) {
            validator.validateEntity(this.player(), "player");
        }

        public Optional<ContextAwarePredicate> player();
    }
}

