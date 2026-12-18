/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.ProjectileItem;

final class FireworkRocketItem$$Lambda
implements ProjectileItem.PositionFunction {
    private static transient /* synthetic */ String TMYhecYlZS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FireworkRocketItem$$Lambda() {
    }

    @Override
    public Position getDispensePosition(BlockSource blockSource, Direction direction) {
        return FireworkRocketItem.getEntityJustOutsideOfBlockPos(blockSource, direction);
    }
}

