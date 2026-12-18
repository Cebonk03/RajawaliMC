/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.StonecutterMenu;

final class MenuType$$Lambda
implements MenuType.MenuSupplier {
    private static transient /* synthetic */ String ZDFHqUuwYF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MenuType$$Lambda() {
    }

    public AbstractContainerMenu create(int n, Inventory inventory) {
        return new StonecutterMenu(n, inventory);
    }
}

