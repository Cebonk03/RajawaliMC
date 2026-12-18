/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;

final class LootItemRandomChanceWithEnchantedBonusCondition$$Lambda
implements Function3 {
    private static transient /* synthetic */ String slSKGZQQoy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootItemRandomChanceWithEnchantedBonusCondition$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new LootItemRandomChanceWithEnchantedBonusCondition(((Float)object).floatValue(), (LevelBasedValue)object2, (Holder)object3);
    }
}

