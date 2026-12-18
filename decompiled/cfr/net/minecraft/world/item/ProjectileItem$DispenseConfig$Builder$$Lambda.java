/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.item.ProjectileItem;

final class ProjectileItem$DispenseConfig$Builder$$Lambda
implements ProjectileItem.PositionFunction {
    private static transient /* synthetic */ String cgsORIDNMK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ProjectileItem$DispenseConfig$Builder$$Lambda() {
    }

    @Override
    public Position getDispensePosition(BlockSource blockSource, Direction direction) {
        return ProjectileItem.DispenseConfig.Builder.lambda$new$0(blockSource, direction);
    }
}

