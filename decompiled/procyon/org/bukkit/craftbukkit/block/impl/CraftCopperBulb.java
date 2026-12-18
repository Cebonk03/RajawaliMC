// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.CopperBulb;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftCopperBulb extends CraftBlockData implements CopperBulb
{
    private static final BooleanProperty LIT;
    private static final BooleanProperty POWERED;
    
    public CraftCopperBulb(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isLit() {
        return this.get((Property<Boolean>)CraftCopperBulb.LIT);
    }
    
    @Override
    public void setLit(final boolean lit) {
        this.set((Property<Comparable>)CraftCopperBulb.LIT, lit);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftCopperBulb.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftCopperBulb.POWERED, powered);
    }
    
    static {
        LIT = CopperBulbBlock.LIT;
        POWERED = CopperBulbBlock.POWERED;
    }
}
