/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.entries;

import java.util.List;
import net.minecraft.world.level.storage.loot.entries.CompositeEntryBase;
import net.minecraft.world.level.storage.loot.entries.SequentialEntry;

final class SequentialEntry$$Lambda
implements CompositeEntryBase.CompositeEntryConstructor {
    private static transient /* synthetic */ String PUMLqmmNcP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SequentialEntry$$Lambda() {
    }

    public CompositeEntryBase create(List list, List list2) {
        return new SequentialEntry(list, list2);
    }
}

