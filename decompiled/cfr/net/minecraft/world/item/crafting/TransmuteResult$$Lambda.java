/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import java.util.function.Function;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.TransmuteResult;

final class TransmuteResult$$Lambda
implements Function {
    private final TransmuteResult arg$1;
    private static transient /* synthetic */ String SuWmpKjBTs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TransmuteResult$$Lambda(TransmuteResult transmuteResult) {
        this.arg$1 = transmuteResult;
    }

    public Object apply(Object object) {
        return TransmuteResult.lambda$validate$2(this.arg$1, (ItemStack)object);
    }
}

