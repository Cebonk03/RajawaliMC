/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.entity;

import java.util.function.Predicate;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.FuelValues;

final class FuelValues$Builder$$Lambda
implements Predicate {
    private final TagKey arg$1;
    private static transient /* synthetic */ String rlinRhruTg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FuelValues$Builder$$Lambda(TagKey tagKey) {
        this.arg$1 = tagKey;
    }

    public boolean test(Object object) {
        return FuelValues.Builder.lambda$remove$0(this.arg$1, (Item)object);
    }
}

