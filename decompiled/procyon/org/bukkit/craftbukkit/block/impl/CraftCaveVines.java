// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.CaveVinesBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.CaveVines;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftCaveVines extends CraftBlockData implements CaveVines
{
    private static final IntegerProperty AGE;
    private static final BooleanProperty BERRIES;
    
    public CraftCaveVines(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getAge() {
        return this.get((Property<Integer>)CraftCaveVines.AGE);
    }
    
    @Override
    public void setAge(final int age) {
        this.set((Property<Comparable>)CraftCaveVines.AGE, age);
    }
    
    @Override
    public int getMaximumAge() {
        return CraftCaveVines.AGE.max;
    }
    
    @Override
    public boolean hasBerries() {
        return this.get((Property<Boolean>)CraftCaveVines.BERRIES);
    }
    
    @Override
    public void setBerries(final boolean berries) {
        this.set((Property<Comparable>)CraftCaveVines.BERRIES, berries);
    }
    
    static {
        AGE = GrowingPlantHeadBlock.AGE;
        BERRIES = CaveVinesBlock.BERRIES;
    }
}
