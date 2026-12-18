/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.entries;

import java.util.List;
import net.minecraft.world.level.storage.loot.entries.CompositeEntryBase;
import net.minecraft.world.level.storage.loot.entries.EntryGroup;

final class EntryGroup$$Lambda
implements CompositeEntryBase.CompositeEntryConstructor {
    private static transient /* synthetic */ String qIFdcpXryb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EntryGroup$$Lambda() {
    }

    public CompositeEntryBase create(List list, List list2) {
        return new EntryGroup(list, list2);
    }
}

