/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot;

import java.util.function.Function;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

final class BuiltInLootTables$$Lambda
implements Function {
    private final String arg$1;
    private static transient /* synthetic */ String pzqYcvdttz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BuiltInLootTables$$Lambda(String string) {
        this.arg$1 = string;
    }

    public Object apply(Object object) {
        return BuiltInLootTables.lambda$makeDyeKeyMap$0(this.arg$1, (DyeColor)object);
    }
}

