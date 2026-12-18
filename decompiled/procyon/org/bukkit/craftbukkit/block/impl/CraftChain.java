// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.Axis;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.Chain;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftChain extends CraftBlockData implements Chain
{
    private static final EnumProperty<Direction.Axis> AXIS;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftChain(final BlockState state) {
        super(state);
    }
    
    @Override
    public Axis getAxis() {
        return this.get(CraftChain.AXIS, Axis.class);
    }
    
    @Override
    public void setAxis(final Axis axis) {
        Preconditions.checkArgument(axis != null, (Object)"axis cannot be null!");
        this.set(CraftChain.AXIS, (Enum<Enum>)axis);
    }
    
    @Override
    public Set<Axis> getAxes() {
        return this.getValues(CraftChain.AXIS, Axis.class);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftChain.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftChain.WATERLOGGED, waterlogged);
    }
    
    static {
        AXIS = RotatedPillarBlock.AXIS;
        WATERLOGGED = ChainBlock.WATERLOGGED;
    }
}
