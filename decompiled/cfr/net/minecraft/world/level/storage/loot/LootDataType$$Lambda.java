/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;

final class LootDataType$$Lambda
implements LootDataType.Validator {
    private static transient /* synthetic */ String NenfjAgCFv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootDataType$$Lambda() {
    }

    public void run(ValidationContext validationContext, ResourceKey resourceKey, Object object) {
        LootDataType.lambda$createLootTableValidator$1(validationContext, resourceKey, (LootTable)object);
    }
}

