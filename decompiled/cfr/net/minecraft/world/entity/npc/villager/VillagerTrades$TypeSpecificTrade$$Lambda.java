/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.npc.villager;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.VillagerTrades;

final class VillagerTrades$TypeSpecificTrade$$Lambda
implements Function {
    private final VillagerTrades.ItemListing arg$1;
    private static transient /* synthetic */ String tmmjnGlOxK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private VillagerTrades$TypeSpecificTrade$$Lambda(VillagerTrades.ItemListing itemListing) {
        this.arg$1 = itemListing;
    }

    public Object apply(Object object) {
        return VillagerTrades.TypeSpecificTrade.lambda$oneTradeInBiomes$1(this.arg$1, (ResourceKey)object);
    }
}

