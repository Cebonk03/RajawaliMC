// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.LootContext;
import com.mojang.serialization.MapCodec;

record InvertedLootItemCondition(LootItemCondition term) implements LootItemCondition {
    public static final MapCodec<InvertedLootItemCondition> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.INVERTED;
    }
    
    @Override
    public boolean test(final LootContext context) {
        return !this.term.test(context);
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.term.getReferencedContextParams();
    }
    
    @Override
    public void validate(final ValidationContext context) {
        super.validate(context);
        this.term.validate(context);
    }
    
    public static Builder invert(final Builder toInvert) {
        final InvertedLootItemCondition invertedLootItemCondition = new InvertedLootItemCondition(toInvert.build());
        return () -> invertedLootItemCondition;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LootItemCondition.DIRECT_CODEC.fieldOf("term").forGetter(InvertedLootItemCondition::term)).apply(instance, InvertedLootItemCondition::new));
    }
}
