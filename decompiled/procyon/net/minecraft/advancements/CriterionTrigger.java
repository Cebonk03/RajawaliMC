// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import com.mojang.serialization.Codec;
import net.minecraft.server.PlayerAdvancements;

public interface CriterionTrigger<T extends CriterionTriggerInstance>
{
    void addPlayerListener(final PlayerAdvancements p0, final Listener<T> p1);
    
    void removePlayerListener(final PlayerAdvancements p0, final Listener<T> p1);
    
    void removePlayerListeners(final PlayerAdvancements p0);
    
    Codec<T> codec();
    
    default Criterion<T> createCriterion(final T triggerInstance) {
        return new Criterion<T>(this, triggerInstance);
    }
    
    record Listener<T extends CriterionTriggerInstance>(T trigger, AdvancementHolder advancement, String criterion) {
        public void run(final PlayerAdvancements playerAdvancements) {
            playerAdvancements.award(this.advancement, this.criterion);
        }
    }
}
