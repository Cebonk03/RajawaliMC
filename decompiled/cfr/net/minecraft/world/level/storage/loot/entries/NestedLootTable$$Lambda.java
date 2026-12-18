/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.entries;

import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

final class NestedLootTable$$Lambda
implements Consumer {
    private final ValidationContext arg$1;
    private static transient /* synthetic */ String cYKVWkmXeF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NestedLootTable$$Lambda(ValidationContext validationContext) {
        this.arg$1 = validationContext;
    }

    public void accept(Object object) {
        NestedLootTable.lambda$validate$7(this.arg$1, (LootTable)object);
    }
}

