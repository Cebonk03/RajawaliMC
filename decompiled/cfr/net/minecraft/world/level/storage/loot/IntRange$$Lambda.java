/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot;

import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

final class IntRange$$Lambda
implements IntRange.IntChecker {
    private final NumberProvider arg$1;
    private final NumberProvider arg$2;
    private static transient /* synthetic */ String cFRDBSmdVR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private IntRange$$Lambda(NumberProvider numberProvider, NumberProvider numberProvider2) {
        this.arg$1 = numberProvider;
        this.arg$2 = numberProvider2;
    }

    @Override
    public boolean test(LootContext lootContext, int n) {
        return IntRange.lambda$new$12(this.arg$1, this.arg$2, lootContext, n);
    }
}

