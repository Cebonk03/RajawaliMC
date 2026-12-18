/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import org.slf4j.Logger;

public class SetItemDamageFunction
extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final MapCodec<SetItemDamageFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> SetItemDamageFunction.commonFields(instance).and(instance.group(((MapCodec)NumberProviders.CODEC.fieldOf("damage")).forGetter(setItemDamageFunction -> setItemDamageFunction.damage), ((MapCodec)Codec.BOOL.fieldOf("add")).orElse(false).forGetter(setItemDamageFunction -> setItemDamageFunction.add))).apply((Applicative<SetItemDamageFunction, ?>)instance, SetItemDamageFunction::new));
    private final NumberProvider damage;
    private final boolean add;
    private static transient /* synthetic */ String aEZoIPbfVU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SetItemDamageFunction(List<LootItemCondition> predicates, NumberProvider damage, boolean add) {
        super(predicates);
        this.damage = damage;
        this.add = add;
    }

    public LootItemFunctionType<SetItemDamageFunction> getType() {
        return LootItemFunctions.SET_DAMAGE;
    }

    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.damage.getReferencedContextParams();
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (stack.isDamageableItem()) {
            int maxDamage = stack.getMaxDamage();
            float f = this.add ? 1.0f - (float)stack.getDamageValue() / (float)maxDamage : 0.0f;
            float f1 = 1.0f - Mth.clamp(this.damage.getFloat(context) + f, 0.0f, 1.0f);
            stack.setDamageValue(Mth.floor(f1 * (float)maxDamage));
        } else {
            LOGGER.warn("Couldn't set damage of loot item {}", (Object)stack);
        }
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setDamage(NumberProvider damageValue) {
        return SetItemDamageFunction.simpleBuilder(list -> new SetItemDamageFunction((List<LootItemCondition>)list, damageValue, false));
    }

    public static LootItemConditionalFunction.Builder<?> setDamage(NumberProvider damageValue, boolean add) {
        return SetItemDamageFunction.simpleBuilder(list -> new SetItemDamageFunction((List<LootItemCondition>)list, damageValue, add));
    }
}

