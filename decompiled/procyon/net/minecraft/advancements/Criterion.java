// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements;

import net.minecraft.util.ExtraCodecs;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

record Criterion<T extends CriterionTriggerInstance>(CriterionTrigger<T> trigger, T triggerInstance) {
    private static final MapCodec<Criterion<?>> MAP_CODEC;
    public static final Codec<Criterion<?>> CODEC;
    
    private static <T extends CriterionTriggerInstance> Codec<Criterion<T>> criterionCodec(final CriterionTrigger<T> trigger) {
        return trigger.codec().xmap(criterionTrigger -> new Criterion(trigger, criterionTrigger), (Function<? super Criterion<T>, ? extends T>)Criterion::triggerInstance);
    }
    
    static {
        MAP_CODEC = ExtraCodecs.dispatchOptionalValue("trigger", "conditions", CriteriaTriggers.CODEC, (Function<? super Criterion<?>, ? extends CriterionTrigger<?>>)Criterion::trigger, (Function<? super CriterionTrigger<?>, ? extends Codec<? extends Criterion<?>>>)Criterion::criterionCodec);
        CODEC = Criterion.MAP_CODEC.codec();
    }
}
