/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import net.minecraft.world.entity.Display;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.entity.CraftDisplay;
import org.bukkit.entity.BlockDisplay;

public class CraftBlockDisplay
extends CraftDisplay
implements BlockDisplay {
    private static transient /* synthetic */ String esPgxSIUaZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBlockDisplay(CraftServer server, Display.BlockDisplay entity) {
        super(server, entity);
    }

    @Override
    public Display.BlockDisplay getHandle() {
        return (Display.BlockDisplay)this.entity;
    }

    @Override
    public BlockData getBlock() {
        return CraftBlockData.fromData(this.getHandle().getBlockState());
    }

    @Override
    public void setBlock(BlockData block) {
        Preconditions.checkArgument(block != null, "Block cannot be null");
        this.getHandle().setBlockState(((CraftBlockData)block).getState());
    }
}

