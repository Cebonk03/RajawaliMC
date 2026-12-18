// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.HangingSign;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;

public class CraftHangingSign extends CraftSign<HangingSignBlockEntity> implements HangingSign
{
    public CraftHangingSign(final World world, final HangingSignBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftHangingSign(final CraftHangingSign state, final Location location) {
        super(state, location);
    }
    
    @Override
    public CraftHangingSign copy() {
        return new CraftHangingSign(this, null);
    }
    
    @Override
    public CraftHangingSign copy(final Location location) {
        return new CraftHangingSign(this, location);
    }
}
