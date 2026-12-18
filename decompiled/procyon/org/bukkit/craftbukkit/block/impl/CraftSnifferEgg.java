// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Hatchable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftSnifferEgg extends CraftBlockData implements Hatchable
{
    private static final IntegerProperty HATCH;
    
    public CraftSnifferEgg(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getHatch() {
        return this.get((Property<Integer>)CraftSnifferEgg.HATCH);
    }
    
    @Override
    public void setHatch(final int hatch) {
        this.set((Property<Comparable>)CraftSnifferEgg.HATCH, hatch);
    }
    
    @Override
    public int getMaximumHatch() {
        return CraftSnifferEgg.HATCH.max;
    }
    
    static {
        HATCH = SnifferEggBlock.HATCH;
    }
}
