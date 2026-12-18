/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.EndGateway;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.util.CraftLocation;

public class CraftEndGateway
extends CraftBlockEntityState<TheEndGatewayBlockEntity>
implements EndGateway {
    private static transient /* synthetic */ String mjtZAALgUw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftEndGateway(World world, TheEndGatewayBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftEndGateway(CraftEndGateway state, Location location) {
        super(state, location);
    }

    @Override
    public Location getExitLocation() {
        BlockPos pos = ((TheEndGatewayBlockEntity)this.getSnapshot()).exitPortal;
        return pos == null ? null : CraftLocation.toBukkit((Vec3i)pos, this.isPlaced() ? this.getWorld() : null);
    }

    @Override
    public void setExitLocation(Location location) {
        if (location == null) {
            ((TheEndGatewayBlockEntity)this.getSnapshot()).exitPortal = null;
        } else {
            if (!Objects.equals(location.getWorld(), this.isPlaced() ? this.getWorld() : null)) {
                throw new IllegalArgumentException("Cannot set exit location to different world");
            }
            ((TheEndGatewayBlockEntity)this.getSnapshot()).exitPortal = CraftLocation.toBlockPosition(location);
        }
    }

    @Override
    public boolean isExactTeleport() {
        return ((TheEndGatewayBlockEntity)this.getSnapshot()).exactTeleport;
    }

    @Override
    public void setExactTeleport(boolean exact) {
        ((TheEndGatewayBlockEntity)this.getSnapshot()).exactTeleport = exact;
    }

    @Override
    public long getAge() {
        return ((TheEndGatewayBlockEntity)this.getSnapshot()).age;
    }

    @Override
    public void setAge(long age) {
        ((TheEndGatewayBlockEntity)this.getSnapshot()).age = age;
    }

    @Override
    public void applyTo(TheEndGatewayBlockEntity blockEntity) {
        super.applyTo(blockEntity);
        if (((TheEndGatewayBlockEntity)this.getSnapshot()).exitPortal == null) {
            blockEntity.exitPortal = null;
        }
    }

    @Override
    public CraftEndGateway copy() {
        return new CraftEndGateway(this, null);
    }

    @Override
    public CraftEndGateway copy(Location location) {
        return new CraftEndGateway(this, location);
    }
}

