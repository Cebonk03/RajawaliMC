/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import com.google.common.collect.Sets;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public record ValueCheckCondition(NumberProvider provider, IntRange range) implements LootItemCondition
{
    public static final MapCodec<ValueCheckCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)NumberProviders.CODEC.fieldOf("value")).forGetter(ValueCheckCondition::provider), ((MapCodec)IntRange.CODEC.fieldOf("range")).forGetter(ValueCheckCondition::range)).apply((Applicative<ValueCheckCondition, ?>)instance, ValueCheckCondition::new));
    private static transient /* synthetic */ String iBkgaNBcjn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.VALUE_CHECK;
    }

    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Sets.union(this.provider.getReferencedContextParams(), this.range.getReferencedContextParams());
    }

    @Override
    public boolean test(LootContext context) {
        return this.range.test(context, this.provider.getInt(context));
    }

    public static LootItemCondition.Builder hasValue(NumberProvider provider, IntRange range) {
        return () -> new ValueCheckCondition(provider, range);
    }
}

