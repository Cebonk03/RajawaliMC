// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;

record EnchantmentActiveCheck(boolean active) implements LootItemCondition {
    public static final MapCodec<EnchantmentActiveCheck> CODEC;
    
    @Override
    public boolean test(final LootContext context) {
        return context.getParameter(LootContextParams.ENCHANTMENT_ACTIVE) == this.active;
    }
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.ENCHANTMENT_ACTIVE_CHECK;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(LootContextParams.ENCHANTMENT_ACTIVE);
    }
    
    public static Builder enchantmentActiveCheck() {
        return () -> new EnchantmentActiveCheck(true);
    }
    
    public static Builder enchantmentInactiveCheck() {
        return () -> new EnchantmentActiveCheck(false);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.BOOL.fieldOf("active").forGetter(EnchantmentActiveCheck::active)).apply(instance, EnchantmentActiveCheck::new));
    }
}
