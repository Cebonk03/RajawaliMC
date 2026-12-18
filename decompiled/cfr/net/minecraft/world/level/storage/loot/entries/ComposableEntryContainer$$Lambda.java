/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.entries;

import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.ComposableEntryContainer;

final class ComposableEntryContainer$$Lambda
implements ComposableEntryContainer {
    private final ComposableEntryContainer arg$1;
    private final ComposableEntryContainer arg$2;
    private static transient /* synthetic */ String FVNVybmbfM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ComposableEntryContainer$$Lambda(ComposableEntryContainer composableEntryContainer, ComposableEntryContainer composableEntryContainer2) {
        this.arg$1 = composableEntryContainer;
        this.arg$2 = composableEntryContainer2;
    }

    public boolean expand(LootContext lootContext, Consumer consumer) {
        return this.arg$1.lambda$or$3(this.arg$2, lootContext, consumer);
    }
}

