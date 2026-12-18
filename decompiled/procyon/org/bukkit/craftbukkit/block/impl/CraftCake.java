// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Cake;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftCake extends CraftBlockData implements Cake
{
    private static final IntegerProperty BITES;
    
    public CraftCake(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getBites() {
        return this.get((Property<Integer>)CraftCake.BITES);
    }
    
    @Override
    public void setBites(final int bites) {
        this.set((Property<Comparable>)CraftCake.BITES, bites);
    }
    
    @Override
    public int getMaximumBites() {
        return CraftCake.BITES.max;
    }
    
    static {
        BITES = CakeBlock.BITES;
    }
}
