// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment;

import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.DataResult;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.util.ProblemReporter;
import com.mojang.serialization.Codec;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.Optional;

record ConditionalEffect<T>(T effect, Optional<LootItemCondition> requirements) {
    public static Codec<LootItemCondition> conditionCodec(final ContextKeySet contextKeySet) {
        return LootItemCondition.DIRECT_CODEC.validate(lootItemCondition -> {
            final ProblemReporter.Collector collector = new ProblemReporter.Collector();
            final ValidationContext validationContext = new ValidationContext(collector, contextKeySet);
            lootItemCondition.validate(validationContext);
            return collector.isEmpty() ? DataResult.success(lootItemCondition) : DataResult.error(() -> "Validation error in enchantment effect condition: " + collector.getReport());
        });
    }
    
    public static <T> Codec<ConditionalEffect<T>> codec(final Codec<T> codec, final ContextKeySet contextKeySet) {
        return RecordCodecBuilder.create(instance -> instance.group(codec.fieldOf("effect").forGetter(ConditionalEffect::effect), conditionCodec(contextKeySet).optionalFieldOf("requirements").forGetter(ConditionalEffect::requirements)).apply(instance, ConditionalEffect::new));
    }
    
    public boolean matches(final LootContext context) {
        return this.requirements.isEmpty() || this.requirements.get().test(context);
    }
}
