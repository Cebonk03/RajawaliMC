// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.SculkShrieker;
import net.minecraft.world.level.block.entity.SculkShriekerBlockEntity;

public class CraftSculkShrieker extends CraftBlockEntityState<SculkShriekerBlockEntity> implements SculkShrieker
{
    public CraftSculkShrieker(final World world, final SculkShriekerBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftSculkShrieker(final CraftSculkShrieker state, final Location location) {
        super(state, location);
    }
    
    @Override
    public int getWarningLevel() {
        return this.getSnapshot().warningLevel;
    }
    
    @Override
    public void setWarningLevel(final int level) {
        this.getSnapshot().warningLevel = level;
    }
    
    @Override
    public void tryShriek(final Player player) {
        this.requirePlaced();
        final ServerPlayer serverPlayer = (player == null) ? null : ((CraftPlayer)player).getHandle();
        this.getBlockEntity().tryShriek(super.world.getHandle(), serverPlayer);
    }
    
    @Override
    public CraftSculkShrieker copy() {
        return new CraftSculkShrieker(this, null);
    }
    
    @Override
    public CraftSculkShrieker copy(final Location location) {
        return new CraftSculkShrieker(this, location);
    }
}
