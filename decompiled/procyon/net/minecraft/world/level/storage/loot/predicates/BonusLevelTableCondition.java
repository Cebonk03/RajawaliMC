// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;

record BonusLevelTableCondition(Holder<Enchantment> enchantment, List<Float> values) implements LootItemCondition {
    public static final MapCodec<BonusLevelTableCondition> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.TABLE_BONUS;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(LootContextParams.TOOL);
    }
    
    @Override
    public boolean test(final LootContext context) {
        final ItemStack itemStack = context.getOptionalParameter(LootContextParams.TOOL);
        final int i = (itemStack != null) ? EnchantmentHelper.getItemEnchantmentLevel(this.enchantment, itemStack) : 0;
        final float f = this.values.get(Math.min(i, this.values.size() - 1));
        return context.getRandom().nextFloat() < f;
    }
    
    public static Builder bonusLevelFlatChance(final Holder<Enchantment> enchantment, final float... values) {
        final List<Float> list = new ArrayList<Float>(values.length);
        for (final float f : values) {
            list.add(f);
        }
        return () -> new BonusLevelTableCondition(enchantment, list);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Enchantment.CODEC.fieldOf("enchantment").forGetter(BonusLevelTableCondition::enchantment), ExtraCodecs.nonEmptyList(Codec.FLOAT.listOf()).fieldOf("chances").forGetter(BonusLevelTableCondition::values)).apply(instance, BonusLevelTableCondition::new));
    }
}
