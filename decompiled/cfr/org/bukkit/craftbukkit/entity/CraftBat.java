/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAmbient;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.entity.Bat;

public class CraftBat
extends CraftAmbient
implements Bat {
    private static transient /* synthetic */ String CtejXMbGFZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBat(CraftServer server, net.minecraft.world.entity.ambient.Bat entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.ambient.Bat getHandle() {
        return (net.minecraft.world.entity.ambient.Bat)this.entity;
    }

    @Override
    public boolean isAwake() {
        return !this.getHandle().isResting();
    }

    @Override
    public void setAwake(boolean state) {
        this.getHandle().setResting(!state);
    }

    @Override
    public Location getTargetLocation() {
        BlockPos pos = this.getHandle().targetPosition;
        if (pos == null) {
            return null;
        }
        return CraftLocation.toBukkit((Vec3i)pos, this.getHandle().level());
    }

    @Override
    public void setTargetLocation(Location location) {
        BlockPos pos = null;
        if (location != null) {
            pos = CraftLocation.toBlockPosition(location);
        }
        this.getHandle().targetPosition = pos;
    }
}

