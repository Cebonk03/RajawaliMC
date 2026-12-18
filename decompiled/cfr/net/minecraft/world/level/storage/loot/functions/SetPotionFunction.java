/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetPotionFunction
extends LootItemConditionalFunction {
    public static final MapCodec<SetPotionFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> SetPotionFunction.commonFields(instance).and(((MapCodec)Potion.CODEC.fieldOf("id")).forGetter(setPotionFunction -> setPotionFunction.potion)).apply((Applicative<SetPotionFunction, ?>)instance, SetPotionFunction::new));
    private final Holder<Potion> potion;
    private static transient /* synthetic */ String YgEwyFooeS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetPotionFunction(List<LootItemCondition> predicates, Holder<Potion> potion) {
        super(predicates);
        this.potion = potion;
    }

    public LootItemFunctionType<SetPotionFunction> getType() {
        return LootItemFunctions.SET_POTION;
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        stack.update(DataComponents.POTION_CONTENTS, PotionContents.EMPTY, this.potion, PotionContents::withPotion);
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setPotion(Holder<Potion> potion) {
        return SetPotionFunction.simpleBuilder(list -> new SetPotionFunction((List<LootItemCondition>)list, potion));
    }
}

