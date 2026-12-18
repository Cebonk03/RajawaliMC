/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;

public class SequenceFunction
implements LootItemFunction {
    public static final MapCodec<SequenceFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)LootItemFunctions.TYPED_CODEC.listOf().fieldOf("functions")).forGetter(sequenceFunction -> sequenceFunction.functions)).apply((Applicative<SequenceFunction, ?>)instance, SequenceFunction::new));
    public static final Codec<SequenceFunction> INLINE_CODEC = LootItemFunctions.TYPED_CODEC.listOf().xmap(SequenceFunction::new, sequenceFunction -> sequenceFunction.functions);
    private final List<LootItemFunction> functions;
    private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;
    private static transient /* synthetic */ String QDRBTmvPlb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SequenceFunction(List<LootItemFunction> functions) {
        this.functions = functions;
        this.compositeFunction = LootItemFunctions.compose(functions);
    }

    public static SequenceFunction of(List<LootItemFunction> functions) {
        return new SequenceFunction(List.copyOf(functions));
    }

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        return this.compositeFunction.apply(stack, context);
    }

    @Override
    public void validate(ValidationContext context) {
        LootItemFunction.super.validate(context);
        for (int i = 0; i < this.functions.size(); ++i) {
            this.functions.get(i).validate(context.forChild(new ProblemReporter.IndexedFieldPathElement("functions", i)));
        }
    }

    public LootItemFunctionType<SequenceFunction> getType() {
        return LootItemFunctions.SEQUENCE;
    }
}

