// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment;

import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import net.minecraft.util.context.ContextKeySet;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.Optional;

record TargetedConditionalEffect<T>(EnchantmentTarget enchanted, EnchantmentTarget affected, T effect, Optional<LootItemCondition> requirements) {
    public static <S> Codec<TargetedConditionalEffect<S>> codec(final Codec<S> codec, final ContextKeySet contextKeySet) {
        return RecordCodecBuilder.create(instance -> instance.group(EnchantmentTarget.CODEC.fieldOf("enchanted").forGetter(TargetedConditionalEffect::enchanted), EnchantmentTarget.CODEC.fieldOf("affected").forGetter(TargetedConditionalEffect::affected), codec.fieldOf("effect").forGetter(TargetedConditionalEffect::effect), ConditionalEffect.conditionCodec(contextKeySet).optionalFieldOf("requirements").forGetter(TargetedConditionalEffect::requirements)).apply(instance, TargetedConditionalEffect::new));
    }
    
    public static <S> Codec<TargetedConditionalEffect<S>> equipmentDropsCodec(final Codec<S> codec, final ContextKeySet contextKeySet) {
        return RecordCodecBuilder.create(instance -> instance.group(EnchantmentTarget.CODEC.validate(target -> (target != EnchantmentTarget.DAMAGING_ENTITY) ? DataResult.success(target) : DataResult.error(() -> "enchanted must be attacker or victim")).fieldOf("enchanted").forGetter(TargetedConditionalEffect::enchanted), codec.fieldOf("effect").forGetter(TargetedConditionalEffect::effect), ConditionalEffect.conditionCodec(contextKeySet).optionalFieldOf("requirements").forGetter(TargetedConditionalEffect::requirements)).apply(instance, (enchanted, effect, requirements) -> new TargetedConditionalEffect(enchanted, EnchantmentTarget.VICTIM, effect, requirements)));
    }
    
    public boolean matches(final LootContext context) {
        return this.requirements.isEmpty() || this.requirements.get().test(context);
    }
}
