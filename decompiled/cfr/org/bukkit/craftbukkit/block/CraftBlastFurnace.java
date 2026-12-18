/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.BlastFurnace;
import org.bukkit.craftbukkit.block.CraftFurnace;

public class CraftBlastFurnace
extends CraftFurnace<BlastFurnaceBlockEntity>
implements BlastFurnace {
    private static transient /* synthetic */ String xsNQrUBsxI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBlastFurnace(World world, BlastFurnaceBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftBlastFurnace(CraftBlastFurnace state, Location location) {
        super(state, location);
    }

    @Override
    public CraftBlastFurnace copy() {
        return new CraftBlastFurnace(this, null);
    }

    @Override
    public CraftBlastFurnace copy(Location location) {
        return new CraftBlastFurnace(this, location);
    }
}

