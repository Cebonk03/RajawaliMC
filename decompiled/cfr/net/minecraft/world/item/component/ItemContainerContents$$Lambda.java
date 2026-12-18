/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import com.google.common.base.Predicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

final class ItemContainerContents$$Lambda
implements Predicate {
    private static transient /* synthetic */ String RAMPnmEwSX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ItemContainerContents$$Lambda() {
    }

    public boolean apply(Object object) {
        return ItemContainerContents.lambda$nonEmptyItems$2((ItemStack)object);
    }
}

