/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.npc.villager;

import java.util.function.UnaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.world.entity.npc.villager.VillagerTrades;

final class VillagerTrades$$Lambda
implements UnaryOperator {
    private final Holder arg$1;
    private static transient /* synthetic */ String BbcntHhVcq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private VillagerTrades$$Lambda(Holder holder) {
        this.arg$1 = holder;
    }

    @Override
    public Object apply(Object object) {
        return VillagerTrades.lambda$potionCost$1(this.arg$1, (DataComponentExactPredicate.Builder)object);
    }
}

