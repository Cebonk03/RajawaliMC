// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.MangrovePropagule;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftMangrovePropagule extends CraftBlockData implements MangrovePropagule
{
    private static final IntegerProperty AGE;
    private static final BooleanProperty HANGING;
    private static final IntegerProperty STAGE;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftMangrovePropagule(final BlockState state) {
        super(state);
    }
    
    @Override
    public int getAge() {
        return this.get((Property<Integer>)CraftMangrovePropagule.AGE);
    }
    
    @Override
    public void setAge(final int age) {
        this.set((Property<Comparable>)CraftMangrovePropagule.AGE, age);
    }
    
    @Override
    public int getMaximumAge() {
        return CraftMangrovePropagule.AGE.max;
    }
    
    @Override
    public boolean isHanging() {
        return this.get((Property<Boolean>)CraftMangrovePropagule.HANGING);
    }
    
    @Override
    public void setHanging(final boolean hanging) {
        this.set((Property<Comparable>)CraftMangrovePropagule.HANGING, hanging);
    }
    
    @Override
    public int getStage() {
        return this.get((Property<Integer>)CraftMangrovePropagule.STAGE);
    }
    
    @Override
    public void setStage(final int stage) {
        this.set((Property<Comparable>)CraftMangrovePropagule.STAGE, stage);
    }
    
    @Override
    public int getMaximumStage() {
        return CraftMangrovePropagule.STAGE.max;
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftMangrovePropagule.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftMangrovePropagule.WATERLOGGED, waterlogged);
    }
    
    static {
        AGE = MangrovePropaguleBlock.AGE;
        HANGING = MangrovePropaguleBlock.HANGING;
        STAGE = SaplingBlock.STAGE;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
    }
}
