/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import io.papermc.paper.block.MovingPiston;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

public class CraftMovingPiston
extends CraftBlockEntityState<PistonMovingBlockEntity>
implements MovingPiston {
    private static transient /* synthetic */ String FlalZcxgND = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftMovingPiston(World world, PistonMovingBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftMovingPiston(CraftMovingPiston state, Location location) {
        super(state, location);
    }

    @Override
    public CraftMovingPiston copy() {
        return new CraftMovingPiston(this, null);
    }

    @Override
    public CraftMovingPiston copy(Location location) {
        return new CraftMovingPiston(this, location);
    }

    @Override
    public BlockData getMovingBlock() {
        return CraftBlockData.fromData(((PistonMovingBlockEntity)this.getBlockEntity()).getMovedState());
    }

    @Override
    public BlockFace getDirection() {
        return CraftBlock.notchToBlockFace(((PistonMovingBlockEntity)this.getBlockEntity()).getDirection());
    }

    @Override
    public boolean isExtending() {
        return ((PistonMovingBlockEntity)this.getBlockEntity()).isExtending();
    }

    @Override
    public boolean isPistonHead() {
        return ((PistonMovingBlockEntity)this.getBlockEntity()).isSourcePiston();
    }
}

