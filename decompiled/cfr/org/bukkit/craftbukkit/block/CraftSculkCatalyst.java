/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import com.google.common.base.Preconditions;
import io.papermc.paper.math.Position;
import io.papermc.paper.util.MCUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.SculkCatalystBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.SculkCatalyst;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;

public class CraftSculkCatalyst
extends CraftBlockEntityState<SculkCatalystBlockEntity>
implements SculkCatalyst {
    private static transient /* synthetic */ String xpgBuTMpFj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSculkCatalyst(World world, SculkCatalystBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftSculkCatalyst(CraftSculkCatalyst state, Location location) {
        super(state, location);
    }

    @Override
    public void bloom(Block block, int charge) {
        Preconditions.checkArgument(block != null, "block cannot be null");
        Preconditions.checkArgument(charge > 0, "charge must be positive");
        this.requirePlaced();
        ((SculkCatalystBlockEntity)this.getBlockEntity()).getListener().bloom(this.world.getHandle(), this.getPosition(), ((SculkCatalystBlockEntity)this.getBlockEntity()).getBlockState(), this.world.getHandle().getRandom());
        ((SculkCatalystBlockEntity)this.getBlockEntity()).getListener().getSculkSpreader().addCursors(new BlockPos(block.getX(), block.getY(), block.getZ()), charge);
    }

    @Override
    public CraftSculkCatalyst copy() {
        return new CraftSculkCatalyst(this, null);
    }

    @Override
    public CraftSculkCatalyst copy(Location location) {
        return new CraftSculkCatalyst(this, location);
    }

    @Override
    public void bloom(Position position, int charge) {
        Preconditions.checkArgument(position != null, "position cannot be null");
        this.requirePlaced();
        ((SculkCatalystBlockEntity)this.getBlockEntity()).getListener().bloom(this.world.getHandle(), this.getPosition(), ((SculkCatalystBlockEntity)this.getBlockEntity()).getBlockState(), this.world.getHandle().getRandom());
        ((SculkCatalystBlockEntity)this.getBlockEntity()).getListener().getSculkSpreader().addCursors(MCUtil.toBlockPos(position), charge);
    }
}

