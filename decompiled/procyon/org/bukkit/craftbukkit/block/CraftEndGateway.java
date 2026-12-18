// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.EndGateway;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;

public class CraftEndGateway extends CraftBlockEntityState<TheEndGatewayBlockEntity> implements EndGateway
{
    public CraftEndGateway(final World world, final TheEndGatewayBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftEndGateway(final CraftEndGateway state, final Location location) {
        super(state, location);
    }
    
    @Override
    public Location getExitLocation() {
        final BlockPos pos = this.getSnapshot().exitPortal;
        return (pos == null) ? null : CraftLocation.toBukkit(pos, this.isPlaced() ? this.getWorld() : null);
    }
    
    @Override
    public void setExitLocation(final Location location) {
        if (location == null) {
            this.getSnapshot().exitPortal = null;
        }
        else {
            if (!Objects.equals(location.getWorld(), this.isPlaced() ? this.getWorld() : null)) {
                throw new IllegalArgumentException("Cannot set exit location to different world");
            }
            this.getSnapshot().exitPortal = CraftLocation.toBlockPosition(location);
        }
    }
    
    @Override
    public boolean isExactTeleport() {
        return this.getSnapshot().exactTeleport;
    }
    
    @Override
    public void setExactTeleport(final boolean exact) {
        this.getSnapshot().exactTeleport = exact;
    }
    
    @Override
    public long getAge() {
        return this.getSnapshot().age;
    }
    
    @Override
    public void setAge(final long age) {
        this.getSnapshot().age = age;
    }
    
    public void applyTo(final TheEndGatewayBlockEntity blockEntity) {
        super.applyTo(blockEntity);
        if (this.getSnapshot().exitPortal == null) {
            blockEntity.exitPortal = null;
        }
    }
    
    @Override
    public CraftEndGateway copy() {
        return new CraftEndGateway(this, null);
    }
    
    @Override
    public CraftEndGateway copy(final Location location) {
        return new CraftEndGateway(this, location);
    }
}
