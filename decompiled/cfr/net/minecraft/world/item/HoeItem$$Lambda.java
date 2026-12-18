/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import java.util.function.Consumer;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockState;

final class HoeItem$$Lambda
implements Consumer {
    private final BlockState arg$1;
    private final ItemLike arg$2;
    private static transient /* synthetic */ String eNPNtKQELb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HoeItem$$Lambda(BlockState blockState, ItemLike itemLike) {
        this.arg$1 = blockState;
        this.arg$2 = itemLike;
    }

    public void accept(Object object) {
        HoeItem.lambda$changeIntoStateAndDropItem$2(this.arg$1, this.arg$2, (UseOnContext)object);
    }
}

