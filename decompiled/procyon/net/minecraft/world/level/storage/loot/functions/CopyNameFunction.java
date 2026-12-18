// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootContextArg;
import com.mojang.serialization.MapCodec;

public class CopyNameFunction extends LootItemConditionalFunction
{
    public static final MapCodec<CopyNameFunction> CODEC;
    private final LootContextArg<Object> source;
    
    private CopyNameFunction(final List<LootItemCondition> predicates, final LootContextArg<?> source) {
        super(predicates);
        this.source = LootContextArg.cast(source);
    }
    
    @Override
    public LootItemFunctionType<CopyNameFunction> getType() {
        return LootItemFunctions.COPY_NAME;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(this.source.contextParam());
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final Nameable value = this.source.get(context);
        if (value instanceof Nameable) {
            final Nameable nameable = value;
            stack.set(DataComponents.CUSTOM_NAME, nameable.getCustomName());
        }
        return stack;
    }
    
    public static Builder<?> copyName(final LootContextArg<?> source) {
        return LootItemConditionalFunction.simpleBuilder(predicates -> new CopyNameFunction(predicates, source));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((App<RecordCodecBuilder.Mu<LootItemConditionalFunction>, LootContextArg<Object>>)LootContextArg.ENTITY_OR_BLOCK.fieldOf("source").forGetter(copyNameFunction -> copyNameFunction.source)).apply(instance, CopyNameFunction::new));
    }
}
