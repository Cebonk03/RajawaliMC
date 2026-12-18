// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.SculkShrieker;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftSculkShrieker extends CraftBlockData implements SculkShrieker
{
    private static final BooleanProperty CAN_SUMMON;
    private static final BooleanProperty SHRIEKING;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftSculkShrieker(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isCanSummon() {
        return this.get((Property<Boolean>)CraftSculkShrieker.CAN_SUMMON);
    }
    
    @Override
    public void setCanSummon(final boolean canSummon) {
        this.set((Property<Comparable>)CraftSculkShrieker.CAN_SUMMON, canSummon);
    }
    
    @Override
    public boolean isShrieking() {
        return this.get((Property<Boolean>)CraftSculkShrieker.SHRIEKING);
    }
    
    @Override
    public void setShrieking(final boolean shrieking) {
        this.set((Property<Comparable>)CraftSculkShrieker.SHRIEKING, shrieking);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftSculkShrieker.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftSculkShrieker.WATERLOGGED, waterlogged);
    }
    
    static {
        CAN_SUMMON = SculkShriekerBlock.CAN_SUMMON;
        SHRIEKING = SculkShriekerBlock.SHRIEKING;
        WATERLOGGED = SculkShriekerBlock.WATERLOGGED;
    }
}
