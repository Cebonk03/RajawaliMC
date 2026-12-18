/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.CopperGolemStatue;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;

public class CraftCopperGolemStatue
extends CraftBlockEntityState<CopperGolemStatueBlockEntity>
implements CopperGolemStatue {
    private static transient /* synthetic */ String kAtOGTvJUK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftCopperGolemStatue(World world, CopperGolemStatueBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftCopperGolemStatue(CraftCopperGolemStatue state, Location location) {
        super(state, location);
    }

    @Override
    public CraftBlockEntityState<CopperGolemStatueBlockEntity> copy() {
        return new CraftCopperGolemStatue(this, null);
    }

    @Override
    public CraftBlockEntityState<CopperGolemStatueBlockEntity> copy(Location location) {
        return new CraftCopperGolemStatue(this, location);
    }
}

