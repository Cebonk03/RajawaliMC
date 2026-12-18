/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;

final class LootItemFunctions$$Lambda
implements BiFunction {
    private final List arg$1;
    private static transient /* synthetic */ String wQkopzxXlR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootItemFunctions$$Lambda(List list) {
        this.arg$1 = list;
    }

    public Object apply(Object object, Object object2) {
        return LootItemFunctions.lambda$compose$3(this.arg$1, (ItemStack)object, (LootContext)object2);
    }
}

