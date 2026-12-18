/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot;

import java.util.function.Function;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootContextArg;

final class LootContextArg$ArgCodecBuilder$$Lambda
implements Function {
    private final Function arg$1;
    private static transient /* synthetic */ String MdlCcfzkkL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootContextArg$ArgCodecBuilder$$Lambda(Function function) {
        this.arg$1 = function;
    }

    public Object apply(Object object) {
        return LootContextArg.ArgCodecBuilder.lambda$anyItemStack$3(this.arg$1, (LootContext.ItemStackTarget)object);
    }
}

