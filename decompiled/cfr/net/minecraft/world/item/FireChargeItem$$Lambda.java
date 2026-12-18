/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.ProjectileItem;

final class FireChargeItem$$Lambda
implements ProjectileItem.PositionFunction {
    private static transient /* synthetic */ String GJMFNLedCG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FireChargeItem$$Lambda() {
    }

    @Override
    public Position getDispensePosition(BlockSource blockSource, Direction direction) {
        return FireChargeItem.lambda$createDispenseConfig$0(blockSource, direction);
    }
}

