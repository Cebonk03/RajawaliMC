/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.HangingSign;
import org.bukkit.craftbukkit.block.CraftSign;

public class CraftHangingSign
extends CraftSign<HangingSignBlockEntity>
implements HangingSign {
    private static transient /* synthetic */ String LafhCAJyla = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftHangingSign(World world, HangingSignBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftHangingSign(CraftHangingSign state, Location location) {
        super(state, location);
    }

    @Override
    public CraftHangingSign copy() {
        return new CraftHangingSign(this, null);
    }

    @Override
    public CraftHangingSign copy(Location location) {
        return new CraftHangingSign(this, location);
    }
}

