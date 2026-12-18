// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.DetectorRailBlock;
import java.util.Set;
import com.google.common.base.Preconditions;
import org.bukkit.block.data.Rail;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.RedstoneRail;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftDetectorRail extends CraftBlockData implements RedstoneRail
{
    private static final BooleanProperty POWERED;
    private static final EnumProperty<RailShape> SHAPE;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftDetectorRail(final BlockState state) {
        super(state);
    }
    
    @Override
    public boolean isPowered() {
        return this.get((Property<Boolean>)CraftDetectorRail.POWERED);
    }
    
    @Override
    public void setPowered(final boolean powered) {
        this.set((Property<Comparable>)CraftDetectorRail.POWERED, powered);
    }
    
    @Override
    public Rail.Shape getShape() {
        return this.get(CraftDetectorRail.SHAPE, Rail.Shape.class);
    }
    
    @Override
    public void setShape(final Rail.Shape shape) {
        Preconditions.checkArgument(shape != null, (Object)"shape cannot be null!");
        Preconditions.checkArgument(shape != Rail.Shape.NORTH_EAST && shape != Rail.Shape.NORTH_WEST && shape != Rail.Shape.SOUTH_EAST && shape != Rail.Shape.SOUTH_WEST, (Object)"Invalid rail shape, only straight rail are allowed for this property!");
        this.set(CraftDetectorRail.SHAPE, (Enum<Enum>)shape);
    }
    
    @Override
    public Set<Rail.Shape> getShapes() {
        return this.getValues(CraftDetectorRail.SHAPE, Rail.Shape.class);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftDetectorRail.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftDetectorRail.WATERLOGGED, waterlogged);
    }
    
    static {
        POWERED = DetectorRailBlock.POWERED;
        SHAPE = DetectorRailBlock.SHAPE;
        WATERLOGGED = BaseRailBlock.WATERLOGGED;
    }
}
