/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.parameters;

import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

final class LootContextParamSets$$Lambda
implements Supplier {
    private final Identifier arg$1;
    private static transient /* synthetic */ String ytFkYumlUs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootContextParamSets$$Lambda(Identifier identifier) {
        this.arg$1 = identifier;
    }

    public Object get() {
        return LootContextParamSets.lambda$static$1(this.arg$1);
    }
}

