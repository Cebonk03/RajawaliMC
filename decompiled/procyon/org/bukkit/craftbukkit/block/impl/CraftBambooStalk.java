// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.BambooStalkBlock;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Bamboo;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftBambooStalk extends CraftBlockData implements Bamboo
{
    private static final IntegerProperty AGE;
    private static final EnumProperty<BambooLeaves> LEAVES;
    private static final IntegerProperty STAGE;
    
    public CraftBambooStalk(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getAge() {
        return this.get((Property<Integer>)CraftBambooStalk.AGE);
    }
    
    @Override
    public void setAge(final int age) {
        this.set((Property<Comparable>)CraftBambooStalk.AGE, age);
    }
    
    @Override
    public int getMaximumAge() {
        return CraftBambooStalk.AGE.max;
    }
    
    @Override
    public Leaves getLeaves() {
        return this.get(CraftBambooStalk.LEAVES, Leaves.class);
    }
    
    @Override
    public void setLeaves(final Leaves leaves) {
        Preconditions.checkArgument(leaves != null, (Object)"leaves cannot be null!");
        this.set(CraftBambooStalk.LEAVES, (Enum<Enum>)leaves);
    }
    
    @Override
    public int getStage() {
        return this.get((Property<Integer>)CraftBambooStalk.STAGE);
    }
    
    @Override
    public void setStage(final int stage) {
        this.set((Property<Comparable>)CraftBambooStalk.STAGE, stage);
    }
    
    @Override
    public int getMaximumStage() {
        return CraftBambooStalk.STAGE.max;
    }
    
    static {
        AGE = BambooStalkBlock.AGE;
        LEAVES = BambooStalkBlock.LEAVES;
        STAGE = BambooStalkBlock.STAGE;
    }
}
