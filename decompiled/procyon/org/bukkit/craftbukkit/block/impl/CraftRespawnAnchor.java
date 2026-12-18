// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.RespawnAnchor;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftRespawnAnchor extends CraftBlockData implements RespawnAnchor
{
    private static final IntegerProperty CHARGE;
    
    public CraftRespawnAnchor(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getCharges() {
        return this.get((Property<Integer>)CraftRespawnAnchor.CHARGE);
    }
    
    @Override
    public void setCharges(final int charges) {
        this.set((Property<Comparable>)CraftRespawnAnchor.CHARGE, charges);
    }
    
    @Override
    public int getMaximumCharges() {
        return CraftRespawnAnchor.CHARGE.max;
    }
    
    static {
        CHARGE = RespawnAnchorBlock.CHARGE;
    }
}
