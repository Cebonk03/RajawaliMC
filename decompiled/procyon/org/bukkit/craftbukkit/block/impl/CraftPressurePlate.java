// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Powerable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftPressurePlate extends CraftBlockData implements Powerable
{
    private static final BooleanProperty POWERED;
    
    public CraftPressurePlate(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftPressurePlate.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftPressurePlate.POWERED, powered);
    }
    
    static {
        POWERED = PressurePlateBlock.POWERED;
    }
}
