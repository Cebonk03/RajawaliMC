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
public class CraftWeatheringCopperBulb extends CraftBlockData implements CopperBulb
{
    private static final BooleanProperty LIT;
    private static final BooleanProperty POWERED;
    
    public CraftWeatheringCopperBulb(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isLit() {
        return this.get((Property<Boolean>)CraftWeatheringCopperBulb.LIT);
    }
    
    @Override
    public void setLit(final boolean lit) {
        this.set((Property<Comparable>)CraftWeatheringCopperBulb.LIT, lit);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftWeatheringCopperBulb.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftWeatheringCopperBulb.POWERED, powered);
    }
    
    static {
        LIT = CopperBulbBlock.LIT;
        POWERED = CopperBulbBlock.POWERED;
    }
}
