// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import java.util.Collection;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiFunction;
import java.util.List;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public class SequenceFunction implements LootItemFunction
{
    public static final MapCodec<SequenceFunction> CODEC;
    public static final Codec<SequenceFunction> INLINE_CODEC;
    private final List<LootItemFunction> functions;
    private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;
    
    private SequenceFunction(final List<LootItemFunction> functions) {
        this.functions = functions;
        this.compositeFunction = LootItemFunctions.compose(functions);
    }
    
    public static SequenceFunction of(final List<LootItemFunction> functions) {
        return new SequenceFunction(List.copyOf((Collection<? extends LootItemFunction>)functions));
    }
    
    @Override
    public ItemStack apply(final ItemStack stack, final LootContext context) {
        return this.compositeFunction.apply(stack, context);
    }
    
    @Override
    public void validate(final ValidationContext context) {
        super.validate(context);
        for (int i = 0; i < this.functions.size(); ++i) {
            this.functions.get(i).validate(context.forChild(new ProblemReporter.IndexedFieldPathElement("functions", i)));
        }
    }
    
    @Override
    public LootItemFunctionType<SequenceFunction> getType() {
        return LootItemFunctions.SEQUENCE;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LootItemFunctions.TYPED_CODEC.listOf().fieldOf("functions").forGetter(sequenceFunction -> sequenceFunction.functions)).apply(instance, SequenceFunction::new));
        INLINE_CODEC = LootItemFunctions.TYPED_CODEC.listOf().xmap((Function<? super List<LootItemFunction>, ? extends SequenceFunction>)SequenceFunction::new, sequenceFunction -> sequenceFunction.functions);
    }
}
