// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.Rail;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftRail extends CraftBlockData implements Rail
{
    private static final EnumProperty<RailShape> SHAPE;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftRail(final BlockState state) {
        super(state);
    }
    
    @Override
    public Shape getShape() {
        return this.get(CraftRail.SHAPE, Shape.class);
    }
    
    @Override
    public void setShape(final Shape shape) {
        Preconditions.checkArgument(shape != null, (Object)"shape cannot be null!");
        this.set(CraftRail.SHAPE, (Enum<Enum>)shape);
    }
    
    @Override
    public Set<Shape> getShapes() {
        return this.getValues(CraftRail.SHAPE, Shape.class);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftRail.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftRail.WATERLOGGED, waterlogged);
    }
    
    static {
        SHAPE = RailBlock.SHAPE;
        WATERLOGGED = BaseRailBlock.WATERLOGGED;
    }
}
