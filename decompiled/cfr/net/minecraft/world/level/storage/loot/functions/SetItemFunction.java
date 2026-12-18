/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetItemFunction
extends LootItemConditionalFunction {
    public static final MapCodec<SetItemFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> SetItemFunction.commonFields(instance).and(((MapCodec)Item.CODEC.fieldOf("item")).forGetter(setItemFunction -> setItemFunction.item)).apply((Applicative<SetItemFunction, ?>)instance, SetItemFunction::new));
    private final Holder<Item> item;
    private static transient /* synthetic */ String wYwizPbOFB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetItemFunction(List<LootItemCondition> predicates, Holder<Item> item) {
        super(predicates);
        this.item = item;
    }

    public LootItemFunctionType<SetItemFunction> getType() {
        return LootItemFunctions.SET_ITEM;
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        return stack.transmuteCopy(this.item.value());
    }
}

