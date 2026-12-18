// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block.impl;

import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Set;
import org.bukkit.block.BlockFace;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.data.type.PointedDripstone;
import org.bukkit.craftbukkit.block.data.CraftBlockData;

@NullMarked
@GeneratedClass
public class CraftPointedDripstone extends CraftBlockData implements PointedDripstone
{
    private static final EnumProperty<DripstoneThickness> THICKNESS;
    private static final EnumProperty<Direction> TIP_DIRECTION;
    private static final BooleanProperty WATERLOGGED;
    
    public CraftPointedDripstone(final BlockState state) {
        super(state);
    }
    
    @Override
    public Thickness getThickness() {
        return this.get(CraftPointedDripstone.THICKNESS, Thickness.class);
    }
    
    @Override
    public void setThickness(final Thickness thickness) {
        Preconditions.checkArgument(thickness != null, (Object)"thickness cannot be null!");
        this.set(CraftPointedDripstone.THICKNESS, (Enum<Enum>)thickness);
    }
    
    @Override
    public BlockFace getVerticalDirection() {
        return this.get(CraftPointedDripstone.TIP_DIRECTION, BlockFace.class);
    }
    
    @Override
    public void setVerticalDirection(final BlockFace blockFace) {
        Preconditions.checkArgument(blockFace != null, (Object)"blockFace cannot be null!");
        Preconditions.checkArgument(blockFace.getModY() != 0, (Object)"Invalid face, only vertical face are allowed for this property!");
        this.set(CraftPointedDripstone.TIP_DIRECTION, (Enum<Enum>)blockFace);
    }
    
    @Override
    public Set<BlockFace> getVerticalDirections() {
        return this.getValues(CraftPointedDripstone.TIP_DIRECTION, BlockFace.class);
    }
    
    @Override
    public boolean isWaterlogged() {
        return this.get((Property<Boolean>)CraftPointedDripstone.WATERLOGGED);
    }
    
    @Override
    public void setWaterlogged(final boolean waterlogged) {
        this.set((Property<Comparable>)CraftPointedDripstone.WATERLOGGED, waterlogged);
    }
    
    static {
        THICKNESS = PointedDripstoneBlock.THICKNESS;
        TIP_DIRECTION = PointedDripstoneBlock.TIP_DIRECTION;
        WATERLOGGED = PointedDripstoneBlock.WATERLOGGED;
    }
}
