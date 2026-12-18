/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.TestBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.TestBlock;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;

public class CraftTestBlock
extends CraftBlockEntityState<TestBlockEntity>
implements TestBlock {
    private static transient /* synthetic */ String adnvXrqQkF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftTestBlock(World world, TestBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftTestBlock(CraftTestBlock state, Location location) {
        super(state, location);
    }

    @Override
    public CraftTestBlock copy() {
        return new CraftTestBlock(this, null);
    }

    @Override
    public CraftTestBlock copy(Location location) {
        return new CraftTestBlock(this, location);
    }
}

