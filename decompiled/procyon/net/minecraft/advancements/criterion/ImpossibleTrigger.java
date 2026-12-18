// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.CriterionTriggerInstance;
import com.mojang.serialization.Codec;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.advancements.CriterionTrigger;

public class ImpossibleTrigger implements CriterionTrigger<TriggerInstance>
{
    @Override
    public void addPlayerListener(final PlayerAdvancements playerAdvancements, final Listener<TriggerInstance> listener) {
    }
    
    @Override
    public void removePlayerListener(final PlayerAdvancements playerAdvancements, final Listener<TriggerInstance> listener) {
    }
    
    @Override
    public void removePlayerListeners(final PlayerAdvancements playerAdvancements) {
    }
    
    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }
    
    record TriggerInstance() implements CriterionTriggerInstance {
        public static final Codec<TriggerInstance> CODEC;
        
        @Override
        public void validate(final CriterionValidator validator) {
        }
        
        static {
            CODEC = MapCodec.unitCodec(new TriggerInstance());
        }
    }
}
