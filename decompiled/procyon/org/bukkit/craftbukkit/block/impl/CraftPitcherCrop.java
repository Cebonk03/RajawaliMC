// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.PitcherCropBlock;
import com.google.common.base.Preconditions;
import org.bukkit.block.data.Bisected;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.PitcherCrop;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftPitcherCrop extends CraftBlockData implements PitcherCrop
{
    private static final IntegerProperty AGE;
    private static final EnumProperty<DoubleBlockHalf> HALF;
    
    public CraftPitcherCrop(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getAge() {
        return this.get((Property<Integer>)CraftPitcherCrop.AGE);
    }
    
    @Override
    public void setAge(final int age) {
        this.set((Property<Comparable>)CraftPitcherCrop.AGE, age);
    }
    
    @Override
    public int getMaximumAge() {
        return CraftPitcherCrop.AGE.max;
    }
    
    @Override
    public Bisected.Half getHalf() {
        return this.get(CraftPitcherCrop.HALF, Bisected.Half.class);
    }
    
    @Override
    public void setHalf(final Bisected.Half half) {
        Preconditions.checkArgument(half != null, (Object)"half cannot be null!");
        this.set(CraftPitcherCrop.HALF, (Enum<Enum>)half);
    }
    
    static {
        AGE = PitcherCropBlock.AGE;
        HALF = PitcherCropBlock.HALF;
    }
}
