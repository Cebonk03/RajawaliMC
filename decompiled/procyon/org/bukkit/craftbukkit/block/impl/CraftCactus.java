// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Ageable;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftCactus extends CraftBlockData implements Ageable
{
    private static final IntegerProperty AGE;
    
    public CraftCactus(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getAge() {
        return this.get((Property<Integer>)CraftCactus.AGE);
    }
    
    @Override
    public void setAge(final int age) {
        this.set((Property<Comparable>)CraftCactus.AGE, age);
    }
    
    @Override
    public int getMaximumAge() {
        return CraftCactus.AGE.max;
    }
    
    static {
        AGE = CactusBlock.AGE;
    }
}
