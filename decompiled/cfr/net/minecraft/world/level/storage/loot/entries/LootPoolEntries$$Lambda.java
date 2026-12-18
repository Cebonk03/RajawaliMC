/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.entries;

import java.util.function.Function;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;

final class LootPoolEntries$$Lambda
implements Function {
    private static transient /* synthetic */ String cVMvWUcaFy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootPoolEntries$$Lambda() {
    }

    public Object apply(Object object) {
        return ((LootPoolEntryType)object).codec();
    }
}

