/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.WindChargeItem;

final class WindChargeItem$$Lambda
implements ProjectileItem.PositionFunction {
    private static transient /* synthetic */ String EPnCEQHgwf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WindChargeItem$$Lambda() {
    }

    @Override
    public Position getDispensePosition(BlockSource blockSource, Direction direction) {
        return WindChargeItem.lambda$createDispenseConfig$1(blockSource, direction);
    }
}

