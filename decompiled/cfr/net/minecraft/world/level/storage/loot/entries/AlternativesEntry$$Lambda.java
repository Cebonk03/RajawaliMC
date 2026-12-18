/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.entries;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.ComposableEntryContainer;

final class AlternativesEntry$$Lambda
implements ComposableEntryContainer {
    private final List arg$1;
    private static transient /* synthetic */ String YrvoUUaLoz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AlternativesEntry$$Lambda(List list) {
        this.arg$1 = list;
    }

    public boolean expand(LootContext lootContext, Consumer consumer) {
        return AlternativesEntry.lambda$compose$0(this.arg$1, lootContext, consumer);
    }
}

