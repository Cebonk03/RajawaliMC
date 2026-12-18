/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.DaylightDetectorBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.DaylightDetector;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;

public class CraftDaylightDetector
extends CraftBlockEntityState<DaylightDetectorBlockEntity>
implements DaylightDetector {
    private static transient /* synthetic */ String kigTeHwbHd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftDaylightDetector(World world, DaylightDetectorBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftDaylightDetector(CraftDaylightDetector state, Location location) {
        super(state, location);
    }

    @Override
    public CraftDaylightDetector copy() {
        return new CraftDaylightDetector(this, null);
    }

    @Override
    public CraftDaylightDetector copy(Location location) {
        return new CraftDaylightDetector(this, location);
    }
}

